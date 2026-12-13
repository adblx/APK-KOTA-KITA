import hmac

from fastapi import Depends, Header, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.core.config import settings
from app.core.security import decode_access_token

bearer = HTTPBearer(auto_error=False)


def require_admin(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer),
):
    if not credentials:
        raise HTTPException(401, detail="Authentication required")
    return decode_access_token(credentials.credentials)


def require_bot_registry(
    registry_token: str | None = Header(default=None, alias="X-Bot-Registry-Token"),
):
    expected = settings.bot_registry_token
    if not expected:
        raise HTTPException(503, detail="Bot registry integration is not configured")
    if not registry_token or not hmac.compare_digest(registry_token, expected):
        raise HTTPException(401, detail="Invalid bot registry credential")
    return True
