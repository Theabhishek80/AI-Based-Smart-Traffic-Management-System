import os
import tempfile
from pathlib import Path
from collections import Counter
from fastapi import FastAPI, UploadFile, File, HTTPException

app = FastAPI(title="Smart Traffic Vision Service", version="1.0.0")
MODEL_PATH = os.getenv("YOLO_MODEL_PATH", "").strip()
_model = None

def load_model():
    global _model
    if _model is not None:
        return _model
    if MODEL_PATH and Path(MODEL_PATH).exists():
        try:
            from ultralytics import YOLO
            _model = YOLO(MODEL_PATH)
        except Exception as exc:
            print(f"Could not load YOLO model: {exc}")
    return _model

@app.get("/health")
def health():
    return {"status": "UP", "mode": "yolo" if load_model() else "demo-mock"}

@app.post("/detect")
async def detect(file: UploadFile = File(...)):
    suffix = Path(file.filename or "traffic.mp4").suffix or ".mp4"
    content = await file.read()
    if not content:
        raise HTTPException(status_code=400, detail="Uploaded file is empty")
    model = load_model()
    if model is None:
        # Deterministic demo response so the full application can be evaluated
        # before a local YOLO weights file is configured.
        return {
            "mode": "demo-mock",
            "filename": file.filename,
            "totalVehicles": 65,
            "counts": {"cars": 38, "motorcycles": 17, "buses": 4, "trucks": 6},
            "directionCounts": {"NORTH": 24, "SOUTH": 18, "EAST": 14, "WEST": 9},
            "note": "Mock demonstration output. Configure YOLO_MODEL_PATH for actual inference."
        }
    import cv2
    with tempfile.NamedTemporaryFile(suffix=suffix, delete=False) as tmp:
        tmp.write(content)
        video_path = tmp.name
    counts = Counter()
    total_frames = 0
    try:
        cap = cv2.VideoCapture(video_path)
        if not cap.isOpened():
            raise HTTPException(status_code=400, detail="Could not read video. Try MP4 format.")
        # Sample at most 20 frames to keep laptop inference practical.
        frame_index = 0
        while total_frames < 20:
            ok, frame = cap.read()
            if not ok:
                break
            if frame_index % 10 == 0:
                results = model.predict(frame, verbose=False, conf=0.35)
                for result in results:
                    for cls_id in result.boxes.cls.tolist() if result.boxes is not None else []:
                        name = model.names[int(cls_id)].lower()
                        if name in ("car", "motorcycle", "bus", "truck"):
                            counts[name + ("s" if name != "bus" else "es")] += 1
                total_frames += 1
            frame_index += 1
        cap.release()
    finally:
        try: os.unlink(video_path)
        except OSError: pass
    total = sum(counts.values())
    return {
        "mode": "yolo",
        "filename": file.filename,
        "sampledFrames": total_frames,
        "totalVehicles": total,
        "counts": {
            "cars": counts["cars"],
            "motorcycles": counts["motorcycles"],
            "buses": counts["buses"],
            "trucks": counts["trucks"]
        },
        "note": "Counts are detections across sampled frames, not unique tracked vehicles."
    }
