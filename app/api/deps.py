from fastapi import Depends,HTTPException
from fastapi.security import HTTPAuthorizationCredentials,HTTPBearer
from app.core.security import decode_access_token
bearer=HTTPBearer(auto_error=False)
def require_admin(c:HTTPAuthorizationCredentials|None=Depends(bearer)):
 if not c:raise HTTPException(401,detail="Authentication required")
 return decode_access_token(c.credentials)
