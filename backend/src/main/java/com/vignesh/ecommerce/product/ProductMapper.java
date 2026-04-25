package com.vignesh.ecommerce.product;

import java.math.BigDecimal;

final class ProductMapper {

    private ProductMapper() {}

    static ProductDto toDto(Product p) {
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
            p.getUpdatedAt()
        );
    }

    /** Applies request fields to entity. SKU is set by the service when blank. */
    static void apply(ProductRequest req, Product p) {
        p.setName(req.name());
        p.setDescription(req.description());
        p.setMrpCents(req.mrpCents());
        p.setSellPriceCents(req.sellPriceCents());
        p.setCurrency(req.currency() == null ? "INR" : req.currency().toUpperCase());
        p.setCgstRate(req.cgstRate() == null ? BigDecimal.ZERO : req.cgstRate());
        p.setSgstRate(req.sgstRate() == null ? BigDecimal.ZERO : req.sgstRate());
        p.setStockQty(req.stockQty());
        p.setMeasurement(blankToNull(req.measurement()));
        p.setProductType(blankToNull(req.productType()));
        p.setProductSubType(blankToNull(req.productSubType()));
        p.setImageUrl(req.imageUrl());
        p.setActive(req.active() == null ? true : req.active());
    }

    private static String blankToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
