-- Free-text measurement label per product (e.g. "500g", "1 L", "10 cm").
-- Optional; storefront/admin can render it as-is. A future migration can
-- split this into structured value + unit columns without dropping data.

ALTER TABLE products
    ADD COLUMN measurement VARCHAR(64);
