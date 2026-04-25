package com.vignesh.ecommerce.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired ProductRepository repo;

    private Product newProduct(String sku, boolean active) {
        Product p = new Product();
        p.setSku(sku);
        p.setName("Item " + sku);
        p.setMrpCents(1000);
        p.setSellPriceCents(900);
        p.setCurrency("INR");
        p.setCgstRate(BigDecimal.ZERO);
        p.setSgstRate(BigDecimal.ZERO);
        p.setStockQty(5);
        p.setActive(active);
        return p;
    }

    @Test void findAllByActiveTrueOrderByIdDesc_excludesInactive() {
        repo.save(newProduct("A1", true));
        repo.save(newProduct("A2", false));
        repo.save(newProduct("A3", true));

        var list = repo.findAllByActiveTrueOrderByIdDesc();
        assertThat(list).extracting(Product::getSku).containsExactly("A3", "A1");
    }

    @Test void findAllByOrderByIdDesc_returnsAllSorted() {
        repo.save(newProduct("B1", true));
        repo.save(newProduct("B2", false));
        var list = repo.findAllByOrderByIdDesc();
        assertThat(list).extracting(Product::getSku).containsExactly("B2", "B1");
    }

    @Test void findBySku_returnsOptional() {
        repo.save(newProduct("FIND-ME", true));
        assertThat(repo.findBySku("FIND-ME")).isPresent();
        assertThat(repo.findBySku("NOPE")).isEmpty();
    }

    @Test void existsBySku_reportsCorrectly() {
        repo.save(newProduct("EX-1", true));
        assertThat(repo.existsBySku("EX-1")).isTrue();
        assertThat(repo.existsBySku("EX-2")).isFalse();
    }

    @Test void uniqueSkuConstraintEnforced() {
        repo.save(newProduct("UNI-1", true));
        Product dup = newProduct("UNI-1", true);
        assertThatThrownBy(() -> repo.saveAndFlush(dup))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test void prePersistPopulatesTimestamps() {
        Product p = repo.saveAndFlush(newProduct("TS-1", true));
        assertThat(p.getCreatedAt()).isNotNull();
        assertThat(p.getUpdatedAt()).isNotNull();
    }
}
