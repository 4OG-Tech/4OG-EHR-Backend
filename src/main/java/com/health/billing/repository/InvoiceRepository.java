package com.health.billing.repository;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.Invoice;
@Repository
public interface InvoiceRepository  extends JpaRepository<Invoice, String> {
    
    
    @Query(value = """
            SELECT 
                P.PAYMENT_ID AS paymentId,
                P.ELIGIBILITY AS eligibility,
                P.INSURANCE AS insurance,
                P.INSURED_AMOUNT AS insuredAmount,
                P.CLAIM_STATUS AS claimStatus,
                P.COMMENTS AS comments,
                P.STRIPE_ITEM_SEQ_ID AS stripeItemSeqId,
                P.AMOUNT AS amount,
                P.STRIPE_AMOUNT AS stripeAmount,
                P.STRIPE_PAYMENT_URL AS stripePaymentUrl,
                P.PAYMENT_PAID AS paymentPaid,
                P.LAST_UPDATED_STAMP AS lastUpdatedStamp,
                P.STRIPE_PLATFORM_FEE AS stripePlatformFee,
                P.EFFECTIVE_DATE AS effectiveDate,
                P.ROLE_TYPE_ID_TO AS roleTypeIdTo,
                P.PARTY_ID_TO AS partyIdTo,
                P.PARTY_ID_FROM AS partyIdFrom,
                P.PAYMENT_METHOD_TYPE_ID AS paymentMethodTypeId,
                P.PAYMENT_TYPE_ID AS paymentTypeId,
                PA.PAYMENT_APPLICATION_ID AS paymentApplicationId
            FROM PAYMENT_APPLICATION PA
            JOIN PAYMENT P ON PA.PAYMENT_ID = P.PAYMENT_ID
            WHERE PA.INVOICE_ID = :invoiceId
            """, nativeQuery = true)
    List<Map<String, Object>> getPaymentsByInvoiceId(@Param("invoiceId") String invoiceId);
    
    @Query(value = """
            SELECT 
                INVOICE_ID AS invoiceId,
                PARTY_ID AS partyId,
                INVOICE_DATE AS invoiceDate,
                PARTY_ID_FROM AS partyIdFrom,
                INVOICE_MESSAGE AS invoiceMessage
            FROM 
                INVOICE WHERE INVOICE_ID=:invoiceId
            """, nativeQuery = true)
    Map<String, Object> getInvoiceNotes(@Param("invoiceId") String invoiceId);
    
    @Query(value = """
            SELECT 
                I.INVOICE_ID AS invoiceId,
                I.PARTY_ID AS partyId,
                I.INVOICE_DATE AS invoiceDate,
                I.PARTY_ID_FROM AS partyIdFrom,
                I.INVOICE_MESSAGE AS invoiceMessage,
                I.FINALIZE_BILL AS finalizeBill,
                I.ROLE_TYPE_ID AS roleTypeId,
                HCVB.HEALTH_CARE_VISIT_ID AS healthCareVisitId,
                HCCB.CLAIM_ID AS claimId
            FROM 
                INVOICE I
                LEFT JOIN HEALTH_CARE_VISIT_BILLING HCVB ON HCVB.INVOICE_ID = I.INVOICE_ID
                LEFT JOIN HEALTH_CARE_CLAIM_BILLING HCCB ON HCCB.INVOICE_ID = I.INVOICE_ID  
            WHERE I.INVOICE_ID=:invoiceId                               
            """, nativeQuery = true)
    Map<String, Object> getInvoiceData(@Param("invoiceId") String invoiceId);
    
    @Transactional
    @Modifying
    @Query("DELETE FROM Invoice pa WHERE pa.invoiceId = :invoiceId")
    void deleteByInvoiceId(@Param("invoiceId") String invoiceId);

    @Query("SELECT i.finalizeBill FROM Invoice i WHERE i.invoiceId = :invoiceId")
    String findFinalizeBillByInvoiceId(@Param("invoiceId") String invoiceId);

    @Modifying
    @Query("UPDATE Invoice i SET i.finalizeBill = :finalizeBill WHERE i.invoiceId = :invoiceId")
    int updateFinalizeBill(@Param("invoiceId") String invoiceId, @Param("finalizeBill") String finalizeBill);   
    
    

    
    
    @Query(value = """
            SELECT 
                COUNT(*) OVER() AS total_rows,
                I.INVOICE_ID,
                I.INVOICE_DATE,
                I.PARTY_ID,
                I.PARTY_ID_FROM,
                IR.PARTY_ID as parent_id,
                PG.GROUP_NAME,
                UL.USER_LOGIN_ID,
                (
                    SELECT SUM(IT.AMOUNT * IT.QUANTITY) 
                    FROM INVOICE_ITEM IT 
                    WHERE IT.INVOICE_ID = I.INVOICE_ID
                ) AS invoiceAmount,
                (
                    SELECT FINALIZE_BILL 
                    FROM INVOICE IST 
                    WHERE IST.INVOICE_ID = I.INVOICE_ID
                ) AS finalize_bill,
                (
                    SELECT SUM(P.AMOUNT)
                    FROM PAYMENT_APPLICATION PA
                    JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
                    WHERE PA.INVOICE_ID = I.INVOICE_ID
                ) AS paidAmount,
                (
                    SELECT FIRST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
                ) AS p_first_name,
                (
                    SELECT LAST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
                ) AS p_last_name,
                (
                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID
                ) AS p_user_login_id,
                (
                    SELECT FIRST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_first_name,
                (
                    SELECT LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_last_name,
                (
                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_user_login_id,
                (
                    SELECT HCVB.HEALTH_CARE_VISIT_ID 
                    FROM HEALTH_CARE_VISIT_BILLING HCVB 
                    WHERE HCVB.INVOICE_ID = I.INVOICE_ID
                    LIMIT 1
                ) AS health_care_visit_id,
                (
                    SELECT HCCB.CLAIM_ID 
                    FROM HEALTH_CARE_CLAIM_BILLING HCCB 
                    WHERE HCCB.INVOICE_ID = I.INVOICE_ID
                    LIMIT 1
                ) AS claim_id  
            FROM 
                INVOICE I
            JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = IR.PARTY_ID
            LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = IR.PARTY_ID
            WHERE 
                IR.PARTY_ID = :parentPartyId
            ORDER BY 
                I.INVOICE_ID DESC
            """,
            countQuery = "SELECT COUNT(*) FROM INVOICE I JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID WHERE IR.PARTY_ID = :parentPartyId",
            nativeQuery = true)
        Page<Map<String, Object>> getListInvoice(
                @Param("parentPartyId") String parentPartyId,
                Pageable pageable
        );

                
//    @Query(value = """
//            SELECT              
//                I.INVOICE_ID,
//                I.INVOICE_DATE,
//                I.PARTY_ID,
//                I.PARTY_ID_FROM,
//                IR.PARTY_ID AS parent_id,
//                PG.GROUP_NAME,
//                UL.USER_LOGIN_ID,
//                (
//                    SELECT SUM(IT.AMOUNT * IT.QUANTITY) 
//                    FROM INVOICE_ITEM IT 
//                    WHERE IT.INVOICE_ID = I.INVOICE_ID
//                ) AS invoiceAmount,
//                (
//                    SELECT FINALIZE_BILL 
//                    FROM INVOICE IST 
//                    WHERE IST.INVOICE_ID = I.INVOICE_ID
//                ) AS finalize_bill,
//                (
//                    SELECT SUM(P.AMOUNT)
//                    FROM PAYMENT_APPLICATION PA
//                    JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
//                    WHERE PA.INVOICE_ID = I.INVOICE_ID
//                ) AS paidAmount,
//                (
//                    SELECT FIRST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
//                ) AS p_first_name,
//                (
//                    SELECT LAST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
//                ) AS p_last_name,
//                (
//                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID
//                ) AS p_user_login_id,
//                (
//                    SELECT FIRST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
//                ) AS d_first_name,
//                (
//                    SELECT LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
//                ) AS d_last_name,
//                (
//                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID_FROM
//                ) AS d_user_login_id,
//                (
//                    SELECT HCVB.HEALTH_CARE_VISIT_ID 
//                    FROM HEALTH_CARE_VISIT_BILLING HCVB 
//                    WHERE HCVB.INVOICE_ID = I.INVOICE_ID
//                    LIMIT 1
//                ) AS health_care_visit_id,                
//                (
//                    SELECT HCCB.CLAIM_ID 
//                    FROM HEALTH_CARE_CLAIM_BILLING HCCB 
//                    WHERE HCCB.INVOICE_ID = I.INVOICE_ID
//                    LIMIT 1
//                ) AS claim_id                
//            FROM 
//                INVOICE I
//            JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
//            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = IR.PARTY_ID
//            LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = IR.PARTY_ID
//            WHERE 
//                IR.PARTY_ID = :parentPartyId
//                AND (
//                    :doctorPartyId IS NULL 
//                    OR :doctorPartyId = '' 
//                    OR I.PARTY_ID_FROM = :doctorPartyId
//                )
//                AND (
//                    :patientPartyId IS NULL 
//                    OR :patientPartyId = '' 
//                    OR I.PARTY_ID = :patientPartyId
//                )
//                AND (
//                    :dateFilter IS NULL
//                    OR :dateFilter = ''
//                    OR (
//                        :dateFilter = 'CUSTOM'
//                        AND (
//                            (:startDate IS NULL OR I.INVOICE_DATE >= STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'))
//                            AND (:endDate IS NULL OR I.INVOICE_DATE <= STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'))
//                        )
//                    )
//                    OR (
//                        :dateFilter = 'TODAY'
//                        AND DATE(I.INVOICE_DATE) = CURDATE()
//                    )
//                    OR (
//                        :dateFilter = 'YESTERDAY'
//                        AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
//                    )
//                    OR (
//                        :dateFilter = 'THIS_WEEK'
//                        AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1)
//                    )
//                    OR (
//                        :dateFilter = 'PAST_WEEK'
//                        AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1)
//                    )
//                    OR (
//                        :dateFilter = 'THIS_MONTH'
//                        AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE())
//                        AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE())
//                    )
//                    OR (
//                        :dateFilter = 'PAST_MONTH'
//                        AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
//                        AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
//                    )
//                )               
//                AND (
//                    EXISTS (
//                        SELECT 1
//                        FROM INVOICE_ITEM IT
//                        WHERE IT.INVOICE_ID = I.INVOICE_ID
//                    ) OR EXISTS (
//                        SELECT 1
//                        FROM PAYMENT_APPLICATION P
//                        WHERE P.INVOICE_ID = I.INVOICE_ID
//                    )
//                )
//                AND (
//                    :paymentStatus IS NULL
//                    OR :paymentStatus = ''
//                    OR (
//                        :paymentStatus = 'paid'
//                       AND (
//                            (
//                                SELECT SUM(TITW.AMOUNT * TITW.QUANTITY)
//                                FROM INVOICE_ITEM TITW
//                                WHERE TITW.INVOICE_ID = I.INVOICE_ID
//                            ) <= (
//                                SELECT SUM(TTPW.AMOUNT)
//                                FROM PAYMENT_APPLICATION TTPAW
//                                JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
//                                WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
//                            )
//                        )
//                    )
//                    OR (
//                        :paymentStatus = 'unpaid'
//                        AND (
//                            (
//                                EXISTS (
//                                    SELECT 1
//                                    FROM PAYMENT_APPLICATION PWWW
//                                    WHERE PWWW.INVOICE_ID = I.INVOICE_ID
//                                )
//                                AND (
//                                    (
//                                        SELECT COALESCE(SUM(TITW.AMOUNT * TITW.QUANTITY), 0)
//                                        FROM INVOICE_ITEM TITW
//                                        WHERE TITW.INVOICE_ID = I.INVOICE_ID
//                                    ) > (
//                                        SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
//                                        FROM PAYMENT_APPLICATION TTPAW
//                                        JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
//                                        WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
//                                          AND (:paymentTypeSelected IS NULL OR TTPW.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes))
//                                    )
//                                )
//                            )
//                            OR (
//                                NOT EXISTS (
//                                    SELECT 1
//                                    FROM PAYMENT_APPLICATION PWWWW
//                                    WHERE PWWWW.INVOICE_ID = I.INVOICE_ID
//                                )
//                                AND (
//                                    SELECT COALESCE(SUM(TITWWW.AMOUNT * TITWWW.QUANTITY), 0)
//                                    FROM INVOICE_ITEM TITWWW
//                                    WHERE TITWWW.INVOICE_ID = I.INVOICE_ID
//                                ) > 0
//                            )
//                        )
//                    )
//                )
//                AND (
//                    :paymentTypeSelected IS NULL
//                    OR :paymentTypeSelected = ''    
//                    OR EXISTS (
//                        SELECT 1
//                        FROM PAYMENT_APPLICATION PA2
//                        JOIN PAYMENT P2 ON P2.PAYMENT_ID = PA2.PAYMENT_ID
//                        WHERE PA2.INVOICE_ID = I.INVOICE_ID
//                          AND P2.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes)
//                    )
//                )
//            ORDER BY 
//                I.INVOICE_ID DESC
//            """,
//            countQuery = """
//                SELECT COUNT(*)
//                FROM INVOICE I
//                JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
//                WHERE IR.PARTY_ID = :parentPartyId
//                AND (
//                    :doctorPartyId IS NULL 
//                    OR :doctorPartyId = '' 
//                    OR I.PARTY_ID_FROM = :doctorPartyId
//                )
//                AND (
//                    :patientPartyId IS NULL 
//                    OR :patientPartyId = '' 
//                    OR I.PARTY_ID = :patientPartyId
//                )
//                AND (
//                    :dateFilter IS NULL
//                    OR :dateFilter = ''
//                    OR (
//                        :dateFilter = 'CUSTOM'
//                        AND (
//                            (:startDate IS NULL OR I.INVOICE_DATE >= STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'))
//                            AND (:endDate IS NULL OR I.INVOICE_DATE <= STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'))
//                        )
//                    )
//                    OR (
//                        :dateFilter = 'TODAY'
//                        AND DATE(I.INVOICE_DATE) = CURDATE()
//                    )
//                    OR (
//                        :dateFilter = 'YESTERDAY'
//                        AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)
//                    )
//                    OR (
//                        :dateFilter = 'THIS_WEEK'
//                        AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1)
//                    )
//                    OR (
//                        :dateFilter = 'PAST_WEEK'
//                        AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1)
//                    )
//                    OR (
//                        :dateFilter = 'THIS_MONTH'
//                        AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE())
//                        AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE())
//                    )
//                    OR (
//                        :dateFilter = 'PAST_MONTH'
//                        AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
//                        AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
//                    )
//                )
//                AND (
//                    :paymentStatus IS NULL
//                    OR :paymentStatus = ''
//                    OR (
//                        :paymentStatus = 'paid'
//                        AND (
//                            (
//                                SELECT COALESCE(SUM(TITW.AMOUNT * TITW.QUANTITY), 0)
//                                FROM INVOICE_ITEM TITW
//                                WHERE TITW.INVOICE_ID = I.INVOICE_ID
//                            ) <= (
//                                SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
//                                FROM PAYMENT_APPLICATION TTPAW
//                                JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
//                                WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
//                                  AND (:paymentTypeSelected IS NULL OR TTPW.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes))
//                            )
//                        )
//                    )
//                    OR (
//                        :paymentStatus = 'unpaid'
//                        AND (
//                            (
//                                EXISTS (
//                                    SELECT 1
//                                    FROM PAYMENT_APPLICATION PWWW
//                                    WHERE PWWW.INVOICE_ID = I.INVOICE_ID
//                                )
//                                AND (
//                                    (
//                                        SELECT COALESCE(SUM(TITW.AMOUNT * TITW.QUANTITY), 0)
//                                        FROM INVOICE_ITEM TITW
//                                        WHERE TITW.INVOICE_ID = I.INVOICE_ID
//                                    ) > (
//                                        SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
//                                        FROM PAYMENT_APPLICATION TTPAW
//                                        JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
//                                        WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
//                                          AND (:paymentTypeSelected IS NULL OR TTPW.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes))
//                                    )
//                                )
//                            )
//                            OR (
//                                NOT EXISTS (
//                                    SELECT 1
//                                    FROM PAYMENT_APPLICATION PWWWW
//                                    WHERE PWWWW.INVOICE_ID = I.INVOICE_ID
//                                )
//                                AND (
//                                    SELECT COALESCE(SUM(TITWWW.AMOUNT * TITWWW.QUANTITY), 0)
//                                    FROM INVOICE_ITEM TITWWW
//                                    WHERE TITWWW.INVOICE_ID = I.INVOICE_ID
//                                ) > 0
//                            )
//                        )
//                    )
//                )
//               /* AND (
//                    EXISTS (
//                        SELECT 1
//                        FROM INVOICE_ITEM IT
//                        WHERE IT.INVOICE_ID = I.INVOICE_ID
//                    ) OR EXISTS (
//                        SELECT 1
//                        FROM PAYMENT_APPLICATION P
//                        WHERE P.INVOICE_ID = I.INVOICE_ID
//                    )
//                )*/
//                AND (
//                    :paymentTypeSelected IS NULL
//                    OR :paymentTypeSelected = ''
//                    OR EXISTS (
//                        SELECT 1
//                        FROM PAYMENT_APPLICATION PA2
//                        JOIN PAYMENT P2 ON P2.PAYMENT_ID = PA2.PAYMENT_ID
//                        WHERE PA2.INVOICE_ID = I.INVOICE_ID
//                          AND P2.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes)
//                    )
//                )
//            """,
//            nativeQuery = true
//        )
//        Page<Map<String, Object>> getBillList(
//            @Param("parentPartyId") String parentPartyId,
//            @Param("doctorPartyId") String doctorPartyId,
//            @Param("patientPartyId") String patientPartyId,        
//            @Param("paymentStatus") String paymentStatus,
//            @Param("paymentTypes") List<String> paymentTypes,
//            @Param("paymentTypeSelected") String paymentTypeSelected,
//            @Param("dateFilter") String dateFilter,
//            @Param("startDate") String startDate,
//            @Param("endDate") String endDate,
//            @Param("singleTime") String singleTime,
//            @Param("startTime") String startTime,
//			@Param("endTime") String endTime,
//            Pageable pageable
//        );
    
    
    @Query(value = """
            SELECT              
                I.INVOICE_ID,
                I.INVOICE_DATE,
                I.PARTY_ID,
                I.PARTY_ID_FROM,
                IR.PARTY_ID AS parent_id,
                PG.GROUP_NAME,
                UL.USER_LOGIN_ID,
                (
                    SELECT SUM(IT.AMOUNT * IT.QUANTITY) 
                    FROM INVOICE_ITEM IT 
                    WHERE IT.INVOICE_ID = I.INVOICE_ID
                ) AS invoiceAmount,
                (
                    SELECT FINALIZE_BILL 
                    FROM INVOICE IST 
                    WHERE IST.INVOICE_ID = I.INVOICE_ID
                ) AS finalize_bill,
                (
                    SELECT SUM(P.AMOUNT)
                    FROM PAYMENT_APPLICATION PA
                    JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
                    WHERE PA.INVOICE_ID = I.INVOICE_ID
                ) AS paidAmount,
                (
                    SELECT FIRST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
                ) AS p_first_name,
                (
                    SELECT LAST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
                ) AS p_last_name,
                (
                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID
                ) AS p_user_login_id,
                (
                    SELECT FIRST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_first_name,
                (
                    SELECT LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_last_name,
                (
                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_user_login_id,
                (
                    SELECT HCVB.HEALTH_CARE_VISIT_ID 
                    FROM HEALTH_CARE_VISIT_BILLING HCVB 
                    WHERE HCVB.INVOICE_ID = I.INVOICE_ID
                    LIMIT 1
                ) AS health_care_visit_id,                
                (
                    SELECT HCCB.CLAIM_ID 
                    FROM HEALTH_CARE_CLAIM_BILLING HCCB 
                    WHERE HCCB.INVOICE_ID = I.INVOICE_ID
                    LIMIT 1
                ) AS claim_id,
                CASE
	                WHEN ivt.INVOICE_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED' THEN 'PIP'
	                WHEN ivt.INVOICE_ID IS NOT NULL THEN 'IP'
	                ELSE 'OP'
	            END AS patientType,
	            CASE
    		        WHEN ia.INVOICE_ID IS NOT NULL AND ia.INVOICE_ID = I.INVOICE_ID THEN true
    		        ELSE false
    		    END AS isRoomRentAdded
            FROM 
                INVOICE I
            JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = IR.PARTY_ID
            LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = IR.PARTY_ID
	        LEFT JOIN INPATIENT_INVOICE_TRACK ivt ON I.INVOICE_ID = ivt.INVOICE_ID
	        LEFT JOIN INPATIENT_ADMISSION ia ON ivt.ADMISSION_ID = ia.ADMISSION_ID
            WHERE 
                IR.PARTY_ID = :parentPartyId
                AND (
                    :doctorPartyId IS NULL 
                    OR :doctorPartyId = '' 
                    OR I.PARTY_ID_FROM = :doctorPartyId
                )
                AND (
                    :patientPartyId IS NULL 
                    OR :patientPartyId = '' 
                    OR I.PARTY_ID = :patientPartyId
                )
	    		AND (
		           	:patientType IS NULL
		            OR (:patientType = 'PIP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED')
		            OR (:patientType = 'IP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS != 'DISCHARGED')
		            OR (:patientType = 'OP' AND ivt.INVOICE_ID IS NULL)
		        )
	            AND (:admissionId IS NULL OR ivt.ADMISSION_ID = :admissionId)
                /* ✅ DATE FILTER - Simplified */
                AND (
                    :dateFilter IS NULL OR :dateFilter = ''
                    OR (
                        :dateFilter = 'CUSTOM'
                        AND DATE(I.INVOICE_DATE) BETWEEN STR_TO_DATE(:startDate, '%Y-%m-%d') 
                                                     AND STR_TO_DATE(:endDate, '%Y-%m-%d')
                    )
                    OR (:dateFilter = 'TODAY'      AND DATE(I.INVOICE_DATE) = CURDATE())
                    OR (:dateFilter = 'YESTERDAY'  AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                    OR (:dateFilter = 'THIS_WEEK'  AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                    OR (:dateFilter = 'PAST_WEEK'  AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                    OR (:dateFilter = 'THIS_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE()) 
                                                 AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                    OR (:dateFilter = 'PAST_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)) 
                                                 AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
                )

                /* ✅ GLOBAL TIME FILTER → Works when dateFilter not given */
                AND (
                    (:singleTime IS NULL OR :singleTime = '')
                    AND (:startTime IS NULL OR :startTime = '')
                    AND (:endTime IS NULL OR :endTime = '')
                    OR (
                        :singleTime IS NOT NULL AND :singleTime != ''
                        AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') = :singleTime
                    )
                    OR (
                        :startTime IS NOT NULL AND :startTime != ''
                        AND :endTime IS NOT NULL AND :endTime != ''
                        AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') BETWEEN :startTime AND :endTime
                    )
                )

                AND (
                    EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID)
                    OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION P WHERE P.INVOICE_ID = I.INVOICE_ID)
                )

                /* ✅ Payment status & payment type untouched */
                AND (
                    :paymentStatus IS NULL
                    OR :paymentStatus = ''
                    OR (:paymentStatus = 'paid' AND (
                            (
                                SELECT COALESCE(SUM(TITW.AMOUNT * TITW.QUANTITY), 0)
                                FROM INVOICE_ITEM TITW
                                WHERE TITW.INVOICE_ID = I.INVOICE_ID
                            ) <= (
                                SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
                                FROM PAYMENT_APPLICATION TTPAW
                                JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
                                WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
                            )
                        )
                    )
                    OR (:paymentStatus = 'unpaid' AND (
                            (
                                EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PWWW WHERE PWWW.INVOICE_ID = I.INVOICE_ID)
                                AND (
                                    (
                                        SELECT COALESCE(SUM(TITW.AMOUNT * TITW.QUANTITY), 0)
                                        FROM INVOICE_ITEM TITW
                                        WHERE TITW.INVOICE_ID = I.INVOICE_ID
                                    ) > (
                                        SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
                                        FROM PAYMENT_APPLICATION TTPAW
                                        JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
                                        WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
                                          AND (:paymentTypeSelected IS NULL 
                                               OR TTPW.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes))
                                    )
                                )
                            )
                            OR (
                                NOT EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PWWWW WHERE PWWWW.INVOICE_ID = I.INVOICE_ID)
                                AND (
                                    SELECT COALESCE(SUM(TITWWW.AMOUNT * TITWWW.QUANTITY), 0)
                                    FROM INVOICE_ITEM TITWWW
                                    WHERE TITWWW.INVOICE_ID = I.INVOICE_ID
                                ) > 0
                            )
                        )
                    )
                )

                AND (
                    :paymentTypeSelected IS NULL
                    OR :paymentTypeSelected = ''    
                    OR EXISTS (
                        SELECT 1
                        FROM PAYMENT_APPLICATION PA2
                        JOIN PAYMENT P2 ON P2.PAYMENT_ID = PA2.PAYMENT_ID
                        WHERE PA2.INVOICE_ID = I.INVOICE_ID
                          AND P2.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes)
                    )
                )

            ORDER BY I.INVOICE_ID DESC
            """,
            countQuery = """
                SELECT COUNT(*)
                FROM INVOICE I
                JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
		        LEFT JOIN INPATIENT_INVOICE_TRACK ivt ON I.INVOICE_ID = ivt.INVOICE_ID
		        LEFT JOIN INPATIENT_ADMISSION ia ON ivt.ADMISSION_ID = ia.ADMISSION_ID
                WHERE IR.PARTY_ID = :parentPartyId
                AND (
                    :doctorPartyId IS NULL 
                    OR :doctorPartyId = '' 
                    OR I.PARTY_ID_FROM = :doctorPartyId
                )
                AND (
                    :patientPartyId IS NULL 
                    OR :patientPartyId = '' 
                    OR I.PARTY_ID = :patientPartyId
                )
            	AND (
		           	:patientType IS NULL
		            OR (:patientType = 'PIP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED')
		            OR (:patientType = 'IP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS != 'DISCHARGED')
		            OR (:patientType = 'OP' AND ivt.INVOICE_ID IS NULL)
		        )
	            AND (:admissionId IS NULL OR ivt.ADMISSION_ID = :admissionId)
                /* ✅ Same DATE filter logic */
                AND (
                    :dateFilter IS NULL OR :dateFilter = ''
                    OR (:dateFilter = 'CUSTOM'
                        AND DATE(I.INVOICE_DATE) BETWEEN STR_TO_DATE(:startDate, '%Y-%m-%d') 
                                                     AND STR_TO_DATE(:endDate, '%Y-%m-%d'))
                    OR (:dateFilter = 'TODAY'      AND DATE(I.INVOICE_DATE) = CURDATE())
                    OR (:dateFilter = 'YESTERDAY'  AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                    OR (:dateFilter = 'THIS_WEEK'  AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                    OR (:dateFilter = 'PAST_WEEK'  AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                    OR (:dateFilter = 'THIS_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE()) 
                                                 AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                    OR (:dateFilter = 'PAST_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)) 
                                                 AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
                )

                /* ✅ Same GLOBAL TIME filter */
                AND (
                    (:singleTime IS NULL OR :singleTime = '')
                    AND (:startTime IS NULL OR :startTime = '')
                    AND (:endTime IS NULL OR :endTime = '')
                    OR (
                        :singleTime IS NOT NULL AND :singleTime != ''
                        AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') = :singleTime
                    )
                    OR (
                        :startTime IS NOT NULL AND :startTime != ''
                        AND :endTime IS NOT NULL AND :endTime != ''
                        AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') BETWEEN :startTime AND :endTime
                    )
                )

                /* ✅ Payment conditions copied as-is */
                AND (
                    :paymentStatus IS NULL
                    OR :paymentStatus = ''
                    OR (
                        :paymentStatus = 'paid'
                        AND (
                            (
                                SELECT COALESCE(SUM(TITW.AMOUNT * TITW.QUANTITY), 0)
                                FROM INVOICE_ITEM TITW
                                WHERE TITW.INVOICE_ID = I.INVOICE_ID
                            ) <= (
                                SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
                                FROM PAYMENT_APPLICATION TTPAW
                                JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
                                WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
                            )
                        )
                    )
                    OR (
                        :paymentStatus = 'unpaid'
                        AND (
                            EXISTS (
                                SELECT 1
                                FROM PAYMENT_APPLICATION PWWW
                                WHERE PWWW.INVOICE_ID = I.INVOICE_ID
                            )
                            OR (
                                SELECT COALESCE(SUM(TITWWW.AMOUNT * TITWWW.QUANTITY), 0)
                                FROM INVOICE_ITEM TITWWW
                                WHERE TITWWW.INVOICE_ID = I.INVOICE_ID
                            ) > 0
                        )
                    )
                )

                AND (
                    :paymentTypeSelected IS NULL
                    OR :paymentTypeSelected = ''
                    OR EXISTS (
                        SELECT 1
                        FROM PAYMENT_APPLICATION PA2
                        JOIN PAYMENT P2 ON P2.PAYMENT_ID = PA2.PAYMENT_ID
                        WHERE PA2.INVOICE_ID = I.INVOICE_ID
                          AND P2.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes)
                    )
                )
            """,
            nativeQuery = true
    )
    Page<Map<String, Object>> getBillList(
            @Param("parentPartyId") String parentPartyId,
            @Param("doctorPartyId") String doctorPartyId,
            @Param("patientPartyId") String patientPartyId,  
            @Param("patientType") String patientType,  
            @Param("admissionId") String admissionId,  
            @Param("paymentStatus") String paymentStatus,
            @Param("paymentTypes") List<String> paymentTypes,
            @Param("paymentTypeSelected") String paymentTypeSelected,
            @Param("dateFilter") String dateFilter,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("singleTime") String singleTime,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            Pageable pageable
    );

    @Query(value = """
            SELECT                          
                CASE 
                    WHEN :groupStatus = 'date' THEN DATE_FORMAT(group_key, '%Y-%m-%d')
                    WHEN :groupStatus = 'user' THEN (
                        SELECT CONCAT(DP.FIRST_NAME, ' ', DP.LAST_NAME) 
                        FROM PERSON DP 
                        WHERE DP.PARTY_ID = group_key
                        LIMIT 1
                    )
                    ELSE NULL
                END AS group_display_value,          
                SUM(invoice_amount) AS invoiceAmount,
                SUM(paid_amount) AS paidAmount,  
                CASE WHEN :groupStatus = 'user' THEN MAX(party_id_from) ELSE NULL END AS party_id_from,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_first_name) ELSE NULL END AS d_first_name,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_last_name) ELSE NULL END AS d_last_name,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_user_login_id) ELSE NULL END AS d_user_login_id,            
                CASE WHEN :groupStatus = 'date' THEN MAX(invoice_date) ELSE NULL END AS invoice_date

            FROM (
                SELECT 
                    CASE 
                        WHEN :groupStatus = 'date' THEN DATE(I.INVOICE_DATE)
                        WHEN :groupStatus = 'user' THEN I.PARTY_ID_FROM
                        ELSE I.INVOICE_ID
                    END AS group_key,

                    I.INVOICE_ID AS invoice_id,
                    I.INVOICE_DATE AS invoice_date,
                    I.PARTY_ID AS party_id,
                    I.PARTY_ID_FROM AS party_id_from,
                   
                    (SELECT FIRST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_first_name,
                    (SELECT LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_last_name,
                    (SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_user_login_id,
                   
                    COALESCE((SELECT SUM(IT.AMOUNT * IT.QUANTITY) 
                              FROM INVOICE_ITEM IT 
                              WHERE IT.INVOICE_ID = I.INVOICE_ID), 0) AS invoice_amount,

                    COALESCE((SELECT SUM(P.AMOUNT)
                              FROM PAYMENT_APPLICATION PA
                              JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
                              WHERE PA.INVOICE_ID = I.INVOICE_ID), 0) AS paid_amount

                FROM INVOICE I
                JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID

                WHERE IR.PARTY_ID = :parentPartyId
                  AND (:doctorPartyId IS NULL OR :doctorPartyId = '' OR I.PARTY_ID_FROM = :doctorPartyId)
                  AND (:patientPartyId IS NULL OR :patientPartyId = '' OR I.PARTY_ID = :patientPartyId)

                  AND (:dateFilter IS NULL OR :dateFilter = ''
                      OR (:dateFilter = 'CUSTOM'
                          AND ((:startDate IS NULL OR I.INVOICE_DATE >= STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'))
                          AND (:endDate IS NULL OR I.INVOICE_DATE <= STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'))))
                      OR (:dateFilter = 'TODAY' AND DATE(I.INVOICE_DATE) = CURDATE())
                      OR (:dateFilter = 'YESTERDAY' AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                      OR (:dateFilter = 'THIS_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                      OR (:dateFilter = 'PAST_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                      OR (:dateFilter = 'THIS_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE()) AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                      OR (:dateFilter = 'PAST_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
                          AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
                  )

                  AND (
                      EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID) 
                      OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PA WHERE PA.INVOICE_ID = I.INVOICE_ID)
                  )

            ) subquery

            GROUP BY group_key

            ORDER BY 
                CASE 
                    WHEN :groupStatus = 'date' THEN group_key
                    WHEN :groupStatus = 'user' THEN (
                        SELECT DP.LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = group_key LIMIT 1
                    )
                    ELSE group_key
                END DESC
        """,

        countQuery = """
            SELECT COUNT(DISTINCT 
                CASE 
                    WHEN :groupStatus = 'date' THEN DATE(I.INVOICE_DATE)
                    WHEN :groupStatus = 'user' THEN I.PARTY_ID_FROM
                    ELSE I.INVOICE_ID
                END
            )
            FROM INVOICE I
            JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
            WHERE IR.PARTY_ID = :parentPartyId
            AND (:doctorPartyId IS NULL OR :doctorPartyId = '' OR I.PARTY_ID_FROM = :doctorPartyId)
            AND (:patientPartyId IS NULL OR :patientPartyId = '' OR I.PARTY_ID = :patientPartyId)
            AND (:dateFilter IS NULL OR :dateFilter = ''
                OR (:dateFilter = 'CUSTOM'
                    AND ((:startDate IS NULL OR I.INVOICE_DATE >= STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'))
                    AND (:endDate IS NULL OR I.INVOICE_DATE <= STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'))))
                OR (:dateFilter = 'TODAY' AND DATE(I.INVOICE_DATE) = CURDATE())
                OR (:dateFilter = 'YESTERDAY' AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                OR (:dateFilter = 'THIS_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                OR (:dateFilter = 'PAST_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                OR (:dateFilter = 'THIS_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE()) AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                OR (:dateFilter = 'PAST_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
                    AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
            )
            AND (
                EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID) 
                OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PA WHERE PA.INVOICE_ID = I.INVOICE_ID)
            )
        """,
        nativeQuery = true
        )
        Page<Map<String, Object>> getGroupedBillList(
            @Param("parentPartyId") String parentPartyId,
            @Param("doctorPartyId") String doctorPartyId,
            @Param("patientPartyId") String patientPartyId,
            @Param("groupStatus") String groupStatus,
            @Param("dateFilter") String dateFilter,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            Pageable pageable
        );

    
    @Query(value = """
    	    SELECT 
    	        COUNT(*) AS totalRows,
    	        COALESCE(SUM(invoiceAmount), 0) AS invoiceAmount,
    	        COALESCE(SUM(paidAmount), 0) AS paidAmount
    	    FROM (
    	        SELECT 
    	            I.INVOICE_ID,
    	            (
    	                SELECT COALESCE(SUM(IT.AMOUNT * IT.QUANTITY), 0)
    	                FROM INVOICE_ITEM IT 
    	                WHERE IT.INVOICE_ID = I.INVOICE_ID
    	            ) AS invoiceAmount,   
    	            (
    	                SELECT COALESCE(SUM(P.AMOUNT), 0)
    	                FROM PAYMENT_APPLICATION PA
    	                JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
    	                WHERE PA.INVOICE_ID = I.INVOICE_ID
    	            ) AS paidAmount
    	        FROM INVOICE I
    	        JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
    	        LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = IR.PARTY_ID
    	        LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = IR.PARTY_ID
		        LEFT JOIN INPATIENT_INVOICE_TRACK ivt ON I.INVOICE_ID = ivt.INVOICE_ID
		        LEFT JOIN INPATIENT_ADMISSION ia ON ivt.ADMISSION_ID = ia.ADMISSION_ID
    	        WHERE IR.PARTY_ID = :parentPartyId
    	        AND (:doctorPartyId IS NULL OR :doctorPartyId = '' OR I.PARTY_ID_FROM = :doctorPartyId)
    	        AND (:patientPartyId IS NULL OR :patientPartyId = '' OR I.PARTY_ID = :patientPartyId)
    			AND (
		           	:patientType IS NULL
		            OR (:patientType = 'PIP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED')
		            OR (:patientType = 'IP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS != 'DISCHARGED')
		            OR (:patientType = 'OP' AND ivt.INVOICE_ID IS NULL)
		        )
	            AND (:admissionId IS NULL OR ivt.ADMISSION_ID = :admissionId)
    	        /* ✅ DATE FILTER */
    	        AND (
    	            :dateFilter IS NULL OR :dateFilter = ''
    	            OR (
    	                :dateFilter = 'CUSTOM'
    	                AND I.INVOICE_DATE >= STR_TO_DATE(CONCAT(:startDate, ' ', COALESCE(:startTime, '00:00')), '%Y-%m-%d %H:%i')
    	                AND I.INVOICE_DATE <= STR_TO_DATE(CONCAT(:endDate, ' ', COALESCE(:endTime, '23:59')), '%Y-%m-%d %H:%i')
    	            )
    	            OR (:dateFilter = 'TODAY' AND DATE(I.INVOICE_DATE) = CURDATE())
    	            OR (:dateFilter = 'YESTERDAY' AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
    	            OR (:dateFilter = 'THIS_WEEK' 
    	                AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
    	            OR (:dateFilter = 'PAST_WEEK' 
    	                AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
    	            OR (:dateFilter = 'THIS_MONTH'
    	                AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE())
    	                AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
    	            OR (:dateFilter = 'PAST_MONTH'
    	                AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
    	                AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
    	        )

    	        /* ✅ INDEPENDENT TIME FILTER */
    	        AND (
    	            ((:singleTime IS NULL OR :singleTime = '')
    	            AND (:startTime IS NULL OR :startTime = '')
    	            AND (:endTime IS NULL OR :endTime = ''))
    	            
    	            OR (:singleTime IS NOT NULL AND :singleTime != ''
    	                AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') = :singleTime)

    	            OR (:startTime IS NOT NULL AND :startTime != ''
    	                AND :endTime IS NOT NULL AND :endTime != ''
    	                AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') >= :startTime
    	                AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') <= :endTime)
    	        )

    	        /* EXISTING VALID INVOICE CHECK */
    	        AND (
    	            EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID)
    	            OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION P WHERE P.INVOICE_ID = I.INVOICE_ID)
    	        )

    	        /* PAYMENT STATUS */
    	        AND (
    	            :paymentStatus IS NULL OR :paymentStatus = ''
    	            OR (
    	                :paymentStatus = 'paid'
    	                AND (
    	                    (
    	                        SELECT COALESCE(SUM(TITW.AMOUNT * TITW.QUANTITY), 0)
    	                        FROM INVOICE_ITEM TITW
    	                        WHERE TITW.INVOICE_ID = I.INVOICE_ID
    	                    ) <= (
    	                        SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
    	                        FROM PAYMENT_APPLICATION TTPAW
    	                        JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
    	                        WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
    	                        AND (:paymentTypeSelected IS NULL OR TTPW.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes))
    	                    )
    	                )
    	            )
    	            OR (
    	                :paymentStatus = 'unpaid'
    	                AND (
    	                    (
    	                        EXISTS (
    	                            SELECT 1 FROM PAYMENT_APPLICATION PWWW WHERE PWWW.INVOICE_ID = I.INVOICE_ID
    	                        )
    	                        AND (
    	                            (
    	                                SELECT COALESCE(SUM(TITWW.AMOUNT * TITWW.QUANTITY), 0)
    	                                FROM INVOICE_ITEM TITWW
    	                                WHERE TITWW.INVOICE_ID = I.INVOICE_ID
    	                            ) > (
    	                                SELECT COALESCE(SUM(TTPW.AMOUNT), 0)
    	                                FROM PAYMENT_APPLICATION TTPAW
    	                                JOIN PAYMENT TTPW ON TTPAW.PAYMENT_ID = TTPW.PAYMENT_ID
    	                                WHERE TTPAW.INVOICE_ID = I.INVOICE_ID
    	                                AND (:paymentTypeSelected IS NULL OR TTPW.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes))
    	                            )
    	                        )
    	                    )
    	                    OR (
    	                        NOT EXISTS (
    	                            SELECT 1 FROM PAYMENT_APPLICATION PWWWW WHERE PWWWW.INVOICE_ID = I.INVOICE_ID
    	                        )
    	                        AND (
    	                            SELECT COALESCE(SUM(TITWWW.AMOUNT * TITWWW.QUANTITY), 0)
    	                            FROM INVOICE_ITEM TITWWW
    	                            WHERE TITWWW.INVOICE_ID = I.INVOICE_ID
    	                        ) > 0
    	                    )
    	                )
    	            )
    	        )

    	        /* PAYMENT TYPE FILTER */
    	        AND (
    	            :paymentTypeSelected IS NULL OR :paymentTypeSelected = ''
    	            OR EXISTS (
    	                SELECT 1
    	                FROM PAYMENT_APPLICATION PA2
    	                JOIN PAYMENT P2 ON P2.PAYMENT_ID = PA2.PAYMENT_ID
    	                WHERE PA2.INVOICE_ID = I.INVOICE_ID
    	                AND P2.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes)
    	            )
    	        )
    	    ) AS summary
    	""", nativeQuery = true)
    	Map<String, Object> getBillAmount(
    	    @Param("parentPartyId") String parentPartyId,
    	    @Param("doctorPartyId") String doctorPartyId,
    	    @Param("patientPartyId") String patientPartyId, 
            @Param("patientType") String patientType,  
            @Param("admissionId") String admissionId, 
    	    @Param("paymentStatus") String paymentStatus,
    	    @Param("paymentTypes") List<String> paymentTypes,
    	    @Param("paymentTypeSelected") String paymentTypeSelected,
    	    @Param("dateFilter") String dateFilter,
    	    @Param("startDate") String startDate,
    	    @Param("endDate") String endDate,
    	    @Param("singleTime") String singleTime,
    	    @Param("startTime") String startTime,
    	    @Param("endTime") String endTime
    	);

    
    
    @Query(value = """
            SELECT 
                COUNT(*) OVER() AS total_rows,              
                CASE 
                    WHEN :groupStatus = 'date' THEN DATE_FORMAT(group_key, '%Y-%m-%d')
                    WHEN :groupStatus = 'user' THEN (
                        SELECT CONCAT(DP.FIRST_NAME, ' ', DP.LAST_NAME) 
                        FROM PERSON DP 
                        WHERE DP.PARTY_ID = group_key
                        LIMIT 1
                    )
                    ELSE NULL
                END AS group_display_value,          
                SUM(invoice_amount) AS invoiceAmount,
                SUM(paid_amount) AS paidAmount,  
                CASE WHEN :groupStatus = 'user' THEN MAX(party_id_from) ELSE NULL END AS party_id_from,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_first_name) ELSE NULL END AS d_first_name,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_last_name) ELSE NULL END AS d_last_name,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_user_login_id) ELSE NULL END AS d_user_login_id,            
                CASE WHEN :groupStatus = 'date' THEN MAX(invoice_date) ELSE NULL END AS invoice_date

            FROM (
                SELECT 
                    CASE 
                        WHEN :groupStatus = 'date' THEN DATE(I.INVOICE_DATE)
                        WHEN :groupStatus = 'user' THEN I.PARTY_ID_FROM
                        ELSE I.INVOICE_ID
                    END AS group_key,

                    I.INVOICE_ID AS invoice_id,
                    I.INVOICE_DATE AS invoice_date,
                    I.PARTY_ID AS party_id,
                    I.PARTY_ID_FROM AS party_id_from,
                   
                    (SELECT FIRST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_first_name,
                    (SELECT LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_last_name,
                    (SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_user_login_id,
                   
                    COALESCE((SELECT SUM(IT.AMOUNT * IT.QUANTITY) 
                              FROM INVOICE_ITEM IT 
                              WHERE IT.INVOICE_ID = I.INVOICE_ID), 0) AS invoice_amount,

                    COALESCE((SELECT SUM(P.AMOUNT)
                              FROM PAYMENT_APPLICATION PA
                              JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
                              WHERE PA.INVOICE_ID = I.INVOICE_ID), 0) AS paid_amount

                FROM INVOICE I
                JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
		        LEFT JOIN INPATIENT_INVOICE_TRACK ivt ON I.INVOICE_ID = ivt.INVOICE_ID
		        LEFT JOIN INPATIENT_ADMISSION ia ON ivt.ADMISSION_ID = ia.ADMISSION_ID
                WHERE IR.PARTY_ID = :parentPartyId
                  AND (:doctorPartyId IS NULL OR :doctorPartyId = '' OR I.PARTY_ID_FROM = :doctorPartyId)
                  AND (:patientPartyId IS NULL OR :patientPartyId = '' OR I.PARTY_ID = :patientPartyId)
	    		  AND (
			          :patientType IS NULL
			          OR (:patientType = 'PIP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED')
			          OR (:patientType = 'IP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS != 'DISCHARGED')
			          OR (:patientType = 'OP' AND ivt.INVOICE_ID IS NULL)
			      )
		          AND (:admissionId IS NULL OR ivt.ADMISSION_ID = :admissionId)
                  AND (:dateFilter IS NULL OR :dateFilter = ''
                      OR (:dateFilter = 'CUSTOM'
                          AND ((:startDate IS NULL OR I.INVOICE_DATE >= STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'))
                          AND (:endDate IS NULL OR I.INVOICE_DATE <= STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'))))
                      OR (:dateFilter = 'TODAY' AND DATE(I.INVOICE_DATE) = CURDATE())
                      OR (:dateFilter = 'YESTERDAY' AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                      OR (:dateFilter = 'THIS_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                      OR (:dateFilter = 'PAST_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                      OR (:dateFilter = 'THIS_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE()) AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                      OR (:dateFilter = 'PAST_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
                          AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
                  )

                  AND (
                      EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID) 
                      OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PA WHERE PA.INVOICE_ID = I.INVOICE_ID)
                  )

            ) subquery

            GROUP BY group_key

            ORDER BY 
                CASE 
                    WHEN :groupStatus = 'date' THEN group_key
                    WHEN :groupStatus = 'user' THEN (
                        SELECT DP.LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = group_key LIMIT 1
                    )
                    ELSE group_key
                END DESC
        """,

        countQuery = """
            SELECT COUNT(DISTINCT 
                CASE 
                    WHEN :groupStatus = 'date' THEN DATE(I.INVOICE_DATE)
                    WHEN :groupStatus = 'user' THEN I.PARTY_ID_FROM
                    ELSE I.INVOICE_ID
                END
            )
            FROM INVOICE I
            JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
	        LEFT JOIN INPATIENT_INVOICE_TRACK ivt ON I.INVOICE_ID = ivt.INVOICE_ID
	        LEFT JOIN INPATIENT_ADMISSION ia ON ivt.ADMISSION_ID = ia.ADMISSION_ID
            WHERE IR.PARTY_ID = :parentPartyId
            AND (:doctorPartyId IS NULL OR :doctorPartyId = '' OR I.PARTY_ID_FROM = :doctorPartyId)
            AND (:patientPartyId IS NULL OR :patientPartyId = '' OR I.PARTY_ID = :patientPartyId)
            AND (
	           	:patientType IS NULL
	            OR (:patientType = 'PIP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED')
	            OR (:patientType = 'IP' AND ivt.INVOICE_ID IS NOT NULL AND ia.STATUS != 'DISCHARGED')
	            OR (:patientType = 'OP' AND ivt.INVOICE_ID IS NULL)
	        )
            AND (:admissionId IS NULL OR ivt.ADMISSION_ID = :admissionId)
            AND (:dateFilter IS NULL OR :dateFilter = ''
                OR (:dateFilter = 'CUSTOM'
                    AND ((:startDate IS NULL OR I.INVOICE_DATE >= STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'))
                    AND (:endDate IS NULL OR I.INVOICE_DATE <= STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'))))
                OR (:dateFilter = 'TODAY' AND DATE(I.INVOICE_DATE) = CURDATE())
                OR (:dateFilter = 'YESTERDAY' AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                OR (:dateFilter = 'THIS_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                OR (:dateFilter = 'PAST_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                OR (:dateFilter = 'THIS_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE()) AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                OR (:dateFilter = 'PAST_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
                    AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
            )
            AND (
                EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID) 
                OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PA WHERE PA.INVOICE_ID = I.INVOICE_ID)
            )
        """,
        nativeQuery = true
        )
       List<Map<String, Object>> getGroupedBillAmount(
            @Param("parentPartyId") String parentPartyId,
            @Param("doctorPartyId") String doctorPartyId,
            @Param("patientPartyId") String patientPartyId,
            @Param("patientType") String patientType,  
            @Param("admissionId") String admissionId, 
            @Param("groupStatus") String groupStatus,
            @Param("dateFilter") String dateFilter,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
        );
    
    @Query("SELECT i.invoiceId " +
            "FROM Invoice i " +
            "WHERE i.partyId = :partyId " +
            "ORDER BY i.invoiceId DESC")
     List<String> findInvoiceIdsByPartyIdAndDateRange(
             @Param("partyId") String partyId,
             @Param("startDate") LocalDate startDate,
             @Param("endDate") LocalDate endDate);

    
    
 // Add these methods to your InvoiceRepository

    @Query(value = """
            SELECT                          
                CASE 
                    WHEN :groupStatus = 'date' THEN DATE_FORMAT(group_key, '%Y-%m-%d')
                    WHEN :groupStatus = 'user' THEN (
                        SELECT CONCAT(DP.FIRST_NAME, ' ', DP.LAST_NAME) 
                        FROM PERSON DP 
                        WHERE DP.PARTY_ID = group_key
                        LIMIT 1
                    )
                    ELSE NULL
                END AS group_display_value,          
                SUM(invoice_amount) AS invoiceAmount,
                SUM(paid_amount) AS paidAmount,  
                CASE WHEN :groupStatus = 'user' THEN MAX(party_id_from) ELSE NULL END AS party_id_from,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_first_name) ELSE NULL END AS d_first_name,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_last_name) ELSE NULL END AS d_last_name,
                CASE WHEN :groupStatus = 'user' THEN MAX(d_user_login_id) ELSE NULL END AS d_user_login_id,            
                CASE WHEN :groupStatus = 'date' THEN MAX(invoice_date) ELSE NULL END AS invoice_date

            FROM (
                SELECT 
                    CASE 
                        WHEN :groupStatus = 'date' THEN DATE(I.INVOICE_DATE)
                        WHEN :groupStatus = 'user' THEN I.PARTY_ID_FROM
                        ELSE I.INVOICE_ID
                    END AS group_key,

                    I.INVOICE_ID AS invoice_id,
                    I.INVOICE_DATE AS invoice_date,
                    I.PARTY_ID AS party_id,
                    I.PARTY_ID_FROM AS party_id_from,
                   
                    (SELECT FIRST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_first_name,
                    (SELECT LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_last_name,
                    (SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID_FROM LIMIT 1) AS d_user_login_id,
                   
                    COALESCE((SELECT SUM(IT.AMOUNT * IT.QUANTITY) 
                              FROM INVOICE_ITEM IT 
                              WHERE IT.INVOICE_ID = I.INVOICE_ID), 0) AS invoice_amount,

                    COALESCE((SELECT SUM(P.AMOUNT)
                              FROM PAYMENT_APPLICATION PA
                              JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
                              WHERE PA.INVOICE_ID = I.INVOICE_ID), 0) AS paid_amount

                FROM INVOICE I
                JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID

                WHERE IR.PARTY_ID = :parentPartyId
                  AND (:doctorPartyId IS NULL OR :doctorPartyId = '' OR I.PARTY_ID_FROM = :doctorPartyId)
                  AND (:patientPartyId IS NULL OR :patientPartyId = '' OR I.PARTY_ID = :patientPartyId)

                  AND (:dateFilter IS NULL OR :dateFilter = ''
                      OR (:dateFilter = 'CUSTOM'
                          AND ((:startDate IS NULL OR I.INVOICE_DATE >= STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'))
                          AND (:endDate IS NULL OR I.INVOICE_DATE <= STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'))))
                      OR (:dateFilter = 'TODAY' AND DATE(I.INVOICE_DATE) = CURDATE())
                      OR (:dateFilter = 'YESTERDAY' AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                      OR (:dateFilter = 'THIS_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                      OR (:dateFilter = 'PAST_WEEK' AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                      OR (:dateFilter = 'THIS_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE()) AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                      OR (:dateFilter = 'PAST_MONTH' AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
                          AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
                  )

                  AND (
                      EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID) 
                      OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PA WHERE PA.INVOICE_ID = I.INVOICE_ID)
                  )

            ) subquery

            GROUP BY group_key

            ORDER BY 
                CASE 
                    WHEN :groupStatus = 'date' THEN group_key
                    WHEN :groupStatus = 'user' THEN (
                        SELECT DP.LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = group_key LIMIT 1
                    )
                    ELSE group_key
                END DESC
        """,
        nativeQuery = true
    )
    List<Map<String, Object>> getGroupedBillListWithoutPagination(
        @Param("parentPartyId") String parentPartyId,
        @Param("doctorPartyId") String doctorPartyId,
        @Param("patientPartyId") String patientPartyId,
        @Param("groupStatus") String groupStatus,
        @Param("dateFilter") String dateFilter,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate
    );

    @Query(value = """
            SELECT              
                I.INVOICE_ID,
                I.INVOICE_DATE,
                I.PARTY_ID,
                I.PARTY_ID_FROM,
                IR.PARTY_ID AS parent_id,
                PG.GROUP_NAME,
                UL.USER_LOGIN_ID,
                (
                    SELECT SUM(IT.AMOUNT * IT.QUANTITY) 
                    FROM INVOICE_ITEM IT 
                    WHERE IT.INVOICE_ID = I.INVOICE_ID
                ) AS invoiceAmount,
                (
                    SELECT FINALIZE_BILL 
                    FROM INVOICE IST 
                    WHERE IST.INVOICE_ID = I.INVOICE_ID
                ) AS finalize_bill,
                (
                    SELECT SUM(P.AMOUNT)
                    FROM PAYMENT_APPLICATION PA
                    JOIN PAYMENT P ON P.PAYMENT_ID = PA.PAYMENT_ID
                    WHERE PA.INVOICE_ID = I.INVOICE_ID
                ) AS paidAmount,
                (
                    SELECT FIRST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
                ) AS p_first_name,
                (
                    SELECT LAST_NAME FROM PERSON PP WHERE PP.PARTY_ID = I.PARTY_ID
                ) AS p_last_name,
                (
                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID
                ) AS p_user_login_id,
                (
                    SELECT FIRST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_first_name,
                (
                    SELECT LAST_NAME FROM PERSON DP WHERE DP.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_last_name,
                (
                    SELECT UL.USER_LOGIN_ID FROM USER_LOGIN UL WHERE UL.PARTY_ID = I.PARTY_ID_FROM
                ) AS d_user_login_id,
                (
                    SELECT HCVB.HEALTH_CARE_VISIT_ID 
                    FROM HEALTH_CARE_VISIT_BILLING HCVB 
                    WHERE HCVB.INVOICE_ID = I.INVOICE_ID LIMIT 1
                ) AS health_care_visit_id,
                (
                    SELECT HCCB.CLAIM_ID 
                    FROM HEALTH_CARE_CLAIM_BILLING HCCB 
                    WHERE HCCB.INVOICE_ID = I.INVOICE_ID LIMIT 1
                ) AS claim_id                
            FROM 
                INVOICE I
            JOIN INVOICE_ROLE IR ON I.INVOICE_ID = IR.INVOICE_ID
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = IR.PARTY_ID
            LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = IR.PARTY_ID
            WHERE 
                IR.PARTY_ID = :parentPartyId
                AND (:doctorPartyId IS NULL OR :doctorPartyId = '' OR I.PARTY_ID_FROM = :doctorPartyId)
                AND (:patientPartyId IS NULL OR :patientPartyId = '' OR I.PARTY_ID = :patientPartyId)
                
                /* ✅ Final Single Unified Date+Time Filter */
                AND (
                    :dateFilter IS NULL OR :dateFilter = '' OR (
                        
                        /* Custom Date Range */
                        (:dateFilter = 'CUSTOM'
                        AND I.INVOICE_DATE >= COALESCE(STR_TO_DATE(:startDate, '%Y-%m-%d %H:%i:%s'), I.INVOICE_DATE)
                        AND I.INVOICE_DATE <= COALESCE(STR_TO_DATE(:endDate, '%Y-%m-%d %H:%i:%s'), I.INVOICE_DATE))
                        
                        /* Standard Predefined Filters */
                        OR (:dateFilter = 'TODAY'
                            AND DATE(I.INVOICE_DATE) = CURDATE())
                            
                        OR (:dateFilter = 'YESTERDAY'
                            AND DATE(I.INVOICE_DATE) = DATE_SUB(CURDATE(), INTERVAL 1 DAY))
                            
                        OR (:dateFilter = 'THIS_WEEK'
                            AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(CURDATE(), 1))
                            
                        OR (:dateFilter = 'PAST_WEEK'
                            AND YEARWEEK(I.INVOICE_DATE, 1) = YEARWEEK(DATE_SUB(CURDATE(), INTERVAL 1 WEEK), 1))
                            
                        OR (:dateFilter = 'THIS_MONTH'
                            AND YEAR(I.INVOICE_DATE) = YEAR(CURDATE())
                            AND MONTH(I.INVOICE_DATE) = MONTH(CURDATE()))
                            
                        OR (:dateFilter = 'PAST_MONTH'
                            AND YEAR(I.INVOICE_DATE) = YEAR(DATE_SUB(CURDATE(), INTERVAL 1 MONTH))
                            AND MONTH(I.INVOICE_DATE) = MONTH(DATE_SUB(CURDATE(), INTERVAL 1 MONTH)))
                    )
                )
                
                /* ✅ Time Filter (applied to ALL date filters) */
                AND (
                    (:singleTime IS NOT NULL AND :singleTime != '' 
                        AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') = :singleTime)
                    OR (:startTime IS NOT NULL AND :startTime != ''
                        AND :endTime IS NOT NULL AND :endTime != '' 
                        AND DATE_FORMAT(I.INVOICE_DATE, '%H:%i') BETWEEN :startTime AND :endTime)
                    OR ((:singleTime IS NULL OR :singleTime = '') 
                        AND (:startTime IS NULL OR :startTime = '') 
                        AND (:endTime IS NULL OR :endTime = ''))
                )

                /* Invoice must have at least bill or payment */
                AND (
                    EXISTS (SELECT 1 FROM INVOICE_ITEM IT WHERE IT.INVOICE_ID = I.INVOICE_ID)
                    OR EXISTS (SELECT 1 FROM PAYMENT_APPLICATION PA WHERE PA.INVOICE_ID = I.INVOICE_ID)
                )

                /* Payment status filter */
                AND (
                    :paymentStatus IS NULL OR :paymentStatus = '' OR (
                        :paymentStatus = 'paid'
                        AND (
                            COALESCE((SELECT SUM(TIT.AMOUNT * TIT.QUANTITY) FROM INVOICE_ITEM TIT WHERE TIT.INVOICE_ID = I.INVOICE_ID),0)
                            <= COALESCE((SELECT SUM(PA2.AMOUNT) 
                                FROM PAYMENT_APPLICATION PA1 
                                JOIN PAYMENT PA2 ON PA1.PAYMENT_ID = PA2.PAYMENT_ID 
                                WHERE PA1.INVOICE_ID = I.INVOICE_ID),0)
                        )
                    ) OR (
                        :paymentStatus = 'unpaid'
                        AND EXISTS (SELECT 1 FROM INVOICE_ITEM X WHERE X.INVOICE_ID = I.INVOICE_ID)
                        AND COALESCE((SELECT SUM(TI.AMOUNT * TI.QUANTITY) FROM INVOICE_ITEM TI WHERE TI.INVOICE_ID = I.INVOICE_ID),0)
                            >
                            COALESCE((SELECT SUM(P2.AMOUNT)
                                FROM PAYMENT_APPLICATION PA3 
                                JOIN PAYMENT P2 ON PA3.PAYMENT_ID = P2.PAYMENT_ID
                                WHERE PA3.INVOICE_ID = I.INVOICE_ID
                                AND (:paymentTypeSelected IS NULL 
                                    OR P2.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes))),0)
                    )
                )

                /* Payment Type filter (UPI, Cash, Card etc... ) */
                AND (
                    :paymentTypeSelected IS NULL
                    OR :paymentTypeSelected = ''
                    OR EXISTS (
                        SELECT 1 FROM PAYMENT_APPLICATION PAx
                        JOIN PAYMENT Px ON Px.PAYMENT_ID = PAx.PAYMENT_ID
                        WHERE PAx.INVOICE_ID = I.INVOICE_ID
                        AND Px.PAYMENT_METHOD_TYPE_ID IN (:paymentTypes)
                    )
                )
                
            ORDER BY I.INVOICE_ID DESC
            """,
            nativeQuery = true)
    List<Map<String, Object>> getBillListWithoutPagination(
            @Param("parentPartyId") String parentPartyId,
            @Param("doctorPartyId") String doctorPartyId,
            @Param("patientPartyId") String patientPartyId,
            @Param("paymentStatus") String paymentStatus,
            @Param("paymentTypes") List<String> paymentTypes,
            @Param("paymentTypeSelected") String paymentTypeSelected,
            @Param("dateFilter") String dateFilter,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("singleTime") String singleTime,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime
    );

}