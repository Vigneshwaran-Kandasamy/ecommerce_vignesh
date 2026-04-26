-- Introduce per-product sale modes (EACH | LOOSE | VARIANT) plus the LOOSE-mode
-- pricing/stock columns and the product_variants child table for VARIANT mode.
-- Existing rows backfill to 'EACH' so behaviour is unchanged for them.

ALTER TABLE products
    ADD COLUMN sale_mode                 VARCHAR(16) NOT NULL DEFAULT 'EACH'
        CHECK (sale_mode IN ('EACH', 'LOOSE', 'VARIANT')),
    ADD COLUMN base_unit                 VARCHAR(8),
    ADD COLUMN price_per_base_unit_cents BIGINT      CHECK (price_per_base_unit_cents IS NULL OR price_per_base_unit_cents >= 0),
    ADD COLUMN stock_base_qty            BIGINT      CHECK (stock_base_qty            IS NULL OR stock_base_qty            >= 0),
    ADD COLUMN step_base_qty             BIGINT      CHECK (step_base_qty             IS NULL OR step_base_qty             >  0),
    ADD COLUMN max_step_count            INT         CHECK (max_step_count            IS NULL OR max_step_count            >  0),
    ADD COLUMN pack_base_qty             BIGINT      CHECK (pack_base_qty             IS NULL OR pack_base_qty             >  0);

CREATE INDEX idx_products_sale_mode ON products(sale_mode);

CREATE TABLE product_variants (
    id               BIGSERIAL    PRIMARY KEY,
    product_id       BIGINT       NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    label            VARCHAR(120) NOT NULL,
    sku              VARCHAR(64)  NOT NULL UNIQUE,
    mrp_cents        BIGINT       NOT NULL CHECK (mrp_cents        >= 0),
    sell_price_cents BIGINT       NOT NULL CHECK (sell_price_cents >= 0),
    stock_qty        INT          NOT NULL DEFAULT 0 CHECK (stock_qty >= 0),
    measurement      VARCHAR(64),
    image_url        VARCHAR(1024),
    sort_order       INT          NOT NULL DEFAULT 0,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_product_variants_product_id ON product_variants(product_id, sort_order);
CREATE INDEX idx_product_variants_active     ON product_variants(active);
