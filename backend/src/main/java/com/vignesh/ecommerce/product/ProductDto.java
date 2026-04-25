package com.vignesh.ecommerce.product;

import java.math.BigDecimal;
import java.time.Instant;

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
    Instant updatedAt
) {}
