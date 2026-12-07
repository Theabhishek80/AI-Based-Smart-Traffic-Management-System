# Smart Traffic Management System

A final-year B.Tech CSE (AIML) project starter with:
- React + Vite dashboard
- Java 21 + Spring Boot REST API
- MySQL persistence
- Python FastAPI + YOLO/OpenCV vision service (mock mode works without model weights)
- Adaptive traffic signal allocation
- Optional Spring AI / OpenAI traffic assistant
- Docker Compose for MySQL and local services

> Safety note: this is an educational simulator. It does not control real traffic lights or safety-critical infrastructure.

## 1. Prerequisites
- JDK 21
- Maven 3.9+
- Node.js 20+
- Python 3.10+
- MySQL 8 (or use Docker Compose)
- Optional: OpenAI API key for the AI assistant
- Optional: YOLO model weights for actual video inference

## 2. Configure environment
Copy `.env.example` to `.env` and update values. Never commit `.env`.

Backend reads environment variables directly:
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET` (reserved for future auth integration)
- `OPENAI_API_KEY`
- `VISION_SERVICE_URL`
- `FRONTEND_URL`

For local Spring Boot runs, export variables in your terminal or put them in IntelliJ Run Configuration > Environment variables.
Windows PowerShell example:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/smart_traffic"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
$env:OPENAI_API_KEY="your_key"
$env:VISION_SERVICE_URL="http://localhost:8001"
mvn spring-boot:run
```
If `OPENAI_API_KEY` is absent, core traffic features still work; AI endpoint returns a helpful configuration message.

## 3. Start database
Option A - Docker:
```bash
docker compose up -d mysql
```
Option B - local MySQL:
Create database:
```sql
CREATE DATABASE smart_traffic;
```

## 4. Start Python vision service
```bash
cd vision-service
python -m venv .venv
# Windows: .venv\Scripts\activate
# macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --host 0.0.0.0 --port 8001
```
The service runs in mock mode by default. To enable YOLO:
1. Obtain a compatible Ultralytics YOLO model file, e.g. `yolo11n.pt`, from the official Ultralytics distribution.
2. Set `YOLO_MODEL_PATH=./models/yolo11n.pt`.
3. Install `ultralytics` (included in requirements).
4. Restart the service.
Do not upload private or sensitive footage.

## 5. Start Spring Boot
```bash
cd backend
mvn spring-boot:run
```
API: `http://localhost:8080/api`
Health: `http://localhost:8080/api/health`

## 6. Start React
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.

## 7. Demo workflow
1. Open the dashboard.
2. Add or use the seeded demo intersection.
3. Change vehicle counts for North/South/East/West using the demo controls.
4. Click **Calculate signal plan**. The backend calculates green duration with min/max bounds and persists the plan.
5. Click **Run demo detection** to call the Python service and submit the returned counts.
6. If configured, ask the AI assistant for a plain-language traffic summary.

## 8. Main API endpoints
- `GET /api/health`
- `GET /api/intersections`
- `POST /api/intersections`
- `GET /api/intersections/{id}/lanes`
- `POST /api/traffic/observations`
- `POST /api/traffic/plan/{intersectionId}`
- `GET /api/traffic/latest/{intersectionId}`
- `GET /api/traffic/history/{intersectionId}`
- `POST /api/ai/ask`
- Vision service: `GET /health`, `POST /detect` (multipart `file`)

## 9. Project report and practical evaluation
Use `docs/PROJECT_REPORT.md` as a report draft and `docs/PRACTICAL_DEMO.md` as a demo checklist. Replace placeholders with your name, enrollment number, college, guide, screenshots, actual test results, and implementation details. Do not claim field deployment or measured accuracy unless you actually test it.

## 10. Limitations and next improvements
This package is a runnable educational MVP, not a certified traffic-control product. It uses simplified lane-level observations and a deterministic adaptive allocation algorithm. Extend with real camera calibration, object tracking, lane polygons, model evaluation, audit logs, and authenticated roles if your guide requires them.


## Production deployment (current project setup)

For the current Vercel + Render + Aiven setup, follow `backend/RENDER_AIVEN_SETUP.md`. Deploy `frontend/` to Vercel, deploy `backend/` as a Docker Web Service on Render, deploy `vision-service/` as a Python Web Service on Render, and use Aiven MySQL for persistence. The `backend/Dockerfile` builds and starts the Java service; do not use a Node/Gunicorn start command for it.
