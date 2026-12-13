from fastapi import FastAPI

from app.api.routes.health import router as health_router
from app.core.config import settings

app = FastAPI(
    title=settings.app_name,
    version="0.1.0",
    description="Secure backend for the KOTA KITA Control Center.",
    docs_url="/docs" if settings.debug else None,
    redoc_url=None,
)

app.include_router(health_router)


@app.get("/", tags=["system"])
async def root() -> dict[str, str]:
    return {
        "name": settings.app_name,
        "status": "online",
        "docs": "/docs" if settings.debug else "disabled",
    }
