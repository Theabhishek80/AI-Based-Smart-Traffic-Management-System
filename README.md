# AI-Based Smart Traffic Management System

Educational final-year project using React, Spring Boot, MySQL, FastAPI, OpenCV, YOLO and optional Spring AI.

## Architecture / deployment
- `frontend/`: React + Vite, deploy to Vercel.
- `backend/`: Java 21 + Spring Boot, deploy to Render as Docker Web Service.
- `vision-service/`: FastAPI + OpenCV + optional YOLO, deploy to Render as Python Web Service.
- Aiven MySQL: stores intersections, traffic observations and signal plans.
- Videos are uploaded to the Python service, processed temporarily and discarded. No separate video database/storage is required.

## Deploy the frontend (Vercel)
- Root Directory: `frontend`
- Framework: Vite
- Build: `npm run build`
- Output: `dist`
- Environment: `VITE_API_BASE_URL=https://YOUR-JAVA-BACKEND.onrender.com/api`
- Redeploy after setting the environment variable.

## Deploy the Java backend (Render)
See `backend/RENDER_AIVEN_SETUP.md`.
- Runtime: Docker
- Root Directory: `backend`
- Dockerfile: `Dockerfile`
- Required: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `FRONTEND_URL`, `VISION_SERVICE_URL`
- Optional: `OPENAI_API_KEY`, `AI_MODEL`

`DB_URL` must start with `jdbc:mysql://`, not `mysql://`. Keep username/password in separate environment variables. Hibernate is configured with `ddl-auto: update` and creates tables in the database named in `DB_URL`.

## Deploy the Python service (Render)
- Runtime: Python
- Root Directory: `vision-service`
- Build: `pip install -r requirements.txt`
- Start: `uvicorn app.main:app --host 0.0.0.0 --port $PORT`
- Optional `YOLO_MODEL_PATH=./models/yolo11n.pt`
- Optional `MAX_UPLOAD_BYTES=31457280`

If no valid YOLO weights file is configured, the service returns clearly labelled mock data. Mock output is not actual AI detection. Actual YOLO output counts detections across sampled frames, not unique tracked vehicles or road directions.

## Local development
Requirements: Java 21, Maven 3.9+, Node 20+, Python 3.10+ and MySQL 8.

Start Python:
```bash
cd vision-service
python -m venv .venv
# Windows: .venv\Scripts\activate
# macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --host 0.0.0.0 --port 8001
```

Start Java (set DB environment variables first):
```bash
cd backend
mvn spring-boot:run
```

Start frontend:
```bash
cd frontend
npm install
npm run dev
```

## Important limitations
- This is an educational simulator, not a certified traffic-control system.
- No physical signal hardware is controlled.
- Current YOLO processing samples video frames and can count the same vehicle in multiple frames.
- Current YOLO version does not assign vehicles to North/South/East/West lanes. Lane assignment requires camera calibration and defined lane regions.
- Signal durations are a simplified teaching heuristic, not validated traffic engineering.
- Replace report placeholders with your own identity, screenshots and test results. Do not claim unperformed tests or real-world accuracy.
