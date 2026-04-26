package com.vignesh.ecommerce.product;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductMapperTest {

    @Test void toDto_copiesAllFields() {
        Product p = new Product();
        p.setId(1L);
        p.setSku("S");
        p.setName("N");
        p.setDescription("D");
        p.setMrpCents(100);
        p.setSellPriceCents(80);
        p.setCurrency("INR");
        p.setCgstRate(new BigDecimal("9.00"));
        p.setSgstRate(new BigDecimal("9.00"));
        p.setStockQty(3);
        p.setMeasurement("500 g");
        p.setImageUrl("/i.jpg");
        p.setActive(true);

        ProductDto dto = ProductMapper.toDto(p);
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.sku()).isEqualTo("S");
        assertThat(dto.name()).isEqualTo("N");
        assertThat(dto.measurement()).isEqualTo("500 g");
        assertThat(dto.imageUrl()).isEqualTo("/i.jpg");
        assertThat(dto.active()).isTrue();
    }

    @Test void apply_defaultsCurrencyToInrWhenNull() {
        Product p = new Product();
        ProductRequest req = new ProductRequest(null, "n", null, 0, 0, null,
            null, null, 0, null, null, null, null, null,
            null, null, null, null, null, null, null);
        ProductMapper.apply(req, p);
        assertThat(p.getCurrency()).isEqualTo("INR");
        assertThat(p.getCgstRate()).isEqualByComparingTo("0.00");
        assertThat(p.getSgstRate()).isEqualByComparingTo("0.00");
        assertThat(p.isActive()).isTrue();
    }

    @Test void apply_uppercasesCurrency() {
        Product p = new Product();
        ProductRequest req = new ProductRequest(null, "n", null, 0, 0, "usd",
            BigDecimal.ZERO, BigDecimal.ZERO, 0, null, null, null, null, true,
            null, null, null, null, null, null, null);
        ProductMapper.apply(req, p);
        assertThat(p.getCurrency()).isEqualTo("USD");
    }

    @Test void apply_trimsMeasurement() {
        Product p = new Product();
        ProductRequest req = new ProductRequest(null, "n", null, 0, 0, "INR",
            BigDecimal.ZERO, BigDecimal.ZERO, 0, "  1 kg  ", null, null, null, true,
            null, null, null, null, null, null, null);
        ProductMapper.apply(req, p);
        assertThat(p.getMeasurement()).isEqualTo("1 kg");
    }

    @Test void apply_nullActiveDefaultsToTrue() {
        Product p = new Product();
        p.setActive(false);
        ProductRequest req = new ProductRequest(null, "n", null, 0, 0, "INR",
            BigDecimal.ZERO, BigDecimal.ZERO, 0, null, null, null, null, null,
            null, null, null, null, null, null, null);
        ProductMapper.apply(req, p);
        assertThat(p.isActive()).isTrue();
    }

    @Test void apply_trimsTypeAndSubTypeAndBlanksToNull() {
        Product p = new Product();
        ProductRequest req = new ProductRequest(null, "n", null, 0, 0, "INR",
            BigDecimal.ZERO, BigDecimal.ZERO, 0, null, "  Beverages  ", "   ", null, true,
            null, null, null, null, null, null, null);
        ProductMapper.apply(req, p);
        assertThat(p.getProductType()).isEqualTo("Beverages");
        assertThat(p.getProductSubType()).isNull();
    }

    @Test void toDto_includesTypeAndSubType() {
        Product p = new Product();
        p.setProductType("Beverages");
        p.setProductSubType("Honey");
        ProductDto dto = ProductMapper.toDto(p);
        assertThat(dto.productType()).isEqualTo("Beverages");
        assertThat(dto.productSubType()).isEqualTo("Honey");
    }
}
