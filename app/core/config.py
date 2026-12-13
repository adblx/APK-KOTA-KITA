from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_name: str = "KOTA KITA Control Center API"
    app_env: str = "development"
    debug: bool = False
    host: str = "0.0.0.0"
    port: int = 8000
    secret_key: str = "CHANGE_ME_TO_A_LONG_RANDOM_SECRET"
    access_token_expire_minutes: int = 60
    admin_username: str = ""
    admin_password_hash: str = ""
    bot_registry_token: str = ""
    database_url: str = "sqlite:///./data/control_center.sqlite3"
    cors_origins: str = "http://localhost:3000,http://127.0.0.1:3000"
    bot_integrations_enabled: bool = False

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    @property
    def cors_origin_list(self):
        return [item.strip() for item in self.cors_origins.split(",") if item.strip()]


@lru_cache
def get_settings():
    return Settings()


settings = get_settings()
