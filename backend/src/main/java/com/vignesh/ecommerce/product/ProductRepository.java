package com.vignesh.ecommerce.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByActiveTrueOrderByIdDesc();

    List<Product> findAllByOrderByIdDesc();

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    @Query("SELECT DISTINCT p.productType FROM Product p "
        + "WHERE p.productType IS NOT NULL AND p.productType <> '' "
        + "ORDER BY p.productType")
    List<String> findDistinctProductTypes();

    @Query("SELECT DISTINCT p.productSubType FROM Product p "
        + "WHERE p.productSubType IS NOT NULL AND p.productSubType <> '' "
        + "ORDER BY p.productSubType")
    List<String> findDistinctProductSubTypes();

    @Query("SELECT DISTINCT p.productSubType FROM Product p "
        + "WHERE p.productSubType IS NOT NULL AND p.productSubType <> '' "
        + "AND p.productType = :type "
        + "ORDER BY p.productSubType")
    List<String> findDistinctProductSubTypesByType(@Param("type") String type);
}
