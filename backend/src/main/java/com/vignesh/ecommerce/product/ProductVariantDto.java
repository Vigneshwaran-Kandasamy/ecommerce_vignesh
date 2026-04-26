package com.vignesh.ecommerce.product;

public record ProductVariantDto(
    Long id,
    String label,
    String sku,
    long mrpCents,
    long sellPriceCents,
    int stockQty,
    String measurement,
    String imageUrl,
    int sortOrder,
    boolean active
) {}
