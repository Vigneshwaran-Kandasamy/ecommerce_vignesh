-- Single-row table holding application-wide branding settings. The service
-- always reads/writes id=1, creating the row if missing on first read.

CREATE TABLE app_settings (
    id              BIGINT PRIMARY KEY,
    brand_name      VARCHAR(120) NOT NULL DEFAULT 'My Store',
    brand_logo_url  VARCHAR(1024),
    favicon_url     VARCHAR(1024),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO app_settings (id, brand_name) VALUES (1, 'My Store');
