package com.vignesh.ecommerce.product;

import com.vignesh.ecommerce.common.NotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repo;
    private final ProductVariantRepository variantRepo;

    public ProductService(ProductRepository repo, ProductVariantRepository variantRepo) {
        this.repo = repo;
        this.variantRepo = variantRepo;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listActive() {
        return repo.findAllByActiveTrueOrderByIdDesc().stream().map(ProductMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listAll() {
        return repo.findAllByOrderByIdDesc().stream().map(ProductMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ProductDto get(Long id) {
        return repo.findById(id).map(ProductMapper::toDto)
            .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    public ProductDto create(ProductRequest req) {
        validateMode(req);
        String sku = (req.sku() == null || req.sku().isBlank()) ? generateSku() : req.sku().trim();
        if (repo.existsBySku(sku)) {
            throw new DataIntegrityViolationException("SKU already exists: " + sku);
        }
        Product p = new Product();
        p.setSku(sku);
        ProductMapper.apply(req, p);
        syncVariants(p, req);
        return ProductMapper.toDto(repo.save(p));
    }

    public ProductDto update(Long id, ProductRequest req) {
        validateMode(req);
        Product p = repo.findById(id)
            .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
        // SKU is read-only after creation; ignore any value the client sent.
        ProductMapper.apply(req, p);
        syncVariants(p, req);
        return ProductMapper.toDto(repo.save(p));
    }

    private String generateSku() {
        for (int i = 0; i < 5; i++) {
            String candidate = "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (!repo.existsBySku(candidate)) return candidate;
        }
        throw new DataIntegrityViolationException("Could not generate a unique SKU");
    }

    private String generateVariantSku() {
        for (int i = 0; i < 5; i++) {
            String candidate = "VAR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (!variantRepo.existsBySku(candidate) && !repo.existsBySku(candidate)) return candidate;
        }
        throw new DataIntegrityViolationException("Could not generate a unique variant SKU");
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("Product " + id + " not found");
        }
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<String> listProductTypes() {
        return repo.findDistinctProductTypes();
    }

    @Transactional(readOnly = true)
    public List<String> listProductSubTypes(String type) {
        String t = type == null ? null : type.trim();
        if (t == null || t.isEmpty()) return repo.findDistinctProductSubTypes();
        return repo.findDistinctProductSubTypesByType(t);
    }

    /**
     * Cross-field rules that bean validation can't express. Throws
     * {@link IllegalArgumentException} (mapped to 400 by the global handler).
     */
    private void validateMode(ProductRequest req) {
        SaleMode mode = req.saleMode() == null ? SaleMode.EACH : req.saleMode();
        List<ProductVariantRequest> variants = req.variants() == null ? List.of() : req.variants();
        switch (mode) {
            case EACH -> {
                if (!variants.isEmpty()) {
                    throw new IllegalArgumentException("EACH mode cannot have variants");
                }
            }
            case LOOSE -> {
                if (req.baseUnit() == null || req.baseUnit().isBlank()) {
                    throw new IllegalArgumentException("LOOSE mode requires baseUnit");
                }
                if (req.pricePerBaseUnitCents() == null || req.pricePerBaseUnitCents() <= 0) {
                    throw new IllegalArgumentException("LOOSE mode requires pricePerBaseUnitCents > 0");
                }
                if (req.stepBaseQty() == null || req.stepBaseQty() <= 0) {
                    throw new IllegalArgumentException("LOOSE mode requires stepBaseQty > 0");
                }
                if (!variants.isEmpty()) {
                    throw new IllegalArgumentException("LOOSE mode cannot have variants");
                }
            }
            case VARIANT -> {
                if (variants.isEmpty()) {
                    throw new IllegalArgumentException("VARIANT mode requires at least one variant");
                }
            }
        }
    }

    /**
     * Reconciles {@code product.variants} with {@code req.variants()}:
     * matched ids are updated in place, missing rows are removed
     * (orphan-removal deletes them), new entries are appended.
     * For non-VARIANT modes the collection is cleared so a mode change
     * cleans up orphan variants from a previous mode.
     */
    private void syncVariants(Product product, ProductRequest req) {
        if (product.getSaleMode() != SaleMode.VARIANT) {
            product.getVariants().clear();
            return;
        }

        List<ProductVariantRequest> requested = req.variants();
        Map<Long, ProductVariant> existingById = new HashMap<>();
        for (ProductVariant v : product.getVariants()) {
            if (v.getId() != null) existingById.put(v.getId(), v);
        }

        // Track which existing rows are still referenced; the rest are removed below.
        Set<Long> keptIds = new HashSet<>();
        // Track SKUs assigned within this request to catch in-payload duplicates.
        Set<String> seenSkus = new HashSet<>();
        List<ProductVariant> rebuilt = new java.util.ArrayList<>(requested.size());

        for (ProductVariantRequest vr : requested) {
            ProductVariant target;
            if (vr.id() != null) {
                target = existingById.get(vr.id());
                if (target == null) {
                    throw new IllegalArgumentException("Variant " + vr.id() + " not found on product " + product.getId());
                }
                keptIds.add(vr.id());
            } else {
                target = new ProductVariant();
                target.setProduct(product);
            }
            ProductMapper.applyVariant(vr, target);
            // SKU: keep existing if blank-on-update, else validate uniqueness and (re)assign.
            String sku = (vr.sku() == null || vr.sku().isBlank()) ? null : vr.sku().trim();
            if (sku == null) {
                if (target.getSku() == null || target.getSku().isBlank()) {
                    sku = generateVariantSku();
                } else {
                    sku = target.getSku();
                }
            } else if (!sku.equals(target.getSku())) {
                if (variantRepo.existsBySku(sku) || repo.existsBySku(sku)) {
                    throw new DataIntegrityViolationException("SKU already exists: " + sku);
                }
            }
            if (!seenSkus.add(sku)) {
                throw new DataIntegrityViolationException("Duplicate variant SKU in request: " + sku);
            }
            target.setSku(sku);
            rebuilt.add(target);
        }

        // Remove variants that the client dropped (orphan-removal -> DELETE).
        product.getVariants().removeIf(v -> v.getId() != null && !keptIds.contains(v.getId()));
        // Drop any prior unsaved entries (id == null) that aren't in the rebuilt list.
        product.getVariants().removeIf(v -> v.getId() == null && !rebuilt.contains(v));
        // Append newly created variants.
        for (ProductVariant v : rebuilt) {
            if (v.getId() == null && !product.getVariants().contains(v)) {
                product.getVariants().add(v);
            }
        }
    }
}
