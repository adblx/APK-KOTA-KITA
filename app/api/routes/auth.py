import hmac
from fastapi import APIRouter,HTTPException
from pydantic import BaseModel,Field
from app.core.config import settings
from app.core.security import create_access_token,verify_password
router=APIRouter(prefix="/api/auth",tags=["authentication"])
class Login(BaseModel):
 username:str=Field(min_length=1,max_length=80)
 password:str=Field(min_length=1,max_length=200)
@router.post("/login")
async def login(body:Login):
 if not settings.admin_username or not settings.admin_password_hash:raise HTTPException(503,detail="Admin credentials are not configured")
 if not hmac.compare_digest(body.username,settings.admin_username) or not verify_password(body.password,settings.admin_password_hash):raise HTTPException(401,detail="Username or password is incorrect")
 return {"access_token":create_access_token(body.username),"token_type":"bearer","expires_in":settings.access_token_expire_minutes*60}
