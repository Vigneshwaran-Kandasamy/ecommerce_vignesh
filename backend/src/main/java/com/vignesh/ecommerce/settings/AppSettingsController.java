package com.vignesh.ecommerce.settings;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public read of branding so the storefront/header can render it without auth.
 * The PUT lives at /api/admin/settings so the security chain (M4) can lock it
 * behind ROLE_ADMIN.
 */
@RestController
public class AppSettingsController {

    private final AppSettingsService service;

    public AppSettingsController(AppSettingsService service) {
        this.service = service;
    }

    @GetMapping("/api/settings")
    public AppSettingsDto get() {
        return service.get();
    }

    @PutMapping("/api/admin/settings")
    public AppSettingsDto update(@Valid @RequestBody AppSettingsRequest req) {
        return service.update(req);
    }
}
