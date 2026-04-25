package com.vignesh.ecommerce.product;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * SKU is optional on create; the service generates one when blank. Future
 * "auto-fill from name+image" features can populate name/description/image
 * before submit without changing this contract.
 */
public record ProductRequest(
    @Size(max = 64) String sku,
    @NotBlank @Size(max = 255) String name,
    @Size(max = 5000) String description,
    @Min(0) long mrpCents,
    @Min(0) long sellPriceCents,
    @NotBlank @Size(min = 3, max = 3) String currency,
    @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal cgstRate,
    @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal sgstRate,
    @Min(0) int stockQty,
    @Size(max = 64) String measurement,
    @Size(max = 120) String productType,
    @Size(max = 120) String productSubType,
    @Size(max = 1024) String imageUrl,
    Boolean active
) {}
