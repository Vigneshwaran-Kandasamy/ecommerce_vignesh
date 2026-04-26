package com.vignesh.ecommerce.product;

import java.math.BigDecimal;
import java.util.List;

final class ProductMapper {

    private ProductMapper() {}

    static ProductDto toDto(Product p) {
        List<ProductVariantDto> variantDtos = p.getVariants().stream()
            .map(ProductMapper::toVariantDto)
            .toList();
        return new ProductDto(
            p.getId(),
            p.getSku(),
            p.getName(),
            p.getDescription(),
            p.getMrpCents(),
            p.getSellPriceCents(),
            p.getCurrency(),
            p.getCgstRate(),
            p.getSgstRate(),
            p.getStockQty(),
            p.getMeasurement(),
            p.getProductType(),
            p.getProductSubType(),
            p.getImageUrl(),
            p.isActive(),
            p.getCreatedAt(),
            p.getUpdatedAt(),
            p.getSaleMode(),
            p.getBaseUnit(),
            p.getPricePerBaseUnitCents(),
            p.getStockBaseQty(),
            p.getStepBaseQty(),
            p.getMaxStepCount(),
            displaySellPriceCents(p),
            variantDtos
        );
    }

    static ProductVariantDto toVariantDto(ProductVariant v) {
        return new ProductVariantDto(
            v.getId(),
            v.getLabel(),
            v.getSku(),
            v.getMrpCents(),
            v.getSellPriceCents(),
            v.getStockQty(),
            v.getMeasurement(),
            v.getImageUrl(),
            v.getSortOrder(),
            v.isActive()
        );
    }

    /**
     * Applies request fields to the entity. Sale-mode-specific fields are
     * cleared when they don't belong to the chosen mode so a mode change
     * leaves no stale data behind. Variants are NOT touched here — the
     * service handles variant diff/sync because it needs the repository.
     * SKU is set by the service when blank.
     */
    static void apply(ProductRequest req, Product p) {
        p.setName(req.name());
        p.setDescription(req.description());
        p.setCurrency(req.currency() == null ? "INR" : req.currency().toUpperCase());
        p.setCgstRate(req.cgstRate() == null ? BigDecimal.ZERO : req.cgstRate());
        p.setSgstRate(req.sgstRate() == null ? BigDecimal.ZERO : req.sgstRate());
        p.setMeasurement(blankToNull(req.measurement()));
        p.setProductType(blankToNull(req.productType()));
        p.setProductSubType(blankToNull(req.productSubType()));
        p.setImageUrl(req.imageUrl());
        p.setActive(req.active() == null ? true : req.active());

        SaleMode mode = req.saleMode() == null ? SaleMode.EACH : req.saleMode();
        p.setSaleMode(mode);

        // EACH-only fields. For LOOSE/VARIANT we zero them so the row
        // doesn't carry over stale prices from a previous mode.
        if (mode == SaleMode.EACH) {
            p.setMrpCents(req.mrpCents());
            p.setSellPriceCents(req.sellPriceCents());
            p.setStockQty(req.stockQty());
        } else {
            p.setMrpCents(0);
            p.setSellPriceCents(0);
            p.setStockQty(0);
        }

        // LOOSE-only fields.
        if (mode == SaleMode.LOOSE) {
            p.setBaseUnit(blankToNull(req.baseUnit()));
            p.setPricePerBaseUnitCents(req.pricePerBaseUnitCents());
            p.setStockBaseQty(req.stockBaseQty());
            p.setStepBaseQty(req.stepBaseQty());
            p.setMaxStepCount(req.maxStepCount());
        } else {
            p.setBaseUnit(null);
            p.setPricePerBaseUnitCents(null);
            p.setStockBaseQty(null);
            p.setStepBaseQty(null);
            p.setMaxStepCount(null);
        }
    }

    /** Copies request fields onto a variant entity (label/sku/price/stock/etc). */
    static void applyVariant(ProductVariantRequest req, ProductVariant v) {
        v.setLabel(req.label());
        v.setMrpCents(req.mrpCents());
        v.setSellPriceCents(req.sellPriceCents());
        v.setStockQty(req.stockQty());
        v.setMeasurement(blankToNull(req.measurement()));
        v.setImageUrl(blankToNull(req.imageUrl()));
        v.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
        v.setActive(req.active() == null ? true : req.active());
    }

    /** EACH=sell, LOOSE=step×ppu, VARIANT=min active variant sell. Null when undeterminable. */
    private static Long displaySellPriceCents(Product p) {
        return switch (p.getSaleMode()) {
            case EACH -> p.getSellPriceCents();
            case LOOSE -> {
                Long step = p.getStepBaseQty();
                Long ppu  = p.getPricePerBaseUnitCents();
                yield (step == null || ppu == null) ? null : step * ppu;
            }
            case VARIANT -> p.getVariants().stream()
                .filter(ProductVariant::isActive)
                .mapToLong(ProductVariant::getSellPriceCents)
                .min().stream().boxed().findFirst().orElse(null);
        };
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
