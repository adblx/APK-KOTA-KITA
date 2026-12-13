from fastapi import APIRouter, Depends, HTTPException
from pydantic import BaseModel, Field

from app.api.deps import require_admin, require_bot_registry
from app.core import database

router = APIRouter(prefix="/api", tags=["control center"])


class BotConfig(BaseModel):
    enabled: bool = False
    config: dict = Field(default_factory=dict)


class BotRegistration(BaseModel):
    key: str = Field(pattern="^[a-z0-9][a-z0-9_-]{0,47}$")
    name: str = Field(min_length=1, max_length=100)


class Embed(BaseModel):
    bot_key: str = Field(pattern="^[a-z0-9][a-z0-9_-]{0,47}$")
    name: str = Field(min_length=1, max_length=100)
    payload: dict = Field(default_factory=dict)


@router.get("/bots", dependencies=[Depends(require_admin)])
async def bots():
    return {"items": database.get_bot_configs()}


@router.post("/bots/register", dependencies=[Depends(require_bot_registry)])
async def register_bot(body: BotRegistration):
    # Dipanggil oleh adapter server-side ketika bot mulai berjalan di Wispbyte.
    return {"item": database.register_bot(body.key, body.name)}


@router.put("/bots/{key}/config", dependencies=[Depends(require_admin)])
async def config(key: str, body: BotConfig):
    if body.enabled:
        raise HTTPException(
            status_code=409,
            detail="Bot adapter is not connected; cannot enable",
        )
    item = database.update_bot_config(key, False, body.config)
    if not item:
        raise HTTPException(status_code=404, detail="Bot not found")
    return {"item": item}


@router.get("/embeds", dependencies=[Depends(require_admin)])
async def embeds():
    return {"items": database.list_embeds()}


@router.post("/embeds", dependencies=[Depends(require_admin)])
async def create(body: Embed):
    return {"item": database.save_embed(body.bot_key, body.name, body.payload)}


@router.put("/embeds/{eid}", dependencies=[Depends(require_admin)])
async def update(eid: int, body: Embed):
    item = database.save_embed(body.bot_key, body.name, body.payload, eid)
    if not item:
        raise HTTPException(status_code=404, detail="Embed not found")
    return {"item": item}


@router.delete("/embeds/{eid}", dependencies=[Depends(require_admin)])
async def delete(eid: int):
    if not database.delete_embed(eid):
        raise HTTPException(status_code=404, detail="Embed not found")
    return {"deleted": True}
