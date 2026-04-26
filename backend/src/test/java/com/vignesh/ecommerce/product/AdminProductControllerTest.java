package com.vignesh.ecommerce.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vignesh.ecommerce.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminProductControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockBean ProductService service;

    private ProductDto sample(long id) {
        return new ProductDto(id, "SKU-" + id, "Name " + id, "desc", 1000, 900, "INR",
            BigDecimal.ZERO, BigDecimal.ZERO, 3, "1 kg", "Beverages", "Honey", null, true,
            Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-01-02T00:00:00Z"),
            SaleMode.EACH, null, null, null, null, null, 900L, List.of());
    }

    private ProductRequest validRequest() {
        return new ProductRequest("MY-SKU", "Widget", "desc", 1000, 800,
            "INR", BigDecimal.ZERO, BigDecimal.ZERO, 5, "500 g", "Beverages", "Honey", null, true,
            null, null, null, null, null, null, null);
    }

    @Test void listAll_returnsAllProducts() throws Exception {
        when(service.listAll()).thenReturn(List.of(sample(1L)));
        mvc.perform(get("/api/admin/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test void create_returns201WithLocation() throws Exception {
        when(service.create(any(ProductRequest.class))).thenReturn(sample(42L));
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(validRequest())))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/products/42"))
            .andExpect(jsonPath("$.sku").value("SKU-42"));
    }

    @Test void create_validationFailureReturns400() throws Exception {
        // name blank, currency wrong length
        ProductRequest bad = new ProductRequest(null, "", null, 0, 0, "X",
            BigDecimal.ZERO, BigDecimal.ZERO, 0, null, null, null, null, true,
            null, null, null, null, null, null, null);
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(bad)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
        verify(service, never()).create(any());
    }

    @Test void listTypes_returnsDistinctValues() throws Exception {
        when(service.listProductTypes()).thenReturn(List.of("Beverages", "Snacks"));
        mvc.perform(get("/api/admin/products/types"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0]").value("Beverages"));
    }

    @Test void listSubTypes_filtersByType() throws Exception {
        when(service.listProductSubTypes("Beverages")).thenReturn(List.of("Honey", "Tea"));
        mvc.perform(get("/api/admin/products/sub-types").param("type", "Beverages"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0]").value("Honey"));
    }

    @Test void listSubTypes_withoutTypeReturnsAll() throws Exception {
        when(service.listProductSubTypes(null)).thenReturn(List.of("Honey", "Laptop"));
        mvc.perform(get("/api/admin/products/sub-types"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test void create_duplicateSkuReturns409() throws Exception {
        when(service.create(any(ProductRequest.class)))
            .thenThrow(new DataIntegrityViolationException("SKU already exists: MY-SKU"));
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(validRequest())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test void update_returnsUpdatedProduct() throws Exception {
        when(service.update(eq(7L), any(ProductRequest.class))).thenReturn(sample(7L));
        mvc.perform(put("/api/admin/products/7")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(validRequest())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(7));
    }

    @Test void update_missingReturns404() throws Exception {
        when(service.update(eq(99L), any(ProductRequest.class)))
            .thenThrow(new NotFoundException("Product 99 not found"));
        mvc.perform(put("/api/admin/products/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(validRequest())))
            .andExpect(status().isNotFound());
    }

    @Test void delete_returns204() throws Exception {
        doNothing().when(service).delete(7L);
        mvc.perform(delete("/api/admin/products/7"))
            .andExpect(status().isNoContent());
        verify(service).delete(7L);
    }

    @Test void delete_missingReturns404() throws Exception {
        doThrow(new NotFoundException("Product 99 not found")).when(service).delete(99L);
        mvc.perform(delete("/api/admin/products/99"))
            .andExpect(status().isNotFound());
    }
}
