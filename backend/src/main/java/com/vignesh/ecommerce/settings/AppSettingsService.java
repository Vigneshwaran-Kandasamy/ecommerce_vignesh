package com.vignesh.ecommerce.settings;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppSettingsService {

    private final AppSettingsRepository repo;

    public AppSettingsService(AppSettingsRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public AppSettingsDto get() {
        return AppSettingsDto.from(loadOrCreate());
    }

    public AppSettingsDto update(AppSettingsRequest req) {
        AppSettings s = loadOrCreate();
        s.setBrandName(req.brandName().trim());
        s.setBrandLogoUrl(blankToNull(req.brandLogoUrl()));
        s.setFaviconUrl(blankToNull(req.faviconUrl()));
        s.setBrandFont(blankToNull(req.brandFont()));
        s.setBrandFontSize(req.brandFontSize());
        s.setBrandColor(blankToNull(req.brandColor()));
        s.setBrandLogoSize(req.brandLogoSize());
        s.setBrandLogoShape(blankToNull(req.brandLogoShape()));
        return AppSettingsDto.from(repo.save(s));
    }

    private AppSettings loadOrCreate() {
        return repo.findById(AppSettings.SINGLETON_ID).orElseGet(() -> {
            AppSettings fresh = new AppSettings();
            fresh.setId(AppSettings.SINGLETON_ID);
            fresh.setBrandName("My Store");
            return repo.save(fresh);
        });
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
