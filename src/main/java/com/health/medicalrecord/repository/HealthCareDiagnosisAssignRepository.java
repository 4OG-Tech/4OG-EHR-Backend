package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareDiagnosisAssign;

@Repository
public interface HealthCareDiagnosisAssignRepository extends JpaRepository<HealthCareDiagnosisAssign, String> {
	
	@Query(value = """
		    SELECT *
		    FROM HEALTH_CARE_DIAGNOSIS_ASSIGN hcd
		    WHERE hcd.DOCTOR_PARTY_ID IN (:doctorPartyIds)
		      AND (
		        COALESCE(:search, '') = '' OR (
		            LOWER(hcd.DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(hcd.ICD10_CM_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(hcd.SNOMED_CT) LIKE LOWER(CONCAT('%', :search, '%')) OR 
		            LOWER(hcd.SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
		            LOWER(hcd.DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) 
		        )
		      )
		    ORDER BY hcd.HEALTH_CARE_DIAGNOSIS_ASSIGN_ID DESC 
		""", nativeQuery = true)
		List<HealthCareDiagnosisAssign> findDiagnosisAssignsBySearchWithoutPagination(@Param("doctorPartyIds") List<String> doctorPartyIds,@Param("search") String search);
	
	
	@Query(value = """
		    SELECT *
		    FROM HEALTH_CARE_DIAGNOSIS_ASSIGN hcd
		    WHERE hcd.DOCTOR_PARTY_ID IN (:doctorPartyIds)
		       AND (:labels IS NULL OR :labels = '' OR EXISTS (
		            SELECT 1 FROM MODULE_LABEL ml 
		            WHERE ml.MODULE_ASSIGN_ID = hcd.HEALTH_CARE_DIAGNOSIS_ASSIGN_ID 
		            AND ml.MODULE = 'DIAGNOSIS' 
		            AND ml.LABEL_ID IN (:labels)
		        ))
		    ORDER BY hcd.HEALTH_CARE_DIAGNOSIS_ASSIGN_ID DESC 
		""", nativeQuery = true)
		List<HealthCareDiagnosisAssign> findDiagnosisAssignsLabelsBySearchWithoutPagination(@Param("doctorPartyIds") List<String> doctorPartyIds , @Param("labels") String labels);
	
	
	@Query("""
		    SELECT CASE WHEN COUNT(h) > 0 THEN TRUE ELSE FALSE END
		    FROM HealthCareDiagnosisAssign h
		    WHERE h.doctor.partyId = :doctorPartyId
		      AND (
		          (:code IS NOT NULL AND (h.icd10CmId = :code OR h.snomedCt = :code OR h.shortDescription = :code))
		          OR (:description IS NOT NULL AND h.shortDescription = :description)
		      )
		""")
		boolean existsByCodeOrDescription(
		    @Param("code") String code,
		    @Param("description") String description,
		    @Param("doctorPartyId") String doctorPartyId
		);

	@Query("""
		    SELECT CASE WHEN COUNT(h) > 0 THEN TRUE ELSE FALSE END
		    FROM HealthCareDiagnosisAssign h
		    WHERE h.doctor.partyId = :doctorPartyId
		      AND h.healthCareDiagnosisAssignId <> :excludeId
		      AND (
		          (:code IS NOT NULL AND (h.icd10CmId = :code OR h.snomedCt = :code OR h.shortDescription = :code))
		          OR (:description IS NOT NULL AND  h.shortDescription = :description)
		      )
		""")
		boolean existsByCodeOrDescriptionAndIdNot(
		    @Param("code") String code,
		    @Param("description") String description,
		    @Param("doctorPartyId") String doctorPartyId,
		    @Param("excludeId") String excludeId
		);


}
