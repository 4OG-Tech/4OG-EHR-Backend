package com.health.medicalrecord.repository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.model.entity.HealthCareDeliveryNoteAssign;


public interface HealthCareDeliveryNoteAssignRepository extends JpaRepository<HealthCareDeliveryNoteAssign, String>{

	@Query(value = """
	        SELECT 
	            HEALTH_CARE_DELIVERY_NOTE_ASSIGN_ID, 
	            DELIVERY_NOTES,
	            DOCTOR_PARTY_ID 
	        FROM HEALTH_CARE_DELIVERY_NOTE_ASSIGN
	        WHERE DOCTOR_PARTY_ID IN (:doctorPartyId)
	          AND (
	            :search IS NULL OR :search = '' OR 
	            LOWER(DELIVERY_NOTES) LIKE LOWER(CONCAT('%', :search, '%'))
	          )
	        ORDER BY HEALTH_CARE_DELIVERY_NOTE_ASSIGN_ID DESC
	        """,
	       nativeQuery = true)
	List<Object[]> findFavoriteDeliveryNotesWithSearch(@Param("doctorPartyId") List<String> doctorPartyId,@Param("search") String search);
	
	@Query(value = """
	        SELECT 
	            HEALTH_CARE_DELIVERY_NOTE_ASSIGN_ID, 
	            DELIVERY_NOTES,
	            DOCTOR_PARTY_ID 
	        FROM HEALTH_CARE_DELIVERY_NOTE_ASSIGN
	        WHERE DOCTOR_PARTY_ID IN (:doctorPartyId)
	          AND (:labels IS NULL OR :labels = '' OR EXISTS (
		            SELECT 1 FROM MODULE_LABEL ml 
		            WHERE ml.MODULE_ASSIGN_ID = HEALTH_CARE_DELIVERY_NOTE_ASSIGN_ID
		            AND ml.MODULE = 'DELIVERY_NOTES' 
		            AND ml.LABEL_ID IN (:labels)
		        ))
	        ORDER BY HEALTH_CARE_DELIVERY_NOTE_ASSIGN_ID DESC
	        """,
	       nativeQuery = true)
	List<Object[]> findFavoriteDeliveryNotesLabelsWithSearch(@Param("doctorPartyId") List<String> doctorPartyId, @Param("labels") String labels);
}
