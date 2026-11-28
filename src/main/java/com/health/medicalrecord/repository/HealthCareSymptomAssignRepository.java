package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareSymptomAssign;

@Repository
public interface HealthCareSymptomAssignRepository  extends JpaRepository<HealthCareSymptomAssign, String> {

	@Query(value = """
		    SELECT 
		        hcs.HEALTH_CARE_SYMPTOM_ASSIGN_ID,
		        hcs.ICD10_CM_ID,
		        hcs.SHORT_DESCRIPTION,
		        hcs.DESCRIPTION,
		        hcs.DOCTOR_PARTY_ID
		    FROM HEALTH_CARE_SYMPTOM_ASSIGN hcs
            WHERE hcs.DOCTOR_PARTY_ID IN (:doctorPartyIds)
		      AND (
		          COALESCE(:search, '') = '' OR (
		              LOWER(hcs.DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
		              LOWER(hcs.SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
		              LOWER(hcs.ICD10_CM_ID) LIKE LOWER(CONCAT('%', :search, '%'))
		          )
		      )
		    ORDER BY hcs.HEALTH_CARE_SYMPTOM_ASSIGN_ID DESC
		    """,
		    nativeQuery = true)
		List<Object[]> findSymptomAssignsWithoutPagination(@Param("doctorPartyIds") List<String> doctorPartyIds, 
														   @Param("search") String search);
		
		@Query(value = """
			    SELECT 
			        hcs.HEALTH_CARE_SYMPTOM_ASSIGN_ID,
			        hcs.ICD10_CM_ID,
			        hcs.SHORT_DESCRIPTION,
			        hcs.DESCRIPTION,
			        hcs.DOCTOR_PARTY_ID
			    FROM HEALTH_CARE_SYMPTOM_ASSIGN hcs
	            WHERE hcs.DOCTOR_PARTY_ID IN (:doctorPartyIds)
			      AND (:labels IS NULL OR :labels = '' OR EXISTS (
			            SELECT 1 FROM MODULE_LABEL ml 
			            WHERE ml.MODULE_ASSIGN_ID = hcs.HEALTH_CARE_SYMPTOM_ASSIGN_ID 
			            AND ml.MODULE = 'SYMPTOM' 
			            AND ml.LABEL_ID IN (:labels)
			        ))
			    ORDER BY hcs.HEALTH_CARE_SYMPTOM_ASSIGN_ID DESC
			    """,
			    nativeQuery = true)
			List<Object[]> findSymptomAssignsLabelsWithoutPagination(@Param("doctorPartyIds") List<String> doctorPartyIds, @Param("labels") String labels);
		
		@Query(value = """
			    SELECT COUNT(*) 
			    FROM HEALTH_CARE_SYMPTOM_ASSIGN 
			    WHERE ICD10_CM_ID = :icd10CmId 
			      AND SHORT_DESCRIPTION = :shortDescription 
			      AND DOCTOR_PARTY_ID = :partyId
			    """, nativeQuery = true)
			Long countByFieldsNative(@Param("icd10CmId") String icd10CmId,
			                         @Param("shortDescription") String shortDescription,
			                         @Param("partyId") String partyId);
		
		boolean existsByIcd10CmIdAndShortDescriptionAndDoctorPartyId(String icd10CmId, String shortDescription, String doctorPartyId);

		boolean existsByIcd10CmIdAndShortDescriptionAndDoctorPartyIdAndHealthCareSymptomAssignIdNot(
		    String icd10CmId, String shortDescription, String doctorPartyId, String excludeId);

		


}
