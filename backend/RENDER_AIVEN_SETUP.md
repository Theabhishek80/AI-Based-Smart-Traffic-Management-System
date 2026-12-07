# Render + Aiven deployment settings (Java backend)

The frontend and Python vision service from the uploaded project are retained. This document describes the Java backend deployment only.

## Render Web Service

- Runtime: Docker
- Root Directory: `backend`
- Dockerfile Path: `Dockerfile`
- Docker Build Context: `backend` (if Render asks for it)
- Do not enter `yarn start`, `gunicorn`, or a Maven start command. The Dockerfile builds and starts the Spring Boot application.

## Required Render environment variables

| Key | Value |
|---|---|
| `DB_URL` | `jdbc:mysql://YOUR-AIVEN-HOST:YOUR-PORT/defaultdb?sslMode=REQUIRED` |
| `DB_USERNAME` | Aiven MySQL username, commonly `avnadmin` |
| `DB_PASSWORD` | Current Aiven MySQL password |
| `FRONTEND_URL` | Exact deployed Vercel origin, e.g. `https://your-app.vercel.app` |
| `VISION_SERVICE_URL` | Deployed Python service origin, e.g. `https://your-vision-service.onrender.com` |
| `OPENAI_API_KEY` | OpenAI API key (optional for non-AI traffic features) |
| `AI_MODEL` | `gpt-4o-mini` (optional; default is `gpt-4o-mini`) |

Do not include username/password in `DB_URL`. Do not put secrets in GitHub or the Vercel frontend environment.

### Aiven JDBC URL example

`jdbc:mysql://mysql-example.aivencloud.com:12366/defaultdb?sslMode=REQUIRED`

Use the actual host and port displayed by your Aiven service. `sslMode=REQUIRED` encrypts the connection. If Aiven's connection instructions require a CA certificate for your configuration, configure that certificate as described by Aiven and MySQL Connector/J.

## Important networking checks for Communications link failure

1. Confirm the Aiven MySQL service state is Running.
2. Confirm the hostname and port are copied exactly from Aiven.
3. Confirm the database user/password are current.
4. Check Aiven's allowed IP / trusted sources settings. Render must be allowed to connect. Render outbound IP ranges can vary by service/plan; use Render's documented outbound IP information and Aiven's allowlist controls rather than guessing an IP.
5. Confirm the service is reachable from the Render deployment region.
6. Keep the JDBC URL in `DB_URL` and credentials in separate variables.

`Communications link failure` is a network/connection symptom. Setting a Hibernate dialect does not repair an unreachable database.

## Frontend CORS

Set `FRONTEND_URL` to the exact Vercel origin without a trailing slash. Multiple origins can be comma-separated if needed, for example:
`https://your-app.vercel.app,https://your-preview.vercel.app`

## Python service

Set `VISION_SERVICE_URL` to the Python FastAPI Render service base URL, without `/detect` at the end. The backend calls `/detect` itself.

## Health check

After deployment, open:
`https://YOUR-JAVA-SERVICE.onrender.com/api/health`

Expected:
`{"status":"UP","service":"smart-traffic-backend"}`

A healthy HTTP endpoint alone does not prove the database is healthy. Check Render logs for the Hikari connection pool startup and successful JPA initialization.

## Database schema

Hibernate is configured with `ddl-auto: update`. It creates/updates the project's entity tables in the database selected by `DB_URL` (in the user's current Aiven setup, `defaultdb`). No separate database service is required.
