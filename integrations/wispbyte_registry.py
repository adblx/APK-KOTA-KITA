"""Small startup helper for existing Wispbyte-hosted bot processes.

Call register_running_bot(...) after a bot has successfully connected to Discord.
This module sends only the bot key and display name; never pass Discord tokens here.
"""

import os

import httpx


async def register_running_bot(key: str, name: str) -> dict:
    base_url = os.getenv("CONTROL_CENTER_API_BASE_URL", "").strip().rstrip("/")
    registry_token = os.getenv("CONTROL_CENTER_BOT_REGISTRY_TOKEN", "").strip()

    if not base_url:
        raise RuntimeError("CONTROL_CENTER_API_BASE_URL is not configured")
    if not base_url.startswith("https://"):
        raise RuntimeError("Control Center API must use HTTPS")
    if not registry_token:
        raise RuntimeError("CONTROL_CENTER_BOT_REGISTRY_TOKEN is not configured")

    async with httpx.AsyncClient(timeout=10.0) as client:
        response = await client.post(
            f"{base_url}/api/bots/register",
            headers={"X-Bot-Registry-Token": registry_token},
            json={"key": key, "name": name},
        )
        response.raise_for_status()
        return response.json()
