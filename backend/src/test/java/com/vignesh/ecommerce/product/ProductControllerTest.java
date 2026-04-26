package com.vignesh.ecommerce.product;

import com.vignesh.ecommerce.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired MockMvc mvc;
    @MockBean ProductService service;

    private ProductDto sample(long id) {
        return new ProductDto(id, "SKU-" + id, "Name " + id, "desc", 1500, 1200, "INR",
            new BigDecimal("9.00"), new BigDecimal("9.00"), 5, "500 g", "Beverages", "Honey", null, true,
            Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-01-02T00:00:00Z"),
            SaleMode.EACH, null, null, null, null, null, 1200L, List.of());
    }

    @Test void list_returnsActiveProducts() throws Exception {
        when(service.listActive()).thenReturn(List.of(sample(1L), sample(2L)));
        mvc.perform(get("/api/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].sku").value("SKU-1"));
    }

    @Test void get_returnsProduct() throws Exception {
        when(service.get(7L)).thenReturn(sample(7L));
        mvc.perform(get("/api/products/7"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(7))
            .andExpect(jsonPath("$.name").value("Name 7"));
    }

    @Test void get_missingReturns404() throws Exception {
        when(service.get(eq(99L))).thenThrow(new NotFoundException("Product 99 not found"));
        mvc.perform(get("/api/products/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }
}
