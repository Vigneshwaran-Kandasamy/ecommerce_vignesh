-- Replace single price_cents with explicit MRP + sell-price columns and per-product
-- GST rate components (CGST + SGST). Existing rows are backfilled by copying the
-- old price_cents into both new amount columns. Default currency switches to INR.

ALTER TABLE products
    ADD COLUMN mrp_cents        BIGINT       NOT NULL DEFAULT 0 CHECK (mrp_cents >= 0),
    ADD COLUMN sell_price_cents BIGINT       NOT NULL DEFAULT 0 CHECK (sell_price_cents >= 0),
    ADD COLUMN cgst_rate        DECIMAL(5,2) NOT NULL DEFAULT 0 CHECK (cgst_rate BETWEEN 0 AND 100),
    ADD COLUMN sgst_rate        DECIMAL(5,2) NOT NULL DEFAULT 0 CHECK (sgst_rate BETWEEN 0 AND 100);

UPDATE products
SET mrp_cents        = price_cents,
    sell_price_cents = price_cents;

ALTER TABLE products DROP COLUMN price_cents;

ALTER TABLE products ALTER COLUMN currency SET DEFAULT 'INR';
