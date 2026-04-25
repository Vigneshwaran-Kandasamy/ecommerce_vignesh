package com.vignesh.ecommerce.settings;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AppSettingsRepositoryTest {

    @Autowired AppSettingsRepository repo;

    @Test void roundTripPersistAndLoad() {
        AppSettings s = new AppSettings();
        s.setId(AppSettings.SINGLETON_ID);
        s.setBrandName("Acme");
        s.setBrandLogoUrl("/u/logo.png");
        s.setFaviconUrl("/u/fav.ico");
        repo.saveAndFlush(s);

        AppSettings loaded = repo.findById(AppSettings.SINGLETON_ID).orElseThrow();
        assertThat(loaded.getBrandName()).isEqualTo("Acme");
        assertThat(loaded.getCreatedAt()).isNotNull();
        assertThat(loaded.getUpdatedAt()).isNotNull();
    }
}
