package com.health.billing.repository;

import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareVisitBilling;
@Repository
public interface HealthCareVisitBillingRepository extends JpaRepository<HealthCareVisitBilling, String>{
	
	
	@Query(value = """
		    SELECT 
		       INVOICE_ID AS invoiceId, HEALTH_CARE_VISIT_ID AS healthCareVisitId
		    FROM HEALTH_CARE_VISIT_BILLING
		    WHERE INVOICE_ID = :invoiceId	     
		    """, nativeQuery = true)
	Map<String, Object> findByInvoiceId(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
		    SELECT 
		       INVOICE_ID AS invoiceId
		    FROM HEALTH_CARE_VISIT_BILLING
		    WHERE HEALTH_CARE_VISIT_ID = :visitId
		""", nativeQuery = true)
	String findByVisitId(@Param("visitId") String visitId);

	
	
	@Transactional
 	@Modifying
 	@Query("DELETE FROM HealthCareVisitBilling pa WHERE pa.invoiceId = :invoiceId")
 	void deleteByInvoiceId(@Param("invoiceId") String invoiceId);
}
