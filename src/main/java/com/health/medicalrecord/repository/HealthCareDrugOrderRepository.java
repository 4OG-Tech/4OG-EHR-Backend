package com.health.medicalrecord.repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.medicalrecord.dto.PharmacyOrderRequestAdminDTO;
import com.health.model.entity.HealthCareDrugOrder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Repository
public interface HealthCareDrugOrderRepository extends JpaRepository<HealthCareDrugOrder, String> {
	
	@Modifying
    @Transactional
    @Query(value = """
        UPDATE HEALTH_CARE_DRUG_ORDER 
        SET STATUS = 'Sent' 
        WHERE HEALTH_CARE_DRUG_ORDER_ID IN (:orderIds)
        """, nativeQuery = true)
    void updateDrugOrderStatusToSent(@Param("orderIds") List<String> orderIds);
	
//	@Query(
//	        value = """
//	        WITH DrugOrderDetails AS (
//	            SELECT 
//	                H.HEALTH_CARE_DRUG_ORDER_ID AS drugOrderId,
//	                H.HEALTH_CARE_VISIT_ID AS visitId,
//	                HD.HEALTH_CARE_DRUG_ID AS drugId,
//	                HDE.HEALTH_CARE_DELIVERY_ID AS deliveryId,
//	                DATE_FORMAT(H.FROM_DATE, '%d-%m-%Y') AS fromDate,
//	                DATE_FORMAT(H.THRU_DATE, '%d-%m-%Y') AS thruDate,
//	                CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS fullName,
//	                HD.USER_FULLNAME AS userFullname,
//	                P2.PERSONAL_TITLE AS title,
//	                HDE.PARTY_ID AS partyId,
//	                H.STATUS AS status,
//	                PG.GROUP_NAME AS groupName,
//	                HDE.ASSIGNE_ID AS assigneId,
//	                ROW_NUMBER() OVER (PARTITION BY H.HEALTH_CARE_DRUG_ORDER_ID ORDER BY H.FROM_DATE DESC) AS rn
//	            FROM HEALTH_CARE_DRUG_ORDER H
//	            LEFT JOIN HEALTH_CARE_DELIVERY HDE ON HDE.HEALTH_CARE_DRUG_ORDER_ID = H.HEALTH_CARE_DRUG_ORDER_ID
//	            LEFT JOIN HEALTH_CARE_DRUG HD ON HD.HEALTH_CARE_DELIVERY_ID = HDE.HEALTH_CARE_DELIVERY_ID
//	            LEFT JOIN PERSON P ON P.PARTY_ID = HDE.PARTY_ID
//	            LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = HDE.PARTY_ID
//	            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = PR.PARTY_ID_FROM
//	            LEFT JOIN PERSON P2 ON P2.PARTY_ID = PR.PARTY_ID_FROM
//	            WHERE
//	                (:role = 'HOSPITAL-OWNER' AND PR.PARTY_ID_FROM = :partyId OR
//	                 :role = 'PHARMACY-USER' AND HDE.ASSIGNE_ID = :userLoginId)
//	                AND (
//	                    (:role = 'PHARMACY-USER' AND H.STATUS NOT IN ('New')) OR
//	                    (:role = 'HOSPITAL-OWNER' AND H.STATUS NOT IN ('New', 'Sent', 'Partially Completed'))
//	                )
//	               AND (
//					    :searchTerm IS NULL OR
//					    P.FIRST_NAME LIKE CONCAT(:searchTerm, '%') OR
//					    P.LAST_NAME LIKE CONCAT(:searchTerm, '%') OR
//					    H.HEALTH_CARE_DRUG_ORDER_ID LIKE CONCAT(:searchTerm, '%') OR
//					    PG.GROUP_NAME LIKE CONCAT('%', :searchTerm, '%') OR
//					    HD.USER_FULLNAME LIKE CONCAT('%', :searchTerm, '%')
//					)
//
//	                AND (
//	                    (:resultFilter IS NULL) OR 
//	                    (:resultFilter = 'new' AND H.STATUS = 'Sent') OR
//	                    (:resultFilter = 'completed' AND H.STATUS = 'Completed') OR
//	                    (:resultFilter = 'partially completed' AND H.STATUS = 'Partially Completed')
//	                )
//	                AND (@dateFilter IS NULL OR (H.FROM_DATE BETWEEN @fromDate AND @toDate))
//	        ),
//	        FilteredOrders AS (
//	            SELECT * FROM DrugOrderDetails WHERE rn = 1
//	        ),
//	        TransactionAmounts AS (
//	            SELECT HEALTH_CARE_DRUG_ORDER_ID, SUM(CAST(AMOUNT AS DECIMAL(10,2))) AS totalTransactionAmount
//	            FROM HEALTH_CARE_DRUG_ORDER_TRANSACTION
//	            GROUP BY HEALTH_CARE_DRUG_ORDER_ID
//	        )
//	        SELECT 
//	            F.drugOrderId, F.visitId, F.drugId, F.partyId, F.deliveryId, 
//	            F.fromDate, F.thruDate, F.fullName, F.userFullname, F.title, 
//	            F.status, F.groupName, F.assigneId, T.totalTransactionAmount
//	        FROM FilteredOrders F
//	        LEFT JOIN TransactionAmounts T ON T.HEALTH_CARE_DRUG_ORDER_ID = F.drugOrderId
//	        ORDER BY F.fromDate DESC
//	        """,
//	        countQuery = "SELECT COUNT(*) FROM HEALTH_CARE_DRUG_ORDER",
//	        nativeQuery = true
//	    )
//	    Page<PharmacyOrderRequestAdminDTO> getDrugOrdersByAdmin(
//	        @Param("role") String role,
//	        @Param("partyId") String partyId,
//	        @Param("userLoginId") String userLoginId,
//	        @Param("searchTerm") String searchTerm,
//	        @Param("resultFilter") String resultFilter,
//	        @Param("dateFilter") String dateFilter,
//	        Pageable pageable
//	    );

	@Query(value = """
	        WITH DrugOrderDetails AS (
				    SELECT 
				        H.HEALTH_CARE_DRUG_ORDER_ID AS drugOrderId,
				        H.HEALTH_CARE_VISIT_ID AS visitId,
				        HD.HEALTH_CARE_DRUG_ID AS drugId,
				        HDE.HEALTH_CARE_DELIVERY_ID AS deliveryId,
				        DATE_FORMAT(H.FROM_DATE, '%Y-%m-%d') AS fromDate,
				        DATE_FORMAT(H.THRU_DATE, '%Y-%m-%d') AS thruDate,
				        CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS fullName,
				        HD.USER_FULLNAME AS userFullName,
				        P2.PERSONAL_TITLE AS title,
				        HDE.PARTY_ID AS partyId,
				        H.STATUS AS status,
				        PG.GROUP_NAME AS groupName,
				        HDE.ASSIGNE_ID AS assigneId,
				        AUL.AUXILIARY_USER_NAME AS pharmacyName,
				        ROW_NUMBER() OVER (PARTITION BY H.HEALTH_CARE_DRUG_ORDER_ID ORDER BY H.FROM_DATE DESC) AS rn
				    FROM HEALTH_CARE_DRUG_ORDER H
				    LEFT JOIN HEALTH_CARE_DELIVERY HDE ON HDE.HEALTH_CARE_DRUG_ORDER_ID = H.HEALTH_CARE_DRUG_ORDER_ID
				    LEFT JOIN HEALTH_CARE_DRUG HD ON HD.HEALTH_CARE_DELIVERY_ID = HDE.HEALTH_CARE_DELIVERY_ID
				    LEFT JOIN PERSON P ON P.PARTY_ID = HDE.PARTY_ID
				    LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = HDE.PARTY_ID
				    LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = PR.PARTY_ID_FROM
				    LEFT JOIN PERSON P2 ON P2.PARTY_ID = PR.PARTY_ID_FROM
				    LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.USER_LOGIN_ID = HDE.ASSIGNE_ID
				    WHERE HDE.ASSIGNE_ID IN (:assigneIds)
				        AND (
					        	:search IS NULL OR 
					            LOWER(H.HEALTH_CARE_DRUG_ORDER_ID) LIKE :search OR 
					            LOWER(CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME)) LIKE :search OR 
					            LOWER(HD.USER_FULLNAME) LIKE :search OR 
					            LOWER(PG.GROUP_NAME) LIKE :search OR
					            LOWER(REPLACE(AUL.AUXILIARY_USER_NAME, ' ', '')) LIKE :search
				            )
				        AND (:statusFilter IS NULL OR  H.STATUS = :statusFilter)
				        AND ( :dateFilter IS NULL
						       OR ((:useThruDate = TRUE AND H.THRU_DATE BETWEEN :fromDate AND :toDate)
						       OR (:useThruDate = FALSE AND H.FROM_DATE BETWEEN :fromDate AND :toDate) )
					        )
				),
				 FilteredOrders AS (
	            SELECT * FROM DrugOrderDetails WHERE rn = 1
	            ),
				TransactionAmounts AS (
				    SELECT HEALTH_CARE_DRUG_ORDER_ID, SUM(CAST(AMOUNT AS DECIMAL(10,2))) AS totalTransactionAmount
				    FROM HEALTH_CARE_DRUG_ORDER_TRANSACTION
				    GROUP BY HEALTH_CARE_DRUG_ORDER_ID
				)
			SELECT 
			    F.drugOrderId, F.visitId, F.drugId, F.deliveryId, F.fromDate, F.thruDate, 
			    F.fullName, F.userFullname, F.title, F.partyId, F.status, F.groupName, F.assigneId, F.pharmacyName,
			    T.totalTransactionAmount 
	        FROM FilteredOrders F
	        LEFT JOIN TransactionAmounts T ON T.HEALTH_CARE_DRUG_ORDER_ID = F.drugOrderId
	        ORDER BY F.drugOrderId DESC

	        """,
	        countQuery = """
	       SELECT COUNT(*)FROM (
			    SELECT 1
			    FROM HEALTH_CARE_DRUG_ORDER H
			    LEFT JOIN HEALTH_CARE_DELIVERY HDE ON HDE.HEALTH_CARE_DRUG_ORDER_ID = H.HEALTH_CARE_DRUG_ORDER_ID
			    LEFT JOIN HEALTH_CARE_DRUG HD ON HD.HEALTH_CARE_DELIVERY_ID = HDE.HEALTH_CARE_DELIVERY_ID
			    LEFT JOIN PERSON P ON P.PARTY_ID = HDE.PARTY_ID
			    LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = HDE.PARTY_ID
			    LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = PR.PARTY_ID_FROM
			    LEFT JOIN PERSON P2 ON P2.PARTY_ID = PR.PARTY_ID_FROM
			    LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.USER_LOGIN_ID = HDE.ASSIGNE_ID
			    WHERE HDE.ASSIGNE_ID IN (:assigneIds)
			      AND (
		        		   :search IS NULL OR 
				           LOWER(H.HEALTH_CARE_DRUG_ORDER_ID) LIKE :search OR 
				           LOWER(CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME)) LIKE :search OR 
				           LOWER(HD.USER_FULLNAME) LIKE :search OR 
				           LOWER(PG.GROUP_NAME) LIKE :search OR
					       LOWER(REPLACE(AUL.AUXILIARY_USER_NAME, ' ', '')) LIKE :search
				       )
			      AND (:statusFilter IS NULL OR H.STATUS = :statusFilter) 
			      AND ( :dateFilter IS NULL
						    OR ((:useThruDate = TRUE AND H.THRU_DATE BETWEEN :fromDate AND :toDate)
						    OR (:useThruDate = FALSE AND H.FROM_DATE BETWEEN :fromDate AND :toDate) )
					  )
			    GROUP BY H.HEALTH_CARE_DRUG_ORDER_ID
			) AS filtered_count
	        """,
	        nativeQuery = true
	)
	Page<PharmacyOrderRequestAdminDTO> getDrugOrdersByPharmacyAdmin(
	        @Param("assigneIds") List<String> assigneIds,
	        @Param("statusFilter") String statusFilter,
	        @Param("search") String search,
	        @Param("dateFilter") String dateFilter,
	        @Param("fromDate") Date fromDate,
	        @Param("toDate") Date toDate,
	        @Param("useThruDate") boolean useThruDate,
	        Pageable pageable
	);

	List<HealthCareDrugOrder> findByHealthCareDrugOrderIdIn(List<String> orderIds);

	List<HealthCareDrugOrder> findByHealthCareVisit_healthCareVisitId(String visitId);
	
	@Query("SELECT h.healthCareDrugOrderId FROM HealthCareDrugOrder h WHERE h.healthCareVisit.healthCareVisitId = :visitId")
	List<String> findAllDrugIdsByhealthCareVisitId(@Param("visitId") String visitId);	
}
