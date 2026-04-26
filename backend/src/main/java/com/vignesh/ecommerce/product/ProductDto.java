package com.vignesh.ecommerce.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProductDto(
    Long id,
    String sku,
    String name,
    String description,
    long mrpCents,
    long sellPriceCents,
    String currency,
    BigDecimal cgstRate,
    BigDecimal sgstRate,
    int stockQty,
    String measurement,
    String productType,
    String productSubType,
    String imageUrl,
    boolean active,
    Instant createdAt,
    Instant updatedAt,
    SaleMode saleMode,
    String baseUnit,
    Long pricePerBaseUnitCents,
    Long stockBaseQty,
    Long stepBaseQty,
    Integer maxStepCount,
    /** Derived: EACH=sellPriceCents, LOOSE=stepBaseQty * pricePerBaseUnitCents,
     *  VARIANT=min active variant sellPriceCents. Null when undeterminable. */
    Long displaySellPriceCents,
    /** Always present; empty for EACH/LOOSE. Sorted by sortOrder ASC, id ASC. */
    List<ProductVariantDto> variants
) {}
