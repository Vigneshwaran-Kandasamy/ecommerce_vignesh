package com.vignesh.ecommerce.settings;

public record AppSettingsDto(
    String brandName,
    String brandLogoUrl,
    String faviconUrl
) {
    static AppSettingsDto from(AppSettings s) {
        return new AppSettingsDto(s.getBrandName(), s.getBrandLogoUrl(), s.getFaviconUrl());
    }
}
