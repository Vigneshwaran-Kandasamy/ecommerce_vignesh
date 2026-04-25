package com.vignesh.ecommerce.upload;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Exposes the upload directory as a static resource handler so requests to
 * {@code /uploads/<filename>} return the bytes from disk.
 */
@Configuration
@EnableConfigurationProperties(UploadProperties.class)
public class WebMvcUploadConfig implements WebMvcConfigurer {

    private final UploadProperties props;

    public WebMvcUploadConfig(UploadProperties props) {
        this.props = props;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = "file:" + Paths.get(props.getDir()).toAbsolutePath().normalize() + "/";
        registry.addResourceHandler(props.getUrlPrefix() + "/**")
            .addResourceLocations(location);
    }
}
