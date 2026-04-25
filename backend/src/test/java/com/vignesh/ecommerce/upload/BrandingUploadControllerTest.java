package com.vignesh.ecommerce.upload;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BrandingUploadController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UploadTestSupport.class)
class BrandingUploadControllerTest {

    @Autowired MockMvc mvc;

    private static byte[] pngBytes(int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    @Test void uploadLogo_validPng_returnsResizedPng() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", pngBytes(500, 200));
        mvc.perform(multipart("/api/admin/uploads/branding").file(file).param("kind", "logo"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.contentType").value("image/png"))
            .andExpect(jsonPath("$.url").value(org.hamcrest.Matchers.startsWith("/uploads/branding/")));
    }

    @Test void uploadFavicon_validPng_succeeds() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "fav.png", "image/png", pngBytes(128, 128));
        mvc.perform(multipart("/api/admin/uploads/branding").file(file).param("kind", "favicon"))
            .andExpect(status().isOk());
    }

    @Test void upload_invalidKind_returns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "x.png", "image/png", pngBytes(10, 10));
        mvc.perform(multipart("/api/admin/uploads/branding").file(file).param("kind", "banner"))
            .andExpect(status().isBadRequest());
    }

    @Test void upload_unsupportedTypeForKind_returns415() throws Exception {
        // GIF isn't allowed for favicon
        MockMultipartFile file = new MockMultipartFile("file", "x.gif", "image/gif", new byte[]{1, 2});
        mvc.perform(multipart("/api/admin/uploads/branding").file(file).param("kind", "favicon"))
            .andExpect(status().isUnsupportedMediaType());
    }

    @Test void upload_emptyFile_returns400() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "x.png", "image/png", new byte[0]);
        mvc.perform(multipart("/api/admin/uploads/branding").file(file).param("kind", "logo"))
            .andExpect(status().isBadRequest());
    }
}
