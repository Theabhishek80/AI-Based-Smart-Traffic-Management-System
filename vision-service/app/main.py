import os
import tempfile
from pathlib import Path
from collections import Counter

import cv2
from fastapi import FastAPI, UploadFile, File, HTTPException

app = FastAPI(title="Smart Traffic Vision Service", version="1.1.0")

MODEL_PATH = os.getenv("YOLO_MODEL_PATH", "").strip()
MAX_UPLOAD_BYTES = int(os.getenv("MAX_UPLOAD_BYTES", str(30 * 1024 * 1024)))
ALLOWED_EXTENSIONS = {".mp4", ".avi", ".mov", ".mkv"}
_model = None
_model_checked = False
_model_error = None


def load_model():
    global _model, _model_checked, _model_error
    if _model_checked:
        return _model
    _model_checked = True

    if not MODEL_PATH:
        return None

    model_file = Path(MODEL_PATH)
    if not model_file.is_file():
        _model_error = f"YOLO model file was not found at configured path: {MODEL_PATH}"
        print(_model_error)
        return None

    try:
        from ultralytics import YOLO
        _model = YOLO(str(model_file))
    except Exception as exc:
        _model_error = f"YOLO model could not be loaded: {type(exc).__name__}: {exc}"
        print(_model_error)
    return _model


@app.get("/")
def root():
    return {"service": "smart-traffic-vision", "docs": "/docs", "health": "/health"}


@app.get("/health")
def health():
    model = load_model()
    return {
        "status": "UP",
        "mode": "yolo" if model else "demo-mock",
        "modelConfigured": bool(MODEL_PATH),
        "modelError": _model_error
    }


@app.post("/detect")
async def detect(file: UploadFile = File(...)):
    filename = file.filename or "traffic.mp4"
    suffix = Path(filename).suffix.lower()

    if suffix not in ALLOWED_EXTENSIONS:
        raise HTTPException(status_code=400, detail="Unsupported video format. Upload MP4, AVI, MOV or MKV.")

    content = await file.read()
    if not content:
        raise HTTPException(status_code=400, detail="Uploaded video is empty.")
    if len(content) > MAX_UPLOAD_BYTES:
        raise HTTPException(status_code=413, detail=f"Video exceeds the {MAX_UPLOAD_BYTES // (1024 * 1024)} MB upload limit.")

    model = load_model()

    if model is None:
        # Explicit educational mock output. This is not a computer-vision result.
        return {
            "mode": "demo-mock",
            "filename": filename,
            "totalVehicles": 65,
            "counts": {"cars": 38, "motorcycles": 17, "buses": 4, "trucks": 6},
            "directionCounts": {"NORTH": 24, "SOUTH": 18, "EAST": 14, "WEST": 9},
            "note": "Mock demonstration data only; no vehicle detection was performed. Configure a valid YOLO_MODEL_PATH for inference."
        }

    with tempfile.NamedTemporaryFile(suffix=suffix, delete=False) as tmp:
        tmp.write(content)
        video_path = tmp.name

    counts = Counter()
    sampled_frames = 0
    frame_index = 0
    cap = None

    try:
        cap = cv2.VideoCapture(video_path)
        if not cap.isOpened():
            raise HTTPException(status_code=400, detail="OpenCV could not read this video. Try a standard MP4 file.")

        while sampled_frames < 20:
            ok, frame = cap.read()
            if not ok:
                break

            if frame_index % 10 == 0:
                results = model.predict(frame, verbose=False, conf=0.35)
                for result in results:
                    if result.boxes is None:
                        continue
                    for class_id in result.boxes.cls.tolist():
                        class_name = model.names[int(class_id)].lower()
                        if class_name in {"car", "motorcycle", "bus", "truck"}:
                            counts[class_name + ("es" if class_name == "bus" else "s")] += 1
                sampled_frames += 1

            frame_index += 1

        if sampled_frames == 0:
            raise HTTPException(status_code=400, detail="No readable frames were found in the uploaded video.")

    finally:
        if cap is not None:
            cap.release()
        try:
            os.unlink(video_path)
        except OSError:
            pass

    vehicle_counts = {
        "cars": counts["cars"],
        "motorcycles": counts["motorcycles"],
        "buses": counts["buses"],
        "trucks": counts["trucks"]
    }

    return {
        "mode": "yolo",
        "filename": filename,
        "sampledFrames": sampled_frames,
        "totalVehicles": sum(vehicle_counts.values()),
        "counts": vehicle_counts,
        "note": "These are detections across sampled frames, not unique tracked vehicles. Lane direction is not inferred by this version."
    }
