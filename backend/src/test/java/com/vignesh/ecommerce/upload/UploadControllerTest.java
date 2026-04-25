package com.vignesh.ecommerce.upload;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UploadController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UploadTestSupport.class)
class UploadControllerTest {

    @Autowired MockMvc mvc;

    @Test void upload_validPng_returns200WithUrl() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[]{1, 2, 3});
        mvc.perform(multipart("/api/admin/uploads").file(file))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.url").exists())
            .andExpect(jsonPath("$.contentType").value("image/png"));
    }

    @Test void upload_emptyFile_returns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[0]);
        mvc.perform(multipart("/api/admin/uploads").file(file))
            .andExpect(status().isBadRequest());
    }

    @Test void upload_unsupportedType_returns415() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.gif", "image/gif", new byte[]{1, 2});
        mvc.perform(multipart("/api/admin/uploads").file(file))
            .andExpect(status().isUnsupportedMediaType());
    }

    @Test void upload_missingContentType_returns415() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", null, new byte[]{1, 2});
        mvc.perform(multipart("/api/admin/uploads").file(file))
            .andExpect(status().isUnsupportedMediaType());
    }
}
