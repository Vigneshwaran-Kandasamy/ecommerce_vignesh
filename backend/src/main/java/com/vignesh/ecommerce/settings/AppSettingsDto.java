package com.vignesh.ecommerce.settings;

public record AppSettingsDto(
    String brandName,
    String brandLogoUrl,
    String faviconUrl,
    String brandFont,
    Integer brandFontSize,
    String brandColor,
    Integer brandLogoSize,
    String brandLogoShape
) {
    static AppSettingsDto from(AppSettings s) {
        return new AppSettingsDto(
            s.getBrandName(), s.getBrandLogoUrl(), s.getFaviconUrl(),
            s.getBrandFont(), s.getBrandFontSize(),
            s.getBrandColor(), s.getBrandLogoSize(), s.getBrandLogoShape());
    }
}
