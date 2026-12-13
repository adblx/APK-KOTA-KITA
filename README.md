# KOTA KITA Control Center

Remote control platform for the existing KOTA KITA Discord bots.

## Architecture

- **Android app:** Kotlin + Jetpack Compose (planned)
- **Web dashboard:** React (planned)
- **Backend API:** Python + FastAPI
- **Initial configuration storage:** SQLite
- **Communication:** HTTPS + REST
- **Bot runtime:** Existing Discord bots remain on Wispbyte and run independently.

The Android app and web dashboard must never contain Discord bot tokens. They communicate with this backend only. The backend must not start, host, or replace the existing bot processes.

## Current status

This repository starts with the backend foundation. Bot integrations are intentionally not enabled yet.

## Run locally

Requires Python 3.11+.

```bash
python -m venv .venv
# Windows: .venv\Scripts\activate
# Linux/macOS: source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
uvicorn app.main:app --reload
```

Open:
- API health: http://127.0.0.1:8000/health
- OpenAPI docs: http://127.0.0.1:8000/docs

## Safety principles

1. Never commit real credentials or Discord tokens.
2. Keep this service separate from all bot repositories.
3. Bot processes must continue operating if this API is unavailable.
4. Integrate one bot at a time, beginning with Pak Camat.
5. Test changes in a LAB environment before production.
6. Preserve Pak Camat Temp Voice and all existing bot features.
7. Configuration changes should support hot reload where practical; simple dashboard text updates should not require bot restarts.

## Project stages

1. Foundation and architecture
2. Backend API and authentication
3. Web dashboard
4. Embed/message builder with preview
5. Bot integrations (Pak Camat → Pak Polisi → AI Manager → AI Marketing)
6. Android application
7. Deployment, security review, and launch

The approved project plan is maintained separately as `KOTA_KITA_Control_Center_Rencana_Proyek.docx`.
