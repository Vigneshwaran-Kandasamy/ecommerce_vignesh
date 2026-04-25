package com.vignesh.ecommerce.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppSettingsServiceTest {

    @Mock AppSettingsRepository repo;
    @InjectMocks AppSettingsService service;

    @Test void get_createsDefaultWhenMissing() {
        when(repo.findById(AppSettings.SINGLETON_ID)).thenReturn(Optional.empty());
        when(repo.save(any(AppSettings.class))).thenAnswer(inv -> inv.getArgument(0));
        AppSettingsDto out = service.get();
        assertThat(out.brandName()).isEqualTo("My Store");
    }

    @Test void get_returnsExisting() {
        AppSettings s = new AppSettings();
        s.setId(AppSettings.SINGLETON_ID);
        s.setBrandName("Acme");
        s.setBrandLogoUrl("/u/logo.png");
        when(repo.findById(AppSettings.SINGLETON_ID)).thenReturn(Optional.of(s));
        AppSettingsDto out = service.get();
        assertThat(out.brandName()).isEqualTo("Acme");
        assertThat(out.brandLogoUrl()).isEqualTo("/u/logo.png");
    }

    @Test void update_trimsBrandNameAndConvertsBlanksToNull() {
        AppSettings existing = new AppSettings();
        existing.setId(AppSettings.SINGLETON_ID);
        existing.setBrandName("Old");
        when(repo.findById(AppSettings.SINGLETON_ID)).thenReturn(Optional.of(existing));
        when(repo.save(any(AppSettings.class))).thenAnswer(inv -> inv.getArgument(0));

        AppSettingsRequest req = new AppSettingsRequest(
            "  Acme Corp  ", "  ", "", "  ", null, "  ", null, "  ");
        AppSettingsDto out = service.update(req);

        ArgumentCaptor<AppSettings> cap = ArgumentCaptor.forClass(AppSettings.class);
        org.mockito.Mockito.verify(repo).save(cap.capture());
        assertThat(cap.getValue().getBrandName()).isEqualTo("Acme Corp");
        assertThat(out.brandLogoUrl()).isNull();
        assertThat(out.faviconUrl()).isNull();
        assertThat(out.brandFont()).isNull();
        assertThat(out.brandFontSize()).isNull();
        assertThat(out.brandColor()).isNull();
        assertThat(out.brandLogoSize()).isNull();
        assertThat(out.brandLogoShape()).isNull();
    }

    @Test void update_persistsBrandFontAndSize() {
        AppSettings existing = new AppSettings();
        existing.setId(AppSettings.SINGLETON_ID);
        existing.setBrandName("Old");
        when(repo.findById(AppSettings.SINGLETON_ID)).thenReturn(Optional.of(existing));
        when(repo.save(any(AppSettings.class))).thenAnswer(inv -> inv.getArgument(0));

        AppSettingsRequest req = new AppSettingsRequest(
            "Acme", null, null, "  Roboto  ", 22, null, null, null);
        AppSettingsDto out = service.update(req);

        ArgumentCaptor<AppSettings> cap = ArgumentCaptor.forClass(AppSettings.class);
        org.mockito.Mockito.verify(repo).save(cap.capture());
        assertThat(cap.getValue().getBrandFont()).isEqualTo("Roboto");
        assertThat(cap.getValue().getBrandFontSize()).isEqualTo(22);
        assertThat(out.brandFont()).isEqualTo("Roboto");
        assertThat(out.brandFontSize()).isEqualTo(22);
    }

    @Test void update_persistsBrandColorAndLogoSize() {
        AppSettings existing = new AppSettings();
        existing.setId(AppSettings.SINGLETON_ID);
        existing.setBrandName("Old");
        when(repo.findById(AppSettings.SINGLETON_ID)).thenReturn(Optional.of(existing));
        when(repo.save(any(AppSettings.class))).thenAnswer(inv -> inv.getArgument(0));

        AppSettingsRequest req = new AppSettingsRequest(
            "Acme", null, null, null, null, "  #1A73E8  ", 36, null);
        AppSettingsDto out = service.update(req);

        ArgumentCaptor<AppSettings> cap = ArgumentCaptor.forClass(AppSettings.class);
        org.mockito.Mockito.verify(repo).save(cap.capture());
        assertThat(cap.getValue().getBrandColor()).isEqualTo("#1A73E8");
        assertThat(cap.getValue().getBrandLogoSize()).isEqualTo(36);
        assertThat(out.brandColor()).isEqualTo("#1A73E8");
        assertThat(out.brandLogoSize()).isEqualTo(36);
    }

    @Test void update_persistsBrandLogoShape() {
        AppSettings existing = new AppSettings();
        existing.setId(AppSettings.SINGLETON_ID);
        existing.setBrandName("Old");
        when(repo.findById(AppSettings.SINGLETON_ID)).thenReturn(Optional.of(existing));
        when(repo.save(any(AppSettings.class))).thenAnswer(inv -> inv.getArgument(0));

        AppSettingsRequest req = new AppSettingsRequest(
            "Acme", null, null, null, null, null, null, "  circle  ");
        AppSettingsDto out = service.update(req);

        ArgumentCaptor<AppSettings> cap = ArgumentCaptor.forClass(AppSettings.class);
        org.mockito.Mockito.verify(repo).save(cap.capture());
        assertThat(cap.getValue().getBrandLogoShape()).isEqualTo("circle");
        assertThat(out.brandLogoShape()).isEqualTo("circle");
    }
}
