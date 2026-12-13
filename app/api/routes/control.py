from fastapi import APIRouter,Depends,HTTPException
from pydantic import BaseModel,Field
from app.api.deps import require_admin
from app.core import database
router=APIRouter(prefix="/api",tags=["control center"],dependencies=[Depends(require_admin)])
class BotConfig(BaseModel):
 enabled:bool=False
 config:dict=Field(default_factory=dict)
class Embed(BaseModel):
 bot_key:str=Field(pattern="^(camat|polisi|manager|marketing)$")
 name:str=Field(min_length=1,max_length=100)
 payload:dict=Field(default_factory=dict)
@router.get("/bots")
async def bots():return {"items":database.get_bot_configs()}
@router.put("/bots/{key}/config")
async def config(key:str,body:BotConfig):
 if key not in {"camat","polisi","manager","marketing"}:raise HTTPException(404,detail="Bot not found")
 if body.enabled:raise HTTPException(409,detail="Bot adapter is not connected; cannot enable")
 return {"item":database.update_bot_config(key,False,body.config)}
@router.get("/embeds")
async def embeds():return {"items":database.list_embeds()}
@router.post("/embeds")
async def create(body:Embed):return {"item":database.save_embed(body.bot_key,body.name,body.payload)}
@router.put("/embeds/{eid}")
async def update(eid:int,body:Embed):
 item=database.save_embed(body.bot_key,body.name,body.payload,eid)
 if not item:raise HTTPException(404,detail="Embed not found")
 return {"item":item}
@router.delete("/embeds/{eid}")
async def delete(eid:int):
 if not database.delete_embed(eid):raise HTTPException(404,detail="Embed not found")
 return {"deleted":True}
