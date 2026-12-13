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

The app reads `GET /api/bots` using the admin bearer token. The Wispbyte bot runner registers each running bot with `POST /api/bots/register` using the separate `X-Bot-Registry-Token` secret. The registry starts empty; the Wispbyte startup adapter sends only the bot key and display name, never Discord tokens.

## Android
Open `android/` in Android Studio with JDK 17 and Android SDK 35. The default build uses the empty local demo registry. To connect the APK to the deployed HTTPS API, build with `gradle -PAPI_BASE_URL=https://YOUR-API-DOMAIN assembleDebug`. When the property is empty, demo login (`demo` / `kotakita123`) remains local and the bot list stays empty. GitHub Actions uploads the debug APK as an artifact.

## Critical boundary
No Discord bot has been connected, started, stopped, or restarted by this project. Bot cards honestly show "not connected". The API refuses to enable bot integrations until a separate bot-side adapter is installed and tested. Existing Wispbyte bot processes and databases are untouched.

Before public deployment: use HTTPS, strong secrets, exact CORS origins, backups, and a private GitHub repository. Keep `BOT_INTEGRATIONS_ENABLED=false` until integration is deliberately rolled out.
