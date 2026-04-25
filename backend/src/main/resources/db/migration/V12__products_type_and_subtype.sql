ALTER TABLE products
    ADD COLUMN product_type     VARCHAR(120),
    ADD COLUMN product_sub_type VARCHAR(120);

CREATE INDEX idx_products_product_type     ON products(product_type);
CREATE INDEX idx_products_product_sub_type ON products(product_sub_type);
