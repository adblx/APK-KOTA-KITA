# KOTA KITA Control Center

Remote control dashboard and Android client for the existing KOTA KITA Discord bots.

## Included
- FastAPI backend, SQLite persistence, protected admin API.
- PBKDF2 password hashing and signed expiring bearer tokens.
- Dynamic bot registry (starts empty; no hard-coded demo bots).
- Responsive web dashboard and Embed Builder with preview.
- Android app source with admin login and bot-list retrieval.
- GitHub Actions backend tests and Android debug APK build.

## Backend
Requires Python 3.11+.

```bash
python -m venv .venv
# Windows: .venv\\Scripts\\activate
# Linux/macOS: source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
python -c "from app.core.security import hash_password; print(hash_password('GANTI_PASSWORD_KUAT'))"
```

Paste the generated hash into `ADMIN_PASSWORD_HASH`; set `ADMIN_USERNAME` and a random `SECRET_KEY` (32+ chars). Never commit the real `.env`.

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

- Health: `/health`
- Dashboard: `/dashboard/`
- Docs: `/docs` only when `DEBUG=true`

## API
- `POST /api/auth/login`
- `GET /api/bots` — lists registered bots; empty until a bot is registered.
- `POST /api/bots/register` — server-side Wispbyte adapter registers a bot using its stable key and display name.
- `PUT /api/bots/{key}/config`
- `GET/POST /api/embeds`
- `PUT/DELETE /api/embeds/{id}`

Protected routes require `Authorization: Bearer <token>`. When a bot is added or started in Wispbyte, its server-side startup adapter must call `POST /api/bots/register`; the APK then reads the updated list from `GET /api/bots`. The adapter is a server-side integration step and must never send Discord tokens to the APK.

## Android
Open `android/` in Android Studio with JDK 17 and Android SDK 35, or build with Gradle 8.9 using `gradle assembleDebug`. Enter the deployed HTTPS API URL in the app. GitHub Actions uploads the debug APK as an artifact.

## Critical boundary
No Discord bot has been connected, started, stopped, or restarted by this project. Bot cards honestly show "not connected". The API refuses to enable bot integrations until a separate bot-side adapter is installed and tested. Existing Wispbyte bot processes and databases are untouched.

Before public deployment: use HTTPS, strong secrets, exact CORS origins, backups, and a private GitHub repository. Keep `BOT_INTEGRATIONS_ENABLED=false` until integration is deliberately rolled out.
