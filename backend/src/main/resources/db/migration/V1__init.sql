-- v0 placeholder schema. Real tables (users, products, orders, order_items)
-- will be added in v1. Flyway needs at least one migration to bootstrap.

CREATE TABLE IF NOT EXISTS schema_meta (
    id          SERIAL PRIMARY KEY,
    note        VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

INSERT INTO schema_meta (note) VALUES ('initial scaffold');
