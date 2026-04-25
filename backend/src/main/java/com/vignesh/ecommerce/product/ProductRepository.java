package com.vignesh.ecommerce.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByActiveTrueOrderByIdDesc();

    List<Product> findAllByOrderByIdDesc();

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);
}
