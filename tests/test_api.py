from fastapi.testclient import TestClient
from app.main import app
client=TestClient(app)
def test_health():assert client.get("/health").json()=={"status":"ok"}
def test_protected_routes(): 
 assert client.get("/api/bots").status_code==401
 assert client.get("/api/embeds").status_code==401
