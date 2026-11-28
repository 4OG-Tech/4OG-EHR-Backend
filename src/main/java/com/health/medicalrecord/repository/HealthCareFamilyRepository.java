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

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.HealthCareFamily;

@Repository
public interface HealthCareFamilyRepository extends JpaRepository<HealthCareFamily, String> {
	
	@Query(value = """
		    SELECT 
		    HEALTH_CARE_VISIT_ID, 
		    HEALTH_CARE_FAMILY_ID, 
		    PARTY_ID, 
		    RELATIONSHIP, 
		    ICD10_CM_ID,
		    SNOMED_CT, 
		    DESCRIPTION, 
		    SHORT_DESCRIPTION
		    FROM HEALTH_CARE_FAMILY 
		    WHERE PARTY_ID = :patientPartyId
		    """, nativeQuery = true)
		List<Object[]> findHealthCareFamilyByPatientPartyId(@Param("patientPartyId") String patientPartyId);
		
		
		@Query(value = """
			    SELECT 
			    HEALTH_CARE_VISIT_ID, 
			    HEALTH_CARE_FAMILY_ID, 
			    PARTY_ID, 
			    RELATIONSHIP, 
			    ICD10_CM_ID,
			    SNOMED_CT, 
			    DESCRIPTION, 
			    SHORT_DESCRIPTION,
			    DATE_FORMAT(CREATED_STAMP, '%Y-%m-%d %H:%i:%s') AS CREATED_STAMP,
			    DATE_FORMAT(LAST_UPDATED_STAMP, '%Y-%m-%d %H:%i:%s') AS LAST_UPDATED_STAMP,
			    USER_FULLNAME
			    FROM HEALTH_CARE_FAMILY 
			    WHERE HEALTH_CARE_VISIT_ID = :visitId
			    """, nativeQuery = true)
			List<Object[]> findHealthCareFamilyByVisitId(@Param("visitId") String visitId);
			
			boolean existsByHealthCareVisitId(String visitId);
		
		@Query(value = """
			    SELECT 
			        '--' AS codeType,
			        '--' AS codeId,
			        SHORT_DESCRIPTION AS description,
			        '0.00' AS price,
			        '--' AS procedureCode,
			        '--' AS units,
			        COUNT(*) AS ctr
			    FROM HEALTH_CARE_FAMILY
			    WHERE HEALTH_CARE_VISIT_ID IN (
			        SELECT HEALTH_CARE_VISIT_ID
			        FROM HEALTH_CARE_VISIT
			        WHERE DOCTOR_PARTY_ID = :doctorPartyId
			    )
			    AND (ICD10_CM_ID = '' OR ICD10_CM_ID IS NULL)
			    AND (SNOMED_CT = '' OR SNOMED_CT IS NULL)
			    AND LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
			    GROUP BY SHORT_DESCRIPTION
			    HAVING COUNT(*) > 0
			    LIMIT 15
			    """, nativeQuery = true)
			List<MedicalCodeDTO> findFreeTextFamilyByDoctorAndSearch(@Param("doctorPartyId") String doctorPartyId,@Param("search") String search);

        @Transactional
        @Modifying
        @Query("DELETE FROM HealthCareFamily h WHERE h.healthCareVisitId = :visitId")
        void deleteByVisitId(@Param("visitId") String visitId);
        
        @Query(
        	    value = """
        	        SELECT 
        	            HEALTH_CARE_VISIT_ID, 
        	            HEALTH_CARE_FAMILY_ID, 
        	            PARTY_ID, 
        	            RELATIONSHIP, 
        	            ICD10_CM_ID,
        	            SNOMED_CT, 
        	            DESCRIPTION, 
        	            SHORT_DESCRIPTION
        	        FROM HEALTH_CARE_FAMILY 
        	        WHERE PARTY_ID = :patientPartyId
        	          AND (
        	            :visitId IS NULL OR :visitId = '' OR HEALTH_CARE_VISIT_ID < CAST(:visitId AS UNSIGNED)
        	          )
        	          AND (
        	            LOWER(RELATIONSHIP) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(ICD10_CM_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(SNOMED_CT) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
        	          )
        	        ORDER BY HEALTH_CARE_FAMILY_ID DESC
        	    """,
        	    countQuery = """
        	        SELECT COUNT(*) 
        	        FROM HEALTH_CARE_FAMILY 
        	        WHERE PARTY_ID = :patientPartyId
        	          AND (
        	            :visitId IS NULL OR :visitId = '' OR HEALTH_CARE_VISIT_ID < CAST(:visitId AS UNSIGNED)
        	          )
        	          AND (
        	            LOWER(RELATIONSHIP) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(ICD10_CM_ID) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(SNOMED_CT) LIKE LOWER(CONCAT('%', :search, '%')) OR
        	            LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
        	          )
        	    """,
        	    nativeQuery = true
        	)
        	Page<Object[]> searchHealthCareFamilyByPatientPartyId(
        	    @Param("patientPartyId") String patientPartyId,
        	    @Param("visitId") String visitId,  // nullable or empty allowed
        	    @Param("search") String search,
        	    Pageable pageable
        	);


    List<HealthCareFamily> findAllByHealthCareVisitId(String visitId);
	
}
