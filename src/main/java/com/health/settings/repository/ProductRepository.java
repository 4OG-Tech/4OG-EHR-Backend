package com.health.settings.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.billing.dto.ProductDiscountRequestDTO;
import com.health.model.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {

	void deleteByProductIdIn(List<String> existingProductIds);
	
	@Query(value = """
	        SELECT 
	            p.PRODUCT_ID as productId,
	            p.DESCRIPTION as description,
	            p.FIXED_AMOUNT as fixedAmount,
	            d.DISCOUNT as discount
	        FROM 
	            PRODUCT p
	        JOIN 
	            DISCOUNT_TAX d ON p.PRODUCT_ID = d.PRODUCT_ID
	        WHERE 
	            d.HOSPITAL_PARTY_ID = :hospitalPartyId
			AND (:description IS NULL OR p.DESCRIPTION LIKE CONCAT('%', :description, '%'))
	        """,
	        countQuery = """
	        SELECT COUNT(*)
	        FROM PRODUCT p
	        JOIN DISCOUNT_TAX d ON p.PRODUCT_ID = d.PRODUCT_ID
	        WHERE d.HOSPITAL_PARTY_ID = :hospitalPartyId
	            AND (:description IS NULL OR p.DESCRIPTION LIKE %:description%)
	        """,
	        nativeQuery = true)
			List<ProductDiscountRequestDTO> findProductAndDiscounts(
	        @Param("hospitalPartyId") String hospitalPartyId,
	        @Param("description") String description);
	
}