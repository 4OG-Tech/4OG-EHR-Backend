package com.health.medicalrecord.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HealthCareDrugAssign;
import com.health.model.entity.HealthCareVisitReasonAssign;

@Repository
public interface HealthCareDrugAssignRepository extends JpaRepository<HealthCareDrugAssign, String> {
	

	@Query("""
		    SELECT h FROM HealthCareDrugAssign h
		    WHERE (:searchString = '' OR LOWER(h.shortDescription) LIKE LOWER(CONCAT('%', :searchString, '%')) 
		           OR LOWER(h.rxNorm) LIKE LOWER(CONCAT('%', :searchString, '%')))
		    AND h.doctorPartyId IN (:doctorPartyIds)
		    ORDER BY h.healthCareDrugAssignId DESC
		""")
	List<HealthCareDrugAssign> findFavouriteMedications(
	    @Param("doctorPartyIds") List<String> doctorPartyIds,
	    @Param("searchString") String searchString);
	
	
	@Query(value = """
    	    SELECT * 
    	    FROM HEALTH_CARE_DRUG_ASSIGN h
    	    WHERE h.DOCTOR_PARTY_ID IN (:doctorPartyIds)
    	      AND (
    	            :labels IS NULL
    	            OR :labels = ''
    	            OR EXISTS (
    	                SELECT 1 
    	                FROM MODULE_LABEL ml
    	                WHERE ml.MODULE_ASSIGN_ID = h.HEALTH_CARE_DRUG_ASSIGN_ID
    	                  AND ml.MODULE = 'DRUG'
    	                  AND ml.LABEL_ID = :labels
    	            )
    	          )
    	    ORDER BY h.HEALTH_CARE_DRUG_ASSIGN_ID DESC
    	""", nativeQuery = true)
    	List<HealthCareDrugAssign> findFavouriteLabelsMedications(
    	        @Param("doctorPartyIds") List<String> doctorPartyIds,
    	        @Param("labels") String labels
    	);
	
	@Query("SELECT h FROM HealthCareDrugAssign h WHERE h.doctorPartyId = :doctorPartyId AND h.rxNorm = :rxNorm")
	Optional<HealthCareDrugAssign> findByDoctorPartyIdAndRxNorm(@Param("doctorPartyId") String doctorPartyId, @Param("rxNorm") String rxNorm);

	@Query("SELECT h FROM HealthCareDrugAssign h WHERE h.doctorPartyId = :doctorPartyId AND h.shortDescription = :shortDescription AND (h.rxNorm IS NULL OR h.rxNorm = '')")
	Optional<HealthCareDrugAssign> findByDoctorPartyIdAndShortDescription(@Param("doctorPartyId") String doctorPartyId, @Param("shortDescription") String shortDescription);

    boolean existsByDoctorPartyIdAndRxNormAndShortDescription(String doctorPartyId, String rxnorm, String shortDescription);


}
