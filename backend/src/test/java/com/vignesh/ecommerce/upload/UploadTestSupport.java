package com.vignesh.ecommerce.upload;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Shared test scaffolding for upload slice tests: a real on-disk temp dir
 *  exposed as the {@link UploadProperties} bean so that {@link WebMvcUploadConfig}
 *  can resolve {@code dir} during MVC context startup. */
@TestConfiguration
class UploadTestSupport {

    static final Path TEMP_DIR;

    static {
        try {
            TEMP_DIR = Files.createTempDirectory("upload-test-");
            TEMP_DIR.toFile().deleteOnExit();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Bean
    @Primary
    UploadProperties uploadProperties() {
        UploadProperties p = new UploadProperties();
        p.setDir(TEMP_DIR.toString());
        p.setUrlPrefix("/uploads");
        return p;
    }
}
