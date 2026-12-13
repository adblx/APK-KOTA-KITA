import json
import sqlite3
from pathlib import Path
from contextlib import contextmanager

from app.core.config import settings


def path():
    prefix = "sqlite:///"
    if not settings.database_url.startswith(prefix):
        raise RuntimeError("Only SQLite DATABASE_URL is supported")
    db_path = settings.database_url[len(prefix):]
    if db_path != ":memory:":
        Path(db_path).parent.mkdir(parents=True, exist_ok=True)
    return db_path


@contextmanager
def connect():
    db = sqlite3.connect(path(), timeout=15)
    db.row_factory = sqlite3.Row
    try:
        yield db
        db.commit()
    finally:
        db.close()


def _bot_dict(row):
    return {
        "key": row["bot_key"],
        "name": row["display_name"],
        "enabled": bool(row["enabled"]),
        "config": json.loads(row["config_json"]),
        "updated_at": row["updated_at"],
        "status": "not_connected",
        "integration_ready": False,
    }


def init_db():
    with connect() as db:
        db.executescript(
            """
            CREATE TABLE IF NOT EXISTS bot_configs(
                bot_key TEXT PRIMARY KEY,
                display_name TEXT NOT NULL,
                enabled INTEGER NOT NULL DEFAULT 0,
                config_json TEXT NOT NULL DEFAULT '{}',
                updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS embeds(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                bot_key TEXT NOT NULL,
                name TEXT NOT NULL,
                payload_json TEXT NOT NULL,
                updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS schema_migrations(
                migration_key TEXT PRIMARY KEY,
                applied_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
            );
            """
        )
        # Hapus hanya baris seed bawaan versi lama, satu kali. Konfigurasi yang
        # sudah diubah atau bot yang didaftarkan kemudian tidak disentuh.
        migration = "remove_legacy_demo_bot_seeds_v1"
        applied = db.execute(
            "SELECT 1 FROM schema_migrations WHERE migration_key=?", (migration,)
        ).fetchone()
        if not applied:
            db.execute(
                """
                DELETE FROM bot_configs
                WHERE bot_key IN ('camat', 'polisi', 'manager', 'marketing')
                  AND enabled=0 AND config_json='{}'
                """
            )
            db.execute(
                "INSERT INTO schema_migrations(migration_key) VALUES (?)", (migration,)
            )


def get_bot_configs():
    with connect() as db:
        rows = db.execute("SELECT * FROM bot_configs ORDER BY rowid").fetchall()
    return [_bot_dict(row) for row in rows]


def register_bot(key, display_name):
    with connect() as db:
        db.execute(
            """
            INSERT INTO bot_configs(bot_key, display_name)
            VALUES (?, ?)
            ON CONFLICT(bot_key) DO UPDATE SET
                display_name=excluded.display_name,
                updated_at=CURRENT_TIMESTAMP
            """,
            (key, display_name),
        )
        row = db.execute(
            "SELECT * FROM bot_configs WHERE bot_key=?", (key,)
        ).fetchone()
    return _bot_dict(row)


def update_bot_config(key, enabled, config):
    with connect() as db:
        cur = db.execute(
            "UPDATE bot_configs SET enabled=?, config_json=?, updated_at=CURRENT_TIMESTAMP WHERE bot_key=?",
            (int(enabled), json.dumps(config, ensure_ascii=False), key),
        )
        if not cur.rowcount:
            return None
        row = db.execute(
            "SELECT * FROM bot_configs WHERE bot_key=?", (key,)
        ).fetchone()
    return _bot_dict(row)


def list_embeds():
    with connect() as db:
        rows = db.execute("SELECT * FROM embeds ORDER BY updated_at DESC").fetchall()
    return [
        {
            "id": row["id"],
            "bot_key": row["bot_key"],
            "name": row["name"],
            "payload": json.loads(row["payload_json"]),
            "updated_at": row["updated_at"],
        }
        for row in rows
    ]


def save_embed(key, name, payload, eid=None):
    with connect() as db:
        if eid:
            cur = db.execute(
                "UPDATE embeds SET bot_key=?, name=?, payload_json=?, updated_at=CURRENT_TIMESTAMP WHERE id=?",
                (key, name, json.dumps(payload, ensure_ascii=False), eid),
            )
            if not cur.rowcount:
                return {}
            row_id = eid
        else:
            row_id = db.execute(
                "INSERT INTO embeds(bot_key, name, payload_json) VALUES (?, ?, ?)",
                (key, name, json.dumps(payload, ensure_ascii=False)),
            ).lastrowid
        row = db.execute("SELECT * FROM embeds WHERE id=?", (row_id,)).fetchone()
    return {
        "id": row["id"],
        "bot_key": row["bot_key"],
        "name": row["name"],
        "payload": json.loads(row["payload_json"]),
        "updated_at": row["updated_at"],
    }


def delete_embed(eid):
    with connect() as db:
        return bool(db.execute("DELETE FROM embeds WHERE id=?", (eid,)).rowcount)
