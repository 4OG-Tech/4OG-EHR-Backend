package com.health.billing.repository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.Payment;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {

   
    @Query(value = """
        SELECT SUM(P.AMOUNT) AS TOTAL
        FROM PAYMENT_APPLICATION PA
        JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID
        WHERE PA.INVOICE_ID = :invoiceId
        """, nativeQuery = true)
    Map<String, Object> getPaymentTotal(@Param("invoiceId") String invoiceId);

   
    @Query(value = """
        SELECT 
            P.PAYMENT_ID,
            P.ELIGIBILITY,
            P.INSURANCE,
            P.INSURED_AMOUNT,
            P.CLAIM_STATUS,
            P.COMMENTS,
            P.STRIPE_ITEM_SEQ_ID,
            P.AMOUNT,
            P.STRIPE_AMOUNT,
            P.STRIPE_PAYMENT_URL,
            P.PAYMENT_PAID,
            P.CREATED_STAMP,
            P.STRIPE_PLATFORM_FEE,
            P.EFFECTIVE_DATE,
            P.ROLE_TYPE_ID_TO,
            P.PARTY_ID_TO,
            P.PARTY_ID_FROM,
            P.PAYMENT_METHOD_TYPE_ID,
            P.PAYMENT_TYPE_ID,
            PA.PAYMENT_APPLICATION_ID
        FROM PAYMENT_APPLICATION PA
        JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID
        WHERE PA.INVOICE_ID = :invoiceId
        """, nativeQuery = true)
    List<Map<String, Object>> getPaymentDetailsByInvoiceId(@Param("invoiceId") String invoiceId);
    

    @Query(value = """
        SELECT 
            P.PAYMENT_ID AS paymentId,
            P.ELIGIBILITY AS eligibility,
            P.INSURANCE AS insurance,
            P.INSURED_AMOUNT AS insuranceAmount,
            P.CLAIM_STATUS AS claimStatus,
            P.COMMENTS AS comments,           
            P.AMOUNT AS amount,           
            P.PAYMENT_PAID AS paymentPaid,                               
            P.PARTY_ID_TO AS partyIdTo,
            P.PARTY_ID_FROM AS partyIdFrom,
            P.PAYMENT_METHOD_TYPE_ID AS paymentMethodTypeId,
            P.PAYMENT_TYPE_ID AS paymentTypeId           
        FROM PAYMENT_APPLICATION PA
        JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID
        WHERE PA.PAYMENT_ID = :paymentId
        """, nativeQuery = true)
    Map<String, Object> getPaymentDetailsByPaymentId(@Param("paymentId") String paymentId);
    
    
    @Modifying
	@Transactional
	@Query(value = "DELETE FROM PAYMENT WHERE PAYMENT_ID = :paymentId", nativeQuery = true)
	void deletePayment(@Param("paymentId") String paymentId);
    
    @Query(value = """
            SELECT 
                PA.PAYMENT_ID AS paymentId    
            FROM PAYMENT_APPLICATION PA          
            WHERE PA.INVOICE_ID = :invoiceId
            """, nativeQuery = true)
        List<Map<String, Object>> getListPaymentApplication(@Param("invoiceId") String invoiceId);
}
