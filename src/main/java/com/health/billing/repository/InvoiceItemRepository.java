package com.health.billing.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.InvoiceItem;
@Repository
public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, String>{
	
	
	
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM INVOICE_ITEM WHERE INVOICE_ITEM_SEQ_ID = :invoiceSeqItemId AND INVOICE_ID = :invoiceId", nativeQuery = true)
	void deleteInvoiceItem(@Param("invoiceSeqItemId") String invoiceSeqItemId, @Param("invoiceId") String invoiceId);
	
	@Transactional
 	@Modifying
 	@Query("DELETE FROM InvoiceItem pa WHERE pa.invoiceId = :invoiceId")
 	void deleteByInvoiceId(@Param("invoiceId") String invoiceId);
		
	@Query(value = """
		    SELECT 
		        INVOICE_ID AS invoiceId,
		        INVOICE_ITEM_CODE_ID AS invoiceItemCodeId,
		        INVOICE_ITEM_CODE_TYPE AS invoiceItemCodeType,
		        PRODUCT_LIST_ID AS productListId,
		        INVOICE_ITEM_SEQ_ID AS invoiceItemSeqId,
		        QUANTITY AS quantity,
		        AMOUNT AS amount,
		        CATEGORY AS category,
		        DESCRIPTION AS description,
		        REMARKS AS remarks,
		        CREATED_STAMP AS createdStamp
		    FROM INVOICE_ITEM
		    WHERE INVOICE_ID = :invoiceId
		      AND (
		          INVOICE_ITEM_CODE_TYPE IS NULL 
		          OR INVOICE_ITEM_CODE_TYPE NOT IN ('TAX-CODE', 'DISCOUNT-CODE', 'STRIPE-CODE')
		      )
		    """, nativeQuery = true)
	List<Map<String, Object>> getInvoice(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
		    SELECT 
		        INVOICE_ID AS invoiceId,
		        INVOICE_ITEM_CODE_ID AS invoiceItemCodeId,
		        INVOICE_ITEM_CODE_TYPE AS invoiceItemCodeType,
		        PRODUCT_LIST_ID AS productListId,
		        INVOICE_ITEM_SEQ_ID AS invoiceItemSeqId,
		        QUANTITY AS quantity,
		        AMOUNT AS amount,
		        CATEGORY AS category,
		        DESCRIPTION AS description,
		        REMARKS AS remarks,
		        CREATED_STAMP AS createdStamp
		    FROM INVOICE_ITEM
		    WHERE INVOICE_ITEM_SEQ_ID = :invoiceItemSeqId		      
		    """, nativeQuery = true)
	Map<String, Object> getInvoiceItem(@Param("invoiceItemSeqId") String invoiceItemSeqId);
	
	@Query(value = """
		    SELECT 
		        INVOICE_ID AS invoiceId,		       
		        INVOICE_ITEM_SEQ_ID AS invoiceItemSeqId,
		        QUANTITY AS quantity,
		        AMOUNT AS amount,
		        FIXED_AMOUNT AS fixedAmount,
		        DESCRIPTION AS description,		       
		        CREATED_STAMP AS createdStamp
		    FROM INVOICE_ITEM
		    WHERE INVOICE_ID = :invoiceId AND INVOICE_ITEM_CODE_TYPE='TAX-CODE'		     
		    """, nativeQuery = true)
	List<Map<String, Object>> getTax(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
		    SELECT 
		        INVOICE_ID AS invoiceId,		       
		        INVOICE_ITEM_SEQ_ID AS invoiceItemSeqId,
		        QUANTITY AS quantity,
		        AMOUNT AS amount,
		        DISCOUNT AS discount,
		        FIXED_AMOUNT AS fixedAmount,
		        DESCRIPTION AS description,		       
		        CREATED_STAMP AS createdStamp
		    FROM INVOICE_ITEM
		    WHERE INVOICE_ID = :invoiceId AND INVOICE_ITEM_CODE_TYPE='DISCOUNT-CODE'		     
		    """, nativeQuery = true)
	List<Map<String, Object>> getDiscount(@Param("invoiceId") String invoiceId);

	
	@Query(value = """
		    SELECT SUM(IT.AMOUNT * IT.QUANTITY) AS total
		    FROM INVOICE_ITEM IT
		    WHERE IT.INVOICE_ID = :invoiceId
		      AND (IT.INVOICE_ITEM_CODE_TYPE IS NULL 
		           OR (IT.INVOICE_ITEM_CODE_TYPE <> 'TAX-CODE' 
		               AND IT.INVOICE_ITEM_CODE_TYPE <> 'DISCOUNT-CODE' 
		               AND IT.INVOICE_ITEM_CODE_TYPE <> 'STRIPE-CODE'))
		    """, nativeQuery = true)
	Map<String, Object> getInvoiceTotal(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
			SELECT 
				SUM(IT.AMOUNT*IT.QUANTITY) AS total 
			FROM 
				INVOICE_ITEM IT
			WHERE IT.INVOICE_ID = :invoiceId
				AND INVOICE_ITEM_CODE_TYPE = 'TAX-CODE'
			""", nativeQuery = true)
	Map<String, Object> getTaxTotal(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
			SELECT 
				SUM(IT.AMOUNT*IT.QUANTITY) AS total 
			FROM 
				INVOICE_ITEM IT
			WHERE IT.INVOICE_ID = :invoiceId
				AND INVOICE_ITEM_CODE_TYPE = 'DISCOUNT-CODE'
			""", nativeQuery = true)
	Map<String, Object> getDiscountTotal(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
			SELECT 
				SUM(IT.AMOUNT*IT.QUANTITY) AS total 
			FROM 
				INVOICE_ITEM IT
			WHERE IT.INVOICE_ID = :invoiceId
				AND INVOICE_ITEM_CODE_TYPE = 'STRIPE-CODE'
			""", nativeQuery = true)
	Map<String, Object> getStripeFeeTotal(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
		    SELECT 
		        INVOICE_ID AS invoiceId,		       
		        QUANTITY AS quantity,
		        AMOUNT AS amount      
		    FROM INVOICE_ITEM
		    WHERE INVOICE_ID = :invoiceId
		      AND (
		          INVOICE_ITEM_CODE_TYPE IS NULL 
		          OR INVOICE_ITEM_CODE_TYPE NOT IN ('TAX-CODE', 'DISCOUNT-CODE', 'STRIPE-CODE')
		      )
		    """, nativeQuery = true)
	List<Map<String, Object>> getInvoiceAmount(@Param("invoiceId") String invoiceId);
		
	@Query(value = """
			SELECT 
				INVOICE_ITEM_SEQ_ID AS invoiceItemSeqId, FIXED_AMOUNT AS fixedAmount
			FROM
				INVOICE_ITEM
			WHERE INVOICE_ID = :invoiceId AND INVOICE_ITEM_CODE_TYPE='TAX-CODE' AND FIXED_AMOUNT IS NOT NULL
			
			""", nativeQuery = true)
	List<Map<String, Object>> getTaxAmount(@Param("invoiceId") String invoiceId);
	
	@Query(value = """
		    SELECT 
		        INVOICE_ITEM_SEQ_ID AS invoiceItemSeqId, FIXED_AMOUNT AS fixedAmount
		    FROM
		        INVOICE_ITEM
		    WHERE INVOICE_ID = :invoiceId AND DISCOUNT = 'P' AND FIXED_AMOUNT IS NOT NULL
		    """, nativeQuery = true)
		List<Map<String, Object>> getDiscountAmount(@Param("invoiceId") String invoiceId);

	
	
	@Query(value = """
		    SELECT DISTINCT 
		        IF(hp.SNOMED_CT IS NULL, 
		            IF(hp.PROCEDURE_CODE_ID IS NULL, 
		                IF(hp.ICD10_PCS_ID IS NULL, 
		                    IF(hp.CPT_ID IS NULL, 
		                        IF(hp.HCPCS_ID IS NULL, NULL, 'HCPCS'), 
		                    'CPT'), 
		                'ICD10-PCS'), 
		            'SNOMED_CT'), 
		        'PROCEDURE-CODE') AS codeType,
		        
		        hp.PROCEDURE_CODE_ID AS codePointId,

		        IF(hp.PROCEDURE_CODE_ID IS NULL, 
		            IF(hp.ICD10_PCS_ID IS NULL, 
		                IF(hp.SNOMED_CT IS NULL, 
		                    IF(hp.CPT_ID IS NULL, 
		                        IF(hp.HCPCS_ID IS NULL, NULL, hp.HCPCS_ID), 
		                    hp.CPT_ID), 
		                hp.SNOMED_CT), 
		            hp.ICD10_PCS_ID), 
		        IF(hp.PROCEDURE_CODE_ID = hp.PROCEDURE_CODE, NULL, hp.PROCEDURE_CODE)
		        ) AS codeId,

		        IF(hp.PROCEDURE_CODE_ID IS NULL, 
		            IF(hp.ICD10_PCS_ID IS NULL, 
		                IF(hp.SNOMED_CT IS NULL, 
		                    IF(hp.CPT_ID IS NULL, 
		                        IF(hp.HCPCS_ID IS NULL, 
		                            hp.DESCRIPTION, 
		                            (SELECT hcpcs.SHORT_DESCRIPTION FROM HCPCS hcpcs WHERE hcpcs.HCPCS_ID = hp.HCPCS_ID)
		                        ), 
		                        (SELECT cpt.SHORT_DESCRIPTION FROM CPT cpt WHERE cpt.CPT_ID = hp.CPT_ID)
		                    ), 
		                          
		                    (SELECT snomed.TERM FROM DESCRIPTION_S snomed 
							 WHERE snomed.CONCEPTID = hp.SNOMED_CT 
							   AND snomed.TERM LIKE '%(procedure)' 
							   AND snomed.ACTIVE = 1
							 LIMIT 1)
		                ), 
		                (SELECT icd.SHORT_DESCRIPTION FROM ICD10_PCS icd 
		                    WHERE icd.ICD10_PCS_ID = hp.ICD10_PCS_ID)
		            ), 
		            hp.SHORT_DESCRIPTION
		        ) AS description,

		        '1' AS quantity,
		        IFNULL(hp.PRICE, 0.00) AS amount,
		        'Pr' AS caption

		    FROM HEALTH_CARE_DELIVERY hd
		    JOIN HEALTH_CARE_PROCEDURE hp ON hp.HEALTH_CARE_DELIVERY_ID = hd.HEALTH_CARE_DELIVERY_ID
		    WHERE hd.HEALTH_CARE_VISIT_ID = :visitId
		      AND (
		          :search IS NULL OR :search = '' OR
		          hp.PROCEDURE_CODE LIKE CONCAT('%', :search, '%') OR
		          hp.SHORT_DESCRIPTION LIKE CONCAT('%', :search, '%') OR
		          hp.SNOMED_CT LIKE CONCAT('%', :search, '%') OR
		          hp.ICD10_PCS_ID LIKE CONCAT('%', :search, '%') OR
		          hp.CPT_ID LIKE CONCAT('%', :search, '%') OR
		          hp.HCPCS_ID LIKE CONCAT('%', :search, '%')
		      )
		    LIMIT 25  
		    """, 
		    nativeQuery = true)
		List<Map<String, Object>> findProceduresByVisitId(
		    @Param("visitId") String visitId,
		    @Param("search") String search
		);

	 
	 
	@Query(value = """
		    SELECT 
		        IF(hl.TEST_CODE IS NOT NULL, 'TEST-CODE',
		           IF(hl.LOINC_NUM IS NOT NULL, 'LOINC-NUM', NULL)
		        ) AS codeType,

		        IF(hl.TEST_CODE IS NOT NULL, hl.TEST_CODE,
		           IF(hl.LOINC_NUM IS NOT NULL, hl.LOINC_NUM, NULL)
		        ) AS codeId,

		        hl.TEST_CODE_ID AS codePointId,

		        IF(hl.TEST_CODE IS NOT NULL,
		            hl.SHORT_DESCRIPTION,
		            IF(hl.LOINC_NUM IS NOT NULL,
		                (SELECT l.LONG_COMMON_NAME FROM LOINC l WHERE l.LOINC_NUM = hl.LOINC_NUM),
		                hl.SHORT_DESCRIPTION
		            )
		        ) AS description,

		        '1' AS quantity,
		        IFNULL(hl.PRICE, 0.00) AS amount,
		        'La' AS caption

		    FROM HEALTH_CARE_LABORATORY hl
		    WHERE hl.TEST_ORDER IS NULL
		      AND hl.HEALTH_CARE_VISIT_ID = :visitId
		      AND (
		          :search IS NULL OR :search = '' OR
		          hl.SHORT_DESCRIPTION LIKE CONCAT('%', :search, '%') OR
		          hl.TEST_CODE LIKE CONCAT('%', :search, '%') OR
		          hl.LOINC_NUM LIKE CONCAT('%', :search, '%')
		      )
		    LIMIT 25
		    """, nativeQuery = true)
		List<Map<String, Object>> findLabResultsByVisitId(
		    @Param("visitId") String visitId,
		    @Param("search") String search
		);



	  @Query(value = """
			    SELECT DISTINCT
			        IF(dr.RXNORM IS NULL, NULL, 'DRUG-CODE') AS codeType,
			        IF(dr.DRUG_CODE = dr.DRUG_CODE_ID, NULL, dr.DRUG_CODE) AS codeId,
			        dr.RXNORM AS codePointId,
			        dr.SHORT_DESCRIPTION AS description,
			        IF(dr.DISP_QUANTITY IS NULL, 1, dr.DISP_QUANTITY) AS quantity,		            
			        IFNULL(dr.PRICE, 0.00) AS amount,
			        'Rx' AS caption
			    FROM HEALTH_CARE_DELIVERY de
			    JOIN HEALTH_CARE_DRUG dr ON de.HEALTH_CARE_DELIVERY_ID = dr.HEALTH_CARE_DELIVERY_ID
			    WHERE de.HEALTH_CARE_VISIT_ID = :visitId
			      AND dr.PENDING IS NULL
			      AND (
			        :search IS NULL OR :search = '' OR
			        dr.SHORT_DESCRIPTION LIKE CONCAT('%', :search, '%') OR
			        dr.DRUG_CODE LIKE CONCAT('%', :search, '%')
			      )
			   LIMIT 25   
			    """, nativeQuery = true)
			List<Map<String, Object>> findDrugResultsByVisitId(
			    @Param("visitId") String visitId,
			    @Param("search") String search
			);

	  
	  
	  @Query(value = """
		    SELECT IT.DESCRIPTION AS description,
		           IT.AMOUNT AS amount,
		           COUNT(IT.INVOICE_ITEM_SEQ_ID) AS totalCount,
		           IT.QUANTITY AS quantity
		    FROM INVOICE_ITEM IT
		    JOIN INVOICE I ON IT.INVOICE_ID = I.INVOICE_ID
		    WHERE I.PARTY_ID_FROM = :partyId
		      AND LOWER(IT.DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
		      AND IT.DESCRIPTION NOT LIKE 'Room Rent%'
		    GROUP BY IT.DESCRIPTION, IT.AMOUNT, IT.QUANTITY
		    ORDER BY totalCount DESC
		    LIMIT 25
		""", nativeQuery = true)
		List<Map<String, Object>> findSearchInvoiceItem(
		    @Param("partyId") String partyId,
		    @Param("search") String search
		);
	  
	  @Query(
	      value = "SELECT COUNT(*) FROM INVOICE_ITEM WHERE INVOICE_ID = :invoiceId AND CATEGORY = 'Room Rent'",
	      nativeQuery = true
	  )
	  int countRoomRentItems(@Param("invoiceId") String invoiceId);
	

}