package com.vignesh.ecommerce.settings;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AppSettingsRequest(
    @NotBlank @Size(max = 120) String brandName,
    @Size(max = 1024) String brandLogoUrl,
    @Size(max = 1024) String faviconUrl
) {}
