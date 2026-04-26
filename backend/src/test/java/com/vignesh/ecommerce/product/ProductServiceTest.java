package com.vignesh.ecommerce.product;

import com.vignesh.ecommerce.common.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository repo;
    @Mock ProductVariantRepository variantRepo;
    @InjectMocks ProductService service;

    private Product entity;

    @BeforeEach
    void setUp() {
        entity = new Product();
        entity.setId(7L);
        entity.setSku("SKU-EXISTING");
        entity.setName("Widget");
        entity.setMrpCents(1500);
        entity.setSellPriceCents(1200);
        entity.setCurrency("INR");
        entity.setCgstRate(new BigDecimal("9.00"));
        entity.setSgstRate(new BigDecimal("9.00"));
        entity.setStockQty(10);
        entity.setActive(true);
    }

    @Test void listActive_mapsActiveProducts() {
        when(repo.findAllByActiveTrueOrderByIdDesc()).thenReturn(List.of(entity));
        List<ProductDto> out = service.listActive();
        assertThat(out).hasSize(1);
        assertThat(out.get(0).sku()).isEqualTo("SKU-EXISTING");
    }

    @Test void listAll_mapsAllProducts() {
        when(repo.findAllByOrderByIdDesc()).thenReturn(List.of(entity));
        assertThat(service.listAll()).hasSize(1);
    }

    @Test void get_returnsDto() {
        when(repo.findById(7L)).thenReturn(Optional.of(entity));
        assertThat(service.get(7L).id()).isEqualTo(7L);
    }

    @Test void get_throwsWhenMissing() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(99L)).isInstanceOf(NotFoundException.class);
    }

    @Test void create_withProvidedSku_savesAsIs() {
        ProductRequest req = new ProductRequest("MY-SKU", "Name", "desc", 1000, 800,
            "INR", BigDecimal.ZERO, BigDecimal.ZERO, 5, "500 g", "Beverages", "Honey", null, true,
            null, null, null, null, null, null, null);
        when(repo.existsBySku("MY-SKU")).thenReturn(false);
        when(repo.save(any(Product.class))).thenAnswer(inv -> { Product p = inv.getArgument(0); p.setId(1L); return p; });
        ProductDto out = service.create(req);
        assertThat(out.sku()).isEqualTo("MY-SKU");
        assertThat(out.productType()).isEqualTo("Beverages");
        assertThat(out.productSubType()).isEqualTo("Honey");
        verify(repo).save(any(Product.class));
    }

    @Test void create_withBlankSku_generatesOne() {
        ProductRequest req = new ProductRequest(" ", "Name", "desc", 1000, 800,
            "INR", BigDecimal.ZERO, BigDecimal.ZERO, 5, null, null, null, null, true,
            null, null, null, null, null, null, null);
        when(repo.existsBySku(anyString())).thenReturn(false);
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductDto out = service.create(req);
        assertThat(out.sku()).startsWith("SKU-").hasSize(12);
    }

    @Test void create_duplicateSku_throwsConflict() {
        ProductRequest req = new ProductRequest("DUPE", "Name", "desc", 1000, 800,
            "INR", BigDecimal.ZERO, BigDecimal.ZERO, 5, null, null, null, null, true,
            null, null, null, null, null, null, null);
        when(repo.existsBySku("DUPE")).thenReturn(true);
        assertThatThrownBy(() -> service.create(req)).isInstanceOf(DataIntegrityViolationException.class);
        verify(repo, never()).save(any(Product.class));
    }

    @Test void update_appliesFieldsAndSaves() {
        ProductRequest req = new ProductRequest("IGNORED", "Updated", "desc2", 2000, 1800,
            "USD", new BigDecimal("5.00"), new BigDecimal("5.00"), 7, "1 kg", null, null, "/u.jpg", false,
            null, null, null, null, null, null, null);
        when(repo.findById(7L)).thenReturn(Optional.of(entity));
        when(repo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductDto out = service.update(7L, req);
        assertThat(out.name()).isEqualTo("Updated");
        assertThat(out.currency()).isEqualTo("USD");
        assertThat(out.active()).isFalse();
        // SKU is read-only on update.
        assertThat(out.sku()).isEqualTo("SKU-EXISTING");
    }

    @Test void update_missingThrows() {
        ProductRequest req = new ProductRequest(null, "n", null, 0, 0, "INR",
            BigDecimal.ZERO, BigDecimal.ZERO, 0, null, null, null, null, true,
            null, null, null, null, null, null, null);
        when(repo.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(404L, req)).isInstanceOf(NotFoundException.class);
    }

    @Test void listProductTypes_delegatesToRepo() {
        when(repo.findDistinctProductTypes()).thenReturn(List.of("Beverages", "Snacks"));
        assertThat(service.listProductTypes()).containsExactly("Beverages", "Snacks");
    }

    @Test void listProductSubTypes_filtersByTypeWhenProvided() {
        when(repo.findDistinctProductSubTypesByType("Beverages")).thenReturn(List.of("Honey", "Tea"));
        assertThat(service.listProductSubTypes("Beverages")).containsExactly("Honey", "Tea");
        verify(repo, never()).findDistinctProductSubTypes();
    }

    @Test void listProductSubTypes_returnsAllWhenTypeBlank() {
        when(repo.findDistinctProductSubTypes()).thenReturn(List.of("Honey"));
        assertThat(service.listProductSubTypes("  ")).containsExactly("Honey");
        verify(repo, never()).findDistinctProductSubTypesByType(anyString());
    }

    @Test void delete_existingDelegatesToRepo() {
        when(repo.existsById(7L)).thenReturn(true);
        service.delete(7L);
        verify(repo).deleteById(7L);
    }

    @Test void delete_missingThrows() {
        when(repo.existsById(404L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(404L)).isInstanceOf(NotFoundException.class);
    }
}
