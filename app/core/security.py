import base64,hashlib,hmac,json,secrets,time
from fastapi import HTTPException
from app.core.config import settings
def hash_password(password,salt=None):
 salt=salt or secrets.token_hex(16);return salt+"$"+hashlib.pbkdf2_hmac("sha256",password.encode(),salt.encode(),310000).hex()
def verify_password(password,stored):
 try:
  salt,expected=stored.split("$",1);return hmac.compare_digest(hash_password(password,salt).split("$",1)[1],expected)
 except (ValueError,AttributeError):return False
def b64(v):return base64.urlsafe_b64encode(v).rstrip(b"=").decode()
def create_access_token(subject):
 now=int(time.time());h=b64(b'{"alg":"HS256","typ":"JWT"}');p=b64(json.dumps({"sub":subject,"iat":now,"exp":now+settings.access_token_expire_minutes*60},separators=(",",":")).encode());body=h+"."+p
 return body+"."+b64(hmac.new(settings.secret_key.encode(),body.encode(),hashlib.sha256).digest())
def decode_access_token(token):
 try:
  h,p,s=token.split(".");body=h+"."+p;expected=b64(hmac.new(settings.secret_key.encode(),body.encode(),hashlib.sha256).digest())
  if not hmac.compare_digest(s,expected):raise ValueError()
  data=json.loads(base64.urlsafe_b64decode(p+"="*(-len(p)%4)))
  if int(data["exp"])<=int(time.time()):raise ValueError()
  return str(data["sub"])
 except Exception as exc:raise HTTPException(401,detail="Invalid or expired access token") from exc
