package com.vignesh.ecommerce.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vignesh.ecommerce.product.ProductRepository;
import com.vignesh.ecommerce.product.ProductRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ProductIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ProductRepository repo;

    @BeforeEach
    void cleanup() {
        repo.deleteAll();
    }

    private ProductRequest req(String sku, String name) {
        return req(sku, name, "Beverages", "Honey");
    }

    private ProductRequest req(String sku, String name, String type, String subType) {
        return new ProductRequest(sku, name, "desc", 1500, 1200,
            "INR", new BigDecimal("9.00"), new BigDecimal("9.00"), 5, "500 g", type, subType, null, true,
            null, null, null, null, null, null, null);
    }

    @Test void create_get_update_delete_roundTrip() throws Exception {
        // Create
        MvcResult created = mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("INT-1", "Original"))))
            .andExpect(status().isCreated())
            .andReturn();
        JsonNode createdBody = json.readTree(created.getResponse().getContentAsString());
        long id = createdBody.get("id").asLong();
        assertThat(createdBody.get("sku").asText()).isEqualTo("INT-1");

        // Listed in active
        mvc.perform(get("/api/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id==" + id + ")].name").exists());

        // Update
        mvc.perform(put("/api/admin/products/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("IGNORED", "Updated"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Updated"))
            .andExpect(jsonPath("$.sku").value("INT-1")); // SKU read-only

        // Delete
        mvc.perform(delete("/api/admin/products/" + id)).andExpect(status().isNoContent());

        // Gone
        mvc.perform(get("/api/products/" + id)).andExpect(status().isNotFound());
    }

    @Test void create_blankSku_autoGenerates() throws Exception {
        MvcResult res = mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("", "Auto"))))
            .andExpect(status().isCreated())
            .andReturn();
        String sku = json.readTree(res.getResponse().getContentAsString()).get("sku").asText();
        assertThat(sku).startsWith("SKU-").hasSize(12);
    }

    @Test void create_duplicateSku_returns409() throws Exception {
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("DUP-1", "First"))))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("DUP-1", "Second"))))
            .andExpect(status().isConflict());
    }

    @Test void inactiveProductHiddenFromPublicList() throws Exception {
        ProductRequest inactive = new ProductRequest("HID-1", "Hidden", null, 0, 0, "INR",
            BigDecimal.ZERO, BigDecimal.ZERO, 0, null, null, null, null, false,
            null, null, null, null, null, null, null);
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(inactive)))
            .andExpect(status().isCreated());

        mvc.perform(get("/api/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.sku=='HID-1')]").isEmpty());

        // Admin sees all
        mvc.perform(get("/api/admin/products"))
            .andExpect(jsonPath("$[?(@.sku=='HID-1')]").exists());
    }

    @Test void typeAndSubType_roundTripAndAreListedDistinct() throws Exception {
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("T-1", "Honey 250ml", "Beverages", "Honey"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.productType").value("Beverages"))
            .andExpect(jsonPath("$.productSubType").value("Honey"));
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("T-2", "Honey 500ml", "Beverages", "Honey"))))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/admin/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req("T-3", "Tea 100g", "Beverages", "Tea"))))
            .andExpect(status().isCreated());

        // Distinct list of types
        mvc.perform(get("/api/admin/products/types"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0]").value("Beverages"));

        // Distinct sub-types filtered by type
        mvc.perform(get("/api/admin/products/sub-types").param("type", "Beverages"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0]").value("Honey"))
            .andExpect(jsonPath("$[1]").value("Tea"));

        // Without type, returns all distinct sub-types
        mvc.perform(get("/api/admin/products/sub-types"))
            .andExpect(jsonPath("$.length()").value(2));
    }
}
