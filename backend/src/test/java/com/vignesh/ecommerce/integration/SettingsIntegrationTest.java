package com.vignesh.ecommerce.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vignesh.ecommerce.settings.AppSettingsRepository;
import com.vignesh.ecommerce.settings.AppSettingsRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class SettingsIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AppSettingsRepository repo;

    @BeforeEach
    void cleanup() {
        repo.deleteAll();
    }

    @Test void getSettings_createsDefaultOnFirstCall() throws Exception {
        mvc.perform(get("/api/settings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.brandName").value("My Store"));
    }

    @Test void updateThenGet_persistsValues() throws Exception {
        AppSettingsRequest req = new AppSettingsRequest(
            "Acme", "/u/logo.png", "/u/fav.ico", "Roboto", 18, "#1a73e8", 32, "rounded-md");
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(req)))
            .andExpect(status().isOk());

        mvc.perform(get("/api/settings"))
            .andExpect(jsonPath("$.brandName").value("Acme"))
            .andExpect(jsonPath("$.brandLogoUrl").value("/u/logo.png"))
            .andExpect(jsonPath("$.faviconUrl").value("/u/fav.ico"))
            .andExpect(jsonPath("$.brandFont").value("Roboto"))
            .andExpect(jsonPath("$.brandFontSize").value(18))
            .andExpect(jsonPath("$.brandColor").value("#1a73e8"))
            .andExpect(jsonPath("$.brandLogoSize").value(32))
            .andExpect(jsonPath("$.brandLogoShape").value("rounded-md"));
    }
}
