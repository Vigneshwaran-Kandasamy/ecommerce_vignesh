package com.vignesh.ecommerce.product;

/**
 * Drives how a product is priced and what stock means. See
 * {@code docs/PRODUCT_SALES_MODES.md} for the full design.
 */
public enum SaleMode {
    /** Discrete countable units (default). Uses product mrp/sell/stockQty. */
    EACH,
    /** Continuous measure (g/ml). Uses LOOSE columns on product. */
    LOOSE,
    /** Multiple pack sizes per product. Uses {@link ProductVariant} rows. */
    VARIANT
}
