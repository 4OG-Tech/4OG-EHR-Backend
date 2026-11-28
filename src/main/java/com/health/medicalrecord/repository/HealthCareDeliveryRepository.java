package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareDelivery;

@Repository
public interface HealthCareDeliveryRepository extends JpaRepository<HealthCareDelivery, String> {
	
	@Query("SELECT hcd.healthCareVisitId, hcd.patientId FROM HealthCareDelivery hcd WHERE hcd.id = :healthCareDeliveryId")
	List<Object[]> findVisitAndPatientByDeliveryId(@Param("healthCareDeliveryId") String healthCareDeliveryId);

	@Query(value = """
		    SELECT 
		        HEALTH_CARE_DELIVERY_ID,
		        HEALTH_CARE_VISIT_ID,
		        PARTY_ID,
		        DELIVERY_NOTES,
		        DATE_FORMAT(CREATED_STAMP, '%Y-%m-%d %H:%i:%s') AS CREATED_STAMP,
		        DATE_FORMAT(LAST_UPDATED_STAMP, '%Y-%m-%d %H:%i:%s') AS LAST_UPDATED_STAMP,
		        USER_FULLNAME
		    FROM HEALTH_CARE_DELIVERY
		    WHERE HEALTH_CARE_VISIT_ID = :healthCareVisitId
		    AND DELIVERY_NOTES IS NOT NULL
		    ORDER BY HEALTH_CARE_DELIVERY_ID
		    """, nativeQuery = true)
		List<Object[]> findDeliveryNotesByVisitId(
		    @Param("healthCareVisitId") String healthCareVisitId
		);
		
		@Query(value = """
			    SELECT 
			        HEALTH_CARE_DELIVERY_ID,
			        HEALTH_CARE_VISIT_ID,
			        PARTY_ID,
			        DELIVERY_NOTES
			    FROM HEALTH_CARE_DELIVERY
			    WHERE PARTY_ID = :patientPartyId
			    ORDER BY HEALTH_CARE_DELIVERY_ID
			    """, nativeQuery = true)
			List<Object[]> findDeliveryNotesByPatientPartyId(
			    @Param("patientPartyId") String patientPartyId
			);
			
			
			@Query(value = """
				    SELECT 
				        HEALTH_CARE_DELIVERY_ID,
				        HEALTH_CARE_VISIT_ID,
				        PARTY_ID,
				        DELIVERY_NOTES
				    FROM HEALTH_CARE_DELIVERY
				    WHERE PARTY_ID = :patientPartyId
				      AND (
        	            :visitId IS NULL OR :visitId = '' OR HEALTH_CARE_VISIT_ID < CAST(:visitId AS UNSIGNED)
        	          )
				      AND LOWER(DELIVERY_NOTES) LIKE LOWER(CONCAT('%', :search, '%'))
				    ORDER BY HEALTH_CARE_DELIVERY_ID DESC
				    """,
				    countQuery = """
				    SELECT COUNT(*) 
				    FROM HEALTH_CARE_DELIVERY
				    WHERE PARTY_ID = :patientPartyId
				      AND (
        	            :visitId IS NULL OR :visitId = '' OR HEALTH_CARE_VISIT_ID < CAST(:visitId AS UNSIGNED)
        	          )
				      AND LOWER(DELIVERY_NOTES) LIKE LOWER(CONCAT('%', :search, '%'))
				    """,
				    nativeQuery = true)
				Page<Object[]> searchDeliveryNotesByPatientPartyId(
				    @Param("patientPartyId") String patientPartyId,
				    @Param("visitId") String visitId,
				    @Param("search") String search,
				    Pageable pageable);


				
		
		HealthCareDelivery findTopByHealthCareVisitIdAndStatus(String visitId, String status);
		
		List<HealthCareDelivery> findAllByHealthCareDrugOrder_HealthCareDrugOrderId(String healthCareDrugOrderId);
		
	    boolean existsByHealthCareVisitId(String visitId);

	    List<HealthCareDelivery> findByHealthCareVisitId(String visitId);
	    
        @Transactional
        @Modifying
        @Query("DELETE FROM HealthCareDelivery h WHERE h.healthCareVisitId = :visitId")
        void deleteByVisitId(@Param("visitId") String visitId);

        @Query(value = """
                SELECT HEALTH_CARE_DRUG_ORDER_ID 
                FROM HEALTH_CARE_DELIVERY 
                WHERE HEALTH_CARE_VISIT_ID = :visitId 
                AND STATUS = 'New'
                """, nativeQuery = true)
        List<String> findDrugOrderIdsByVisitId(@Param("visitId")String visitId);

        @Modifying
        @Transactional
        @Query(value = """
            UPDATE HEALTH_CARE_DELIVERY 
            SET STATUS = 'Sent', ASSIGNE_ID = :pharmacyEmail 
            WHERE HEALTH_CARE_VISIT_ID = :visitId 
            AND STATUS = 'New'
            """, nativeQuery = true)
        void updateDeliveryStatusAndAssignee(
        		@Param("visitId")String visitId, 
        		@Param("pharmacyEmail") String pharmacyEmail
        		);
        
        List<HealthCareDelivery> findByHealthCareDrugOrder_HealthCareDrugOrderId(String orderId);

            
        @Query(value = """
                SELECT DISTINCT HCD.ASSIGNE_ID 
                FROM HEALTH_CARE_DELIVERY HCD
                JOIN AUXILIARY_USER_LOGIN AUL ON AUL.USER_LOGIN_ID = HCD.ASSIGNE_ID  
                JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = AUL.PARTY_ID
                WHERE PR.ROLE_TYPE_ID_TO = 'PHARMACY-USER'
                AND PR.PARTY_ID_FROM = :partyIdFrom AND HCD.STATUS = 'Received'
            """, nativeQuery = true)
            List<String> findAssigneeIdsByPharmacyUser(@Param("partyIdFrom") String partyIdFrom);
    
    @Query("SELECT hcd FROM HealthCareDelivery hcd WHERE hcd.healthCareVisitId = :healthCareVisitId AND hcd.deliveryNotes IS NOT NULL")
    List<HealthCareDelivery> findAllByHealthCareVisitId(@Param("healthCareVisitId") String healthCareVisitId);
    
    @Query("SELECT hcd FROM HealthCareDelivery hcd JOIN HealthCareDrug hd ON hcd.id = hd.healthCareDeliveryId WHERE hcd.healthCareVisitId = :healthCareVisitId")
    List<HealthCareDelivery> findAllByVisitId(@Param("healthCareVisitId") String healthCareVisitId);
}