# Production deployment: Vercel + Render + Aiven

## Services
- Vercel: `frontend/` (React/Vite)
- Render Docker Web Service: `backend/` (Java 21 / Spring Boot)
- Render Python Web Service: `vision-service/` (FastAPI)
- Aiven: MySQL database (no separate video database)

## Java backend on Render
- Root Directory: `backend`
- Runtime: Docker
- Dockerfile Path: `Dockerfile`
- Docker Build Context: `backend` (if the Render form asks)

Do not set a Node, Yarn, Gunicorn, or Maven start command. The Dockerfile builds and starts the JAR.

Required environment variables:
- `DB_URL=jdbc:mysql://YOUR-AIVEN-HOST:YOUR-PORT/defaultdb?sslMode=REQUIRED`
- `DB_USERNAME=YOUR-AIVEN-USERNAME`
- `DB_PASSWORD=YOUR-AIVEN-PASSWORD`
- `FRONTEND_URL=https://YOUR-VERCEL-DOMAIN`
- `VISION_SERVICE_URL=https://YOUR-PYTHON-RENDER-DOMAIN`
- `OPENAI_API_KEY=...` (optional; AI endpoint gives a configuration message without it)
- `AI_MODEL=gpt-4o-mini` (optional)

Use the exact hostname and port from Aiven. Do not paste Aiven's `mysql://user:password@host...` Service URI into `DB_URL`. Keep username and password in their own variables. `sslMode=REQUIRED` encrypts the connection. Follow Aiven's current certificate instructions if your service configuration requires CA verification.

### If you see Communications link failure
Check:
1. Aiven service state is Running.
2. Host and port match the Aiven connection panel.
3. Credentials are current.
4. Aiven networking / allowed sources permits the Render service's outbound connection. Do not guess a Render IP; use the outbound IP information for your Render service/plan.
5. Aiven and Render regions/network route are available.

A Hibernate dialect setting will not fix a TCP or TLS connection failure.

## Python vision service on Render
- Create a Web Service
- Runtime: Python
- Root Directory: `vision-service`
- Build: `pip install -r requirements.txt`
- Start: `uvicorn app.main:app --host 0.0.0.0 --port $PORT`
- Optional environment: `YOLO_MODEL_PATH=./models/yolo11n.pt`
- Optional environment: `MAX_UPLOAD_BYTES=31457280`

Without a valid model path, `/health` reports `demo-mock`. Mock output is clearly labelled and is not real vehicle detection.

## Vercel frontend
- Root Directory: `frontend`
- Framework: Vite
- Build: `npm run build`
- Output: `dist`
- Environment: `VITE_API_BASE_URL=https://YOUR-JAVA-BACKEND.onrender.com/api`

Redeploy Vercel after changing the environment variable.

## Endpoints to verify
- Java: `https://YOUR-JAVA-BACKEND.onrender.com/api/health`
- Python: `https://YOUR-PYTHON-SERVICE.onrender.com/health`
- Python Swagger: `https://YOUR-PYTHON-SERVICE.onrender.com/docs`

## Database
Hibernate `ddl-auto: update` creates/updates the entity tables in the database named in `DB_URL` (your current Aiven `defaultdb`). No separate video database is used. Videos are processed temporarily by Python and not persisted.
