package com.health.billing.repository;

import com.health.model.entity.DiscountTax;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DiscountTaxRepository extends JpaRepository<DiscountTax, String> {
    void deleteByProduct_ProductId(String productId);
    
    @Query("SELECT d FROM DiscountTax d WHERE d.product.productId = :productId")
    Optional<DiscountTax> findByProductId(@Param("productId") String productId);
}