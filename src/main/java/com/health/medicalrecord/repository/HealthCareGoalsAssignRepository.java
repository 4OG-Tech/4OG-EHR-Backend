package com.health.medicalrecord.repository;

import com.health.model.entity.HealthCareGoalsAssign;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HealthCareGoalsAssignRepository extends JpaRepository<HealthCareGoalsAssign, String> {
    List<HealthCareGoalsAssign> findByDoctorPartyId(String doctorPartyId);
    
	@Query("""
			SELECT h FROM HealthCareGoalsAssign h WHERE h.doctorPartyId IN (:doctorPartyIds) AND LOWER(h.goals) LIKE LOWER(CONCAT('%', :search, '%')) 
			ORDER BY h.healthCareGoalAssignId DESC 
			""")
	List<HealthCareGoalsAssign> getFavGoalsByDoctor(@Param("doctorPartyIds") List<String> doctorPartyIds,
			@Param("search") String search);
	
	
		@Query(value = """
		    	    SELECT * 
		    	    FROM HEALTH_CARE_GOALS_ASSIGN h
		    	    WHERE h.DOCTOR_PARTY_ID IN (:doctorPartyIds)
		    	      AND (
		    	            :labels IS NULL
		    	            OR :labels = ''
		    	            OR EXISTS (
		    	                SELECT 1 
		    	                FROM MODULE_LABEL ml
		    	                WHERE ml.MODULE_ASSIGN_ID = h.HEALTH_CARE_GOAL_ASSIGN_ID
		    	                  AND ml.MODULE = 'GOALS'
		    	                  AND ml.LABEL_ID = :labels
		    	            )
		    	          )
		    	    ORDER BY h.HEALTH_CARE_GOAL_ASSIGN_ID DESC
		    	""", nativeQuery = true)
		    	List<HealthCareGoalsAssign> getFavGoalsLabelsByDoctor(
		    	        @Param("doctorPartyIds") List<String> doctorPartyIds,
		    	        @Param("labels") String labels
		    	);

}
