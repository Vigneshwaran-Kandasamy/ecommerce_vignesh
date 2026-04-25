package com.vignesh.ecommerce.product;

import com.vignesh.ecommerce.common.NotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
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
        String sku = (req.sku() == null || req.sku().isBlank()) ? generateSku() : req.sku().trim();
        if (repo.existsBySku(sku)) {
            throw new DataIntegrityViolationException("SKU already exists: " + sku);
        }
        Product p = new Product();
        p.setSku(sku);
        ProductMapper.apply(req, p);
        return ProductMapper.toDto(repo.save(p));
    }

    public ProductDto update(Long id, ProductRequest req) {
        Product p = repo.findById(id)
            .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
        // SKU is read-only after creation; ignore any value the client sent.
        ProductMapper.apply(req, p);
        return ProductMapper.toDto(repo.save(p));
    }

    private String generateSku() {
        for (int i = 0; i < 5; i++) {
            String candidate = "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (!repo.existsBySku(candidate)) return candidate;
        }
        throw new DataIntegrityViolationException("Could not generate a unique SKU");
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
}
