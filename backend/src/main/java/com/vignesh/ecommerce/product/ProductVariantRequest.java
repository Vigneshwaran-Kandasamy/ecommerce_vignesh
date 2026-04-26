package com.vignesh.ecommerce.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * One row in {@link ProductRequest#variants()}. {@code id} is null for new
 * variants and set for existing ones; the service uses it to diff against
 * the current DB state on update. {@code sku} is optional on create — the
 * service generates one when blank, like for products.
 */
public record ProductVariantRequest(
    Long id,
    @NotBlank @Size(max = 120) String label,
    @Size(max = 64) String sku,
    @Min(0) long mrpCents,
    @Min(0) long sellPriceCents,
    @Min(0) int stockQty,
    @Size(max = 64) String measurement,
    @Size(max = 1024) String imageUrl,
    Integer sortOrder,
    Boolean active
) {}
