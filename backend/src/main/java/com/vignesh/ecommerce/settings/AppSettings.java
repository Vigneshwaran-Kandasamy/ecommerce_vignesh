package com.vignesh.ecommerce.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "app_settings")
public class AppSettings {

    public static final long SINGLETON_ID = 1L;

    @Id
    private Long id;

    @Column(name = "brand_name", nullable = false, length = 120)
    private String brandName;

    @Column(name = "brand_logo_url", length = 1024)
    private String brandLogoUrl;

    @Column(name = "favicon_url", length = 1024)
    private String faviconUrl;

    @Column(name = "brand_font", length = 120)
    private String brandFont;

    @Column(name = "brand_font_size")
    private Integer brandFontSize;

    @Column(name = "brand_color", length = 9)
    private String brandColor;

    @Column(name = "brand_logo_size")
    private Integer brandLogoSize;

    @Column(name = "brand_logo_shape", length = 20)
    private String brandLogoShape;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }

    public String getBrandLogoUrl() { return brandLogoUrl; }
    public void setBrandLogoUrl(String brandLogoUrl) { this.brandLogoUrl = brandLogoUrl; }

    public String getFaviconUrl() { return faviconUrl; }
    public void setFaviconUrl(String faviconUrl) { this.faviconUrl = faviconUrl; }

    public String getBrandFont() { return brandFont; }
    public void setBrandFont(String brandFont) { this.brandFont = brandFont; }

    public Integer getBrandFontSize() { return brandFontSize; }
    public void setBrandFontSize(Integer brandFontSize) { this.brandFontSize = brandFontSize; }

    public String getBrandColor() { return brandColor; }
    public void setBrandColor(String brandColor) { this.brandColor = brandColor; }

    public Integer getBrandLogoSize() { return brandLogoSize; }
    public void setBrandLogoSize(Integer brandLogoSize) { this.brandLogoSize = brandLogoSize; }

    public String getBrandLogoShape() { return brandLogoShape; }
    public void setBrandLogoShape(String brandLogoShape) { this.brandLogoShape = brandLogoShape; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
