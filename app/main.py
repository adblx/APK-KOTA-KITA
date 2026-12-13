from contextlib import asynccontextmanager
from pathlib import Path
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from app.api.routes.auth import router as auth_router
from app.api.routes.control import router as control_router
from app.api.routes.health import router as health_router
from app.core.config import settings
from app.core.database import init_db
@asynccontextmanager
async def lifespan(_:FastAPI):
 if settings.app_env=="production":
  if len(settings.secret_key)<32 or settings.secret_key=="CHANGE_ME_TO_A_LONG_RANDOM_SECRET":raise RuntimeError("Set a unique SECRET_KEY (32+ chars)")
  if not settings.admin_username or not settings.admin_password_hash:raise RuntimeError("Set admin credentials")
 init_db()
 yield
app=FastAPI(title=settings.app_name,version="1.0.0",docs_url="/docs" if settings.debug else None,redoc_url=None,lifespan=lifespan)
app.add_middleware(CORSMiddleware,allow_origins=settings.cors_origin_list,allow_methods=["GET","POST","PUT","DELETE"],allow_headers=["Authorization","Content-Type"])
app.include_router(health_router);app.include_router(auth_router);app.include_router(control_router)
web=Path(__file__).resolve().parent.parent/"web"
if web.is_dir():app.mount("/dashboard",StaticFiles(directory=web,html=True),name="dashboard")
@app.get("/")
async def root():return {"name":settings.app_name,"status":"online","dashboard":"/dashboard/"}
