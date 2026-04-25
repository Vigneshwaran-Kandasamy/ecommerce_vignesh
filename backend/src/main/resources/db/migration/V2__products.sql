CREATE TABLE products (
    id           BIGSERIAL    PRIMARY KEY,
    sku          VARCHAR(64)  NOT NULL UNIQUE,
    name         VARCHAR(255) NOT NULL,
    description  TEXT,
    price_cents  BIGINT       NOT NULL CHECK (price_cents >= 0),
    currency     CHAR(3)      NOT NULL DEFAULT 'USD',
    stock_qty    INT          NOT NULL DEFAULT 0 CHECK (stock_qty >= 0),
    image_url    VARCHAR(1024),
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_active ON products(active);
