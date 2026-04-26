package com.vignesh.ecommerce.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * SKU is optional on create; the service generates one when blank. Future
 * "auto-fill from name+image" features can populate name/description/image
 * before submit without changing this contract.
 *
 * <p>Sale-mode fields ({@code saleMode}, LOOSE columns, {@code variants})
 * are nullable here so the same record covers EACH/LOOSE/VARIANT shapes.
 * The service rejects fields that don't belong to the chosen mode. See
 * {@code docs/PRODUCT_SALES_MODES.md}.</p>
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
    Boolean active,
    // Null defaults to EACH so legacy clients keep working unchanged.
    SaleMode saleMode,
    // LOOSE-only — null for EACH/VARIANT.
    @Size(max = 8) String baseUnit,
    Long pricePerBaseUnitCents,
    Long stockBaseQty,
    Long stepBaseQty,
    Integer maxStepCount,
    // VARIANT-only — null/empty for EACH/LOOSE.
    @Valid List<ProductVariantRequest> variants
) {}
