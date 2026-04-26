package com.vignesh.ecommerce.product;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "mrp_cents", nullable = false)
    private long mrpCents;

    @Column(name = "sell_price_cents", nullable = false)
    private long sellPriceCents;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Column(name = "cgst_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal cgstRate = BigDecimal.ZERO;

    @Column(name = "sgst_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal sgstRate = BigDecimal.ZERO;

    @Column(name = "stock_qty", nullable = false)
    private int stockQty;

    @Column(length = 64)
    private String measurement;

    @Column(name = "product_type", length = 120)
    private String productType;

    @Column(name = "product_sub_type", length = 120)
    private String productSubType;

    @Column(name = "image_url", length = 1024)
    private String imageUrl;

    @Column(nullable = false)
    private boolean active = true;

    // --- Sale-mode driven fields (see docs/PRODUCT_SALES_MODES.md). ---
    // saleMode defaults to EACH so existing rows behave unchanged.
    @Enumerated(EnumType.STRING)
    @Column(name = "sale_mode", nullable = false, length = 16)
    private SaleMode saleMode = SaleMode.EACH;

    // LOOSE-only columns. NULL for EACH / VARIANT.
    @Column(name = "base_unit", length = 8)
    private String baseUnit;

    @Column(name = "price_per_base_unit_cents")
    private Long pricePerBaseUnitCents;

    @Column(name = "stock_base_qty")
    private Long stockBaseQty;

    @Column(name = "step_base_qty")
    private Long stepBaseQty;

    @Column(name = "max_step_count")
    private Integer maxStepCount;

    // Reserved for future "purchase pack" helper. Always null in v1.
    @Column(name = "pack_base_qty")
    private Long packBaseQty;

    // VARIANT-only collection. Bidirectional with cascade so we can manage
    // variants through the Product aggregate; orphanRemoval lets the service
    // delete a variant by removing it from this list.
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,
        orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC, id ASC")
    private List<ProductVariant> variants = new ArrayList<>();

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
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getMrpCents() { return mrpCents; }
    public void setMrpCents(long mrpCents) { this.mrpCents = mrpCents; }

    public long getSellPriceCents() { return sellPriceCents; }
    public void setSellPriceCents(long sellPriceCents) { this.sellPriceCents = sellPriceCents; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getCgstRate() { return cgstRate; }
    public void setCgstRate(BigDecimal cgstRate) { this.cgstRate = cgstRate; }

    public BigDecimal getSgstRate() { return sgstRate; }
    public void setSgstRate(BigDecimal sgstRate) { this.sgstRate = sgstRate; }

    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }

    public String getMeasurement() { return measurement; }
    public void setMeasurement(String measurement) { this.measurement = measurement; }

    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }

    public String getProductSubType() { return productSubType; }
    public void setProductSubType(String productSubType) { this.productSubType = productSubType; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public SaleMode getSaleMode() { return saleMode; }
    public void setSaleMode(SaleMode saleMode) { this.saleMode = saleMode; }

    public String getBaseUnit() { return baseUnit; }
    public void setBaseUnit(String baseUnit) { this.baseUnit = baseUnit; }

    public Long getPricePerBaseUnitCents() { return pricePerBaseUnitCents; }
    public void setPricePerBaseUnitCents(Long v) { this.pricePerBaseUnitCents = v; }

    public Long getStockBaseQty() { return stockBaseQty; }
    public void setStockBaseQty(Long v) { this.stockBaseQty = v; }

    public Long getStepBaseQty() { return stepBaseQty; }
    public void setStepBaseQty(Long v) { this.stepBaseQty = v; }

    public Integer getMaxStepCount() { return maxStepCount; }
    public void setMaxStepCount(Integer v) { this.maxStepCount = v; }

    public Long getPackBaseQty() { return packBaseQty; }
    public void setPackBaseQty(Long v) { this.packBaseQty = v; }

    public List<ProductVariant> getVariants() { return variants; }
    public void setVariants(List<ProductVariant> variants) { this.variants = variants; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
