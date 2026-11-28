package com.health.medicalrecord.repository;

import com.health.model.entity.HealthCareStatusAssign;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HealthCareStatusAssignRepository extends JpaRepository<HealthCareStatusAssign, String> {
    List<HealthCareStatusAssign> findByDoctorPartyId(String doctorPartyId);
    
    @Query(value = """
    	    SELECT h FROM HealthCareStatusAssign h
            WHERE h.doctorPartyId IN (:doctorPartyIds)
    	    AND (:search IS NULL OR LOWER(h.snomedCt) LIKE LOWER(CONCAT('%', :search, '%'))
    	                      OR LOWER(h.description) LIKE LOWER(CONCAT('%', :search, '%')))
    	    ORDER BY h.healthCareStatusAssignId DESC
    	""")
    	List<HealthCareStatusAssign> findFavorites(
    		@Param("doctorPartyIds") List<String> doctorPartyIds,
    	    @Param("search") String search
    	);
    
    
    @Query(value = """
    	    SELECT * 
    	    FROM HEALTH_CARE_STATUS_ASSIGN h
    	    WHERE h.DOCTOR_PARTY_ID IN (:doctorPartyIds)
    	      AND (
    	            :labels IS NULL
    	            OR :labels = ''
    	            OR EXISTS (
    	                SELECT 1 
    	                FROM MODULE_LABEL ml
    	                WHERE ml.MODULE_ASSIGN_ID = h.HEALTH_CARE_STATUS_ASSIGN_ID
    	                  AND ml.MODULE = 'STATUS'
    	                  AND ml.LABEL_ID = :labels
    	            )
    	          )
    	    ORDER BY h.HEALTH_CARE_STATUS_ASSIGN_ID DESC
    	""", nativeQuery = true)
    	List<HealthCareStatusAssign> findLabelsFavorites(
    	        @Param("doctorPartyIds") List<String> doctorPartyIds,
    	        @Param("labels") String labels
    	);
 
    @Query("""
    	    SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
    	    FROM HealthCareStatusAssign h
    	    WHERE h.doctorPartyId = :doctorPartyId
    	      AND h.snomedCt = :snomedCt
    	      AND (:excludeId IS NULL OR h.healthCareStatusAssignId <> :excludeId)
    	""")
    	boolean existsDuplicateByCode(@Param("doctorPartyId") String doctorPartyId,
    	                              @Param("snomedCt") String snomedCt,
    	                              @Param("excludeId") String excludeId);

    	@Query("""
    	    SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
    	    FROM HealthCareStatusAssign h
    	    WHERE h.doctorPartyId = :doctorPartyId
    	      AND LOWER(h.description) = LOWER(:description)
    	      AND (:excludeId IS NULL OR h.healthCareStatusAssignId <> :excludeId)
    	""")
    	boolean existsDuplicateByDescription(@Param("doctorPartyId") String doctorPartyId,
    	                                     @Param("description") String description,
    	                                     @Param("excludeId") String excludeId);

}
