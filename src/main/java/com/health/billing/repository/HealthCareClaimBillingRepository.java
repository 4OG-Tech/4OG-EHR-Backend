package com.health.billing.repository;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareClaimBilling;

@Repository
public interface HealthCareClaimBillingRepository extends JpaRepository<HealthCareClaimBilling, String>{
	@Query(value = """
		    SELECT 
		       INVOICE_ID AS invoiceId, CLAIM_ID AS claimId
		    FROM HEALTH_CARE_CLAIM_BILLING
		    WHERE INVOICE_ID = :invoiceId	     
		    """, nativeQuery = true)
	Map<String, Object> findByInvoiceId(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
		    SELECT 
		       INVOICE_ID AS invoiceId
		    FROM HEALTH_CARE_CLAIM_BILLING
		    WHERE CLAIM_ID = :claimId
		""", nativeQuery = true)

	String findByClaimId(@Param("claimId") String claimId);

	
	
	@Transactional
 	@Modifying
 	@Query("DELETE FROM HealthCareClaimBilling pa WHERE pa.invoiceId = :invoiceId")
 	void deleteByInvoiceId(@Param("invoiceId") String invoiceId);
}
