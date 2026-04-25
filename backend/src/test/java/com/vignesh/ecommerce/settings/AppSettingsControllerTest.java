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
        when(service.get()).thenReturn(new AppSettingsDto("Acme", "/u/logo.png", null));
        mvc.perform(get("/api/settings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.brandName").value("Acme"));
    }

    @Test void update_returnsUpdatedSettings() throws Exception {
        when(service.update(any(AppSettingsRequest.class)))
            .thenReturn(new AppSettingsDto("New Brand", null, null));
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(new AppSettingsRequest("New Brand", null, null))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.brandName").value("New Brand"));
    }

    @Test void update_blankBrandNameReturns400() throws Exception {
        mvc.perform(put("/api/admin/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(new AppSettingsRequest("", null, null))))
            .andExpect(status().isBadRequest());
        verify(service, never()).update(any());
    }
}
