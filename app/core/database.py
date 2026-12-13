import json,sqlite3
from pathlib import Path
from contextlib import contextmanager
from app.core.config import settings
def path():
 prefix="sqlite:///"
 if not settings.database_url.startswith(prefix):raise RuntimeError("Only SQLite DATABASE_URL is supported")
 p=settings.database_url[len(prefix):]
 if p!=":memory:":Path(p).parent.mkdir(parents=True,exist_ok=True)
 return p
@contextmanager
def connect():
 db=sqlite3.connect(path(),timeout=15);db.row_factory=sqlite3.Row
 try:yield db;db.commit()
 finally:db.close()
def init_db():
 with connect() as db:
  db.executescript("CREATE TABLE IF NOT EXISTS bot_configs(bot_key TEXT PRIMARY KEY,display_name TEXT NOT NULL,enabled INTEGER NOT NULL DEFAULT 0,config_json TEXT NOT NULL DEFAULT '{}',updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP);CREATE TABLE IF NOT EXISTS embeds(id INTEGER PRIMARY KEY AUTOINCREMENT,bot_key TEXT NOT NULL,name TEXT NOT NULL,payload_json TEXT NOT NULL,updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP);")
  db.executemany("INSERT OR IGNORE INTO bot_configs(bot_key,display_name) VALUES (?,?)",[("camat","Pak Camat"),("polisi","Pak Polisi"),("manager","AI Manager"),("marketing","AI Marketing")])
def get_bot_configs():
 with connect() as db:rows=db.execute("SELECT * FROM bot_configs ORDER BY rowid").fetchall()
 return [{"key":r["bot_key"],"name":r["display_name"],"enabled":bool(r["enabled"]),"config":json.loads(r["config_json"]),"updated_at":r["updated_at"],"status":"not_connected","integration_ready":False} for r in rows]
def update_bot_config(key,enabled,config):
 with connect() as db:
  cur=db.execute("UPDATE bot_configs SET enabled=?,config_json=?,updated_at=CURRENT_TIMESTAMP WHERE bot_key=?",(int(enabled),json.dumps(config,ensure_ascii=False),key))
  if not cur.rowcount:return None
  r=db.execute("SELECT * FROM bot_configs WHERE bot_key=?",(key,)).fetchone()
 return {"key":r["bot_key"],"name":r["display_name"],"enabled":bool(r["enabled"]),"config":json.loads(r["config_json"]),"updated_at":r["updated_at"],"status":"not_connected","integration_ready":False}
def list_embeds():
 with connect() as db:rows=db.execute("SELECT * FROM embeds ORDER BY updated_at DESC").fetchall()
 return [{"id":r["id"],"bot_key":r["bot_key"],"name":r["name"],"payload":json.loads(r["payload_json"]),"updated_at":r["updated_at"]} for r in rows]
def save_embed(key,name,payload,eid=None):
 with connect() as db:
  if eid:
   cur=db.execute("UPDATE embeds SET bot_key=?,name=?,payload_json=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",(key,name,json.dumps(payload,ensure_ascii=False),eid))
   if not cur.rowcount:return {}
   rid=eid
  else:rid=db.execute("INSERT INTO embeds(bot_key,name,payload_json) VALUES (?,?,?)",(key,name,json.dumps(payload,ensure_ascii=False))).lastrowid
  r=db.execute("SELECT * FROM embeds WHERE id=?",(rid,)).fetchone()
 return {"id":r["id"],"bot_key":r["bot_key"],"name":r["name"],"payload":json.loads(r["payload_json"]),"updated_at":r["updated_at"]}
def delete_embed(eid):
 with connect() as db:return bool(db.execute("DELETE FROM embeds WHERE id=?",(eid,)).rowcount)
