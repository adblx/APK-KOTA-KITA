# KOTA KITA Control Center

Remote control dashboard and Android client for the existing KOTA KITA Discord bots.

## Included
- FastAPI backend with SQLite persistence and protected admin API.
- PBKDF2 password hashing and signed expiring bearer tokens.
- Dynamic bot registry, populated by server-side Wispbyte bot adapters.
- Android client with two separate login modes:
  - Demo account: local/offline simulation with Pak Polisi, Pak Camat, AI Manager, and AI Marketing.
  - Real account: HTTPS login to the API, then fetches the registered bot list using a short-lived bearer token.
- Responsive web dashboard and Embed Builder.

## Backend setup

Requires Python 3.11+.

```bash
python -m venv .venv
# Windows: .venv\\Scripts\\activate
# Linux/macOS: source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
python -c "from app.core.security import hash_password; print(hash_password('GANTI_PASSWORD_KUAT'))"
```

Set these values in the private server-side `.env` file:
- `ADMIN_USERNAME`: real account username used in the APK.
- `ADMIN_PASSWORD_HASH`: output from the hash command above.
- `SECRET_KEY`: unique random secret, at least 32 characters.
- `BOT_REGISTRY_TOKEN`: separate random secret shared only with the Wispbyte bot processes.
- `CORS_ORIGINS`: exact HTTPS dashboard origin(s).

Never commit the real `.env` file or put backend secrets inside the APK.

Run the API:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

- Health: `/health`
- Dashboard: `/dashboard/`
- Docs: `/docs` only when `DEBUG=true`

## API routes

- `POST /api/auth/login`
- `GET /api/bots` — protected list of registered bots.
- `POST /api/bots/register` — protected by `X-Bot-Registry-Token`.
- `PUT /api/bots/{key}/config`
- `GET/POST /api/embeds`
- `PUT/DELETE /api/embeds/{id}`

The bot registry starts empty. A bot must be registered by a server-side adapter before it appears in the real APK dashboard. This repository includes `integrations/wispbyte_registry.py`. Copy it into the existing bot project, then call `await register_running_bot("polisi", "Pak Polisi")` after that bot has successfully connected to Discord. Use stable keys `polisi`, `camat`, `manager`, and `marketing`. Set `CONTROL_CENTER_API_BASE_URL` and `CONTROL_CENTER_BOT_REGISTRY_TOKEN` in that bot process's Wispbyte environment. Registration sends only a stable bot key and display name; never send Discord tokens to the API.

## Android setup

1. Copy `android/api.properties.example` to `android/api.properties`.
2. Set `API_BASE_URL` to the deployed HTTPS API address, without a trailing slash.
3. Open the `android/` folder in Android Studio (JDK 17, Android SDK 35) and build the app.

The local `android/api.properties` file is ignored by Git. Alternatively, provide the Gradle property `-PAPI_BASE_URL=https://YOUR-API-DOMAIN`.

Demo credentials are local to the APK:
- Username: `demo`
- Password: `kotakita123`

Any username other than `demo` uses the real API login flow. The real account is configured only on the backend; the APK does not contain or store its password. The bearer token remains in memory and is discarded when the app session ends.

If the API address is not configured, demo mode still works offline and real login displays a configuration error.

## Wispbyte connection boundary

The backend registry endpoint is ready, but each existing Wispbyte bot process still needs a small startup integration to register itself. The current API does not start, stop, or restart Discord bots. Keep `BOT_INTEGRATIONS_ENABLED=false` until bot-side adapters and each control action have been deliberately implemented and tested.

No existing Wispbyte bot process, Discord token, or production database is changed by this repository.

## Before production

- Deploy the API behind HTTPS.
- Fill the private backend `.env` and Wispbyte environment variables.
- Set a unique, strong `SECRET_KEY` and `BOT_REGISTRY_TOKEN`.
- Configure backups and exact CORS origins.
- Install and test the bot-side registry adapter.
- Keep control actions disabled until their server-side implementation is complete.
