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

import com.health.model.entity.HealthCareAllergy;

@Repository
public interface HealthCareAllergyRepository extends JpaRepository<HealthCareAllergy, String> {
	
	 @Query(value = """
        SELECT 
            HEALTH_CARE_ALLERGY_ID,
            PARTY_ID,
            HEALTH_CARE_VISIT_ID,
            ALLERGY_TYPE,
            ALLERGEN,
            REACTION,
            DESCRIPTION,
            SNOMED_CT,
            RXNORM,
            SHORT_DESCRIPTION,
            STATUS,
            SEVERITY,
            ON_SET
        FROM HEALTH_CARE_ALLERGY 
        WHERE PARTY_ID = :patientPartyId
        ORDER BY HEALTH_CARE_ALLERGY_ID
        """, nativeQuery = true)
    List<Object[]> findAllergiesByPatientPartyId(@Param("patientPartyId") String patientPartyId);
    
	 @Query(value = """
		        SELECT 
		            HEALTH_CARE_ALLERGY_ID,
		            PARTY_ID,
		            HEALTH_CARE_VISIT_ID,
		            ALLERGY_TYPE,
		            ALLERGEN,
		            REACTION,
		            DESCRIPTION,
		            SNOMED_CT,
		            RXNORM,
		            SHORT_DESCRIPTION,
		            STATUS,
		            SEVERITY,
		            ON_SET,
		            DATE_FORMAT(CREATED_STAMP, '%Y-%m-%d %r') AS createdStamp,
					DATE_FORMAT(LAST_UPDATED_STAMP, '%Y-%m-%d %r') AS lastUpdatedStamp,
		            USER_FULLNAME
		        FROM HEALTH_CARE_ALLERGY 
		        WHERE HEALTH_CARE_VISIT_ID = :visitId
		        ORDER BY HEALTH_CARE_ALLERGY_ID
		        """, nativeQuery = true)
		    List<Object[]> findAllergiesByVisitId(@Param("visitId") String visitId);
		    
		    boolean existsByHealthCareVisit_HealthCareVisitId(String visitId);
		    
	        @Transactional
	        @Modifying
	        @Query("DELETE FROM HealthCareAllergy h WHERE h.healthCareVisit.healthCareVisitId = :visitId")
	        void deleteByVisitId(@Param("visitId") String visitId);
	        
	        
	        @Query(value = """
	        	    SELECT 
	        	        HEALTH_CARE_ALLERGY_ID,
	        	        PARTY_ID,
	        	        HEALTH_CARE_VISIT_ID,
	        	        ALLERGY_TYPE,
	        	        ALLERGEN,
	        	        REACTION,
	        	        DESCRIPTION,
	        	        SNOMED_CT,
	        	        RXNORM,
	        	        SHORT_DESCRIPTION,
	        	        STATUS,
	        	        SEVERITY,
	        	        ON_SET
	        	    FROM HEALTH_CARE_ALLERGY 
	        	    WHERE PARTY_ID = :patientPartyId
	        	      AND (
			            :visitId IS NULL OR :visitId = '' OR HEALTH_CARE_VISIT_ID < CAST(:visitId AS UNSIGNED)
			          )
	        	      AND (
	        	        LOWER(ALLERGEN) LIKE LOWER(CONCAT('%', :search, '%')) 
	        	        OR LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR LOWER(REACTION) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR LOWER(RXNORM) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR LOWER(SNOMED_CT) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR REPLACE(LOWER(ALLERGY_TYPE), ' ', '') LIKE CONCAT('%', REPLACE(LOWER(:search), ' ', ''), '%')
	        	      )
	        	    ORDER BY HEALTH_CARE_ALLERGY_ID DESC
	        	    """, 
	        	    countQuery = """
	        	    SELECT COUNT(*) FROM HEALTH_CARE_ALLERGY 
	        	    WHERE PARTY_ID = :patientPartyId
	        	      AND (
			            :visitId IS NULL OR :visitId = '' OR HEALTH_CARE_VISIT_ID < CAST(:visitId AS UNSIGNED)
			          )
	        	      AND (
	        	        LOWER(ALLERGEN) LIKE LOWER(CONCAT('%', :search, '%')) 
	        	        OR LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR LOWER(REACTION) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR LOWER(RXNORM) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR LOWER(SNOMED_CT) LIKE LOWER(CONCAT('%', :search, '%'))
	        	        OR REPLACE(LOWER(ALLERGY_TYPE), ' ', '') LIKE CONCAT('%', REPLACE(LOWER(:search), ' ', ''), '%')
	        	      )
	        	    """,
	        	    nativeQuery = true)
	        	Page<Object[]> searchAllergiesByPatientPartyId(
	        	    @Param("patientPartyId") String patientPartyId,
	        	    @Param("search") String search,
	        	    @Param("visitId") String visitId,
	        	    Pageable pageable);

	List<HealthCareAllergy> findAllByHealthCareVisit_healthCareVisitId(String visitId);

}
