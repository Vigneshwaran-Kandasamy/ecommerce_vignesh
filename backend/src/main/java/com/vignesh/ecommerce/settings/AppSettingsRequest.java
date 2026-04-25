package com.vignesh.ecommerce.settings;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AppSettingsRequest(
    @NotBlank @Size(max = 120) String brandName,
    @Size(max = 1024) String brandLogoUrl,
    @Size(max = 1024) String faviconUrl,
    @Size(max = 120) String brandFont,
    @Min(10) @Max(48) Integer brandFontSize,
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$",
             message = "brandColor must be a 6-digit hex like #1a73e8") String brandColor,
    @Min(24) @Max(40) Integer brandLogoSize,
    @Pattern(regexp = "^(square|rounded-sm|rounded-md|rounded-lg|pill|circle)$",
             message = "brandLogoShape must be one of: square, rounded-sm, rounded-md, rounded-lg, pill, circle")
    String brandLogoShape
) {}
