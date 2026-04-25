package com.vignesh.ecommerce.settings;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppSettingsController.class)
@AutoConfigureMockMvc(addFilters = false)
class AppSettingsControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockBean AppSettingsService service;

    @Test void get_returnsSettings() throws Exception {
        when(service.get()).thenReturn(
            new AppSettingsDto("Acme", "/u/logo.png", null, "Roboto", 18, "#1a73e8", 32, "circle"));
        mvc.perform(get("/api/settings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.brandName").value("Acme"))
            .andExpect(jsonPath("$.brandFont").value("Roboto"))
            .andExpect(jsonPath("$.brandFontSize").value(18))
            .andExpect(jsonPath("$.brandColor").value("#1a73e8"))
            .andExpect(jsonPath("$.brandLogoSize").value(32))
            .andExpect(jsonPath("$.brandLogoShape").value("circle"));
    }

    @Test void update_returnsUpdatedSettings() throws Exception {
        when(service.update(any(AppSettingsRequest.class)))
            .thenReturn(new AppSettingsDto("New Brand", null, null, "Inter", 20, "#ff0000", 28, "rounded-md"));
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new AppSettingsRequest("New Brand", null, null, "Inter", 20, "#ff0000", 28, "rounded-md"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.brandName").value("New Brand"))
            .andExpect(jsonPath("$.brandFont").value("Inter"))
            .andExpect(jsonPath("$.brandFontSize").value(20))
            .andExpect(jsonPath("$.brandColor").value("#ff0000"))
            .andExpect(jsonPath("$.brandLogoSize").value(28))
            .andExpect(jsonPath("$.brandLogoShape").value("rounded-md"));
    }

    @Test void update_blankBrandNameReturns400() throws Exception {
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new AppSettingsRequest("", null, null, null, null, null, null, null))))
            .andExpect(status().isBadRequest());
        verify(service, never()).update(any());
    }

    @Test void update_outOfRangeFontSizeReturns400() throws Exception {
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new AppSettingsRequest("Brand", null, null, null, 99, null, null, null))))
            .andExpect(status().isBadRequest());
        verify(service, never()).update(any());
    }

    @Test void update_invalidBrandColorReturns400() throws Exception {
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new AppSettingsRequest("Brand", null, null, null, null, "red", null, null))))
            .andExpect(status().isBadRequest());
        verify(service, never()).update(any());
    }

    @Test void update_outOfRangeLogoSizeReturns400() throws Exception {
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new AppSettingsRequest("Brand", null, null, null, null, null, 50, null))))
            .andExpect(status().isBadRequest());
        verify(service, never()).update(any());
    }

    @Test void update_invalidLogoShapeReturns400() throws Exception {
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                    new AppSettingsRequest("Brand", null, null, null, null, null, null, "triangle"))))
            .andExpect(status().isBadRequest());
        verify(service, never()).update(any());
    }
}
