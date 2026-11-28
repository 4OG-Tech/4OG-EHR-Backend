package com.health.billing.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.PaymentApplication;

@Repository
public interface PaymentApplicationRepository extends JpaRepository<PaymentApplication, String>{
	
	
	 	@Modifying
		@Transactional
		@Query(value = "DELETE FROM PAYMENT_APPLICATION WHERE PAYMENT_ID = :paymentId AND INVOICE_ID = :invoiceId AND PAYMENT_APPLICATION_ID = :paymentApplicationId", nativeQuery = true)
		void deletePayment(@Param("paymentId") String paymentId, @Param("invoiceId") String invoiceId, @Param("paymentApplicationId") String paymentApplicationId);
	 	
	 	@Transactional
	 	@Modifying
	 	@Query("DELETE FROM PaymentApplication pa WHERE pa.invoiceId = :invoiceId")
	 	void deleteByInvoiceId(@Param("invoiceId") String invoiceId);
	 	
	 	@Query(value = """
	 		    SELECT P.PAYMENT_ID AS paymentId 
	 		    FROM PAYMENT_APPLICATION P 
	 		    WHERE INVOICE_ID = :invoiceId
	 		    """, nativeQuery = true)
	 		List<Map<String, Object>> getPaymentAppplicationList(@Param("invoiceId") String invoiceId);
	 	
	 	@Query(
 	        value = "SELECT COUNT(*) FROM PAYMENT_APPLICATION WHERE INVOICE_ID = :invoiceId",
 	        nativeQuery = true
 	    )
 	    int countPaymentsByInvoice(@Param("invoiceId") String invoiceId);

}
