package com.health.medicalrecord.repository;




import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareDirectivesAssign;

@Repository
public interface HealthCareDirectivesAssignRepository extends JpaRepository<HealthCareDirectivesAssign, String> {
	
	@Query(value = """
		    SELECT 
			    HEALTH_CARE_DIRECTIVE_ASSIGN_ID, 
			    MODULETYPE, 
			    DESCRIPTION,
			    DOCTOR_PARTY_ID
			FROM HEALTH_CARE_DIRECTIVES_ASSIGN
			WHERE DOCTOR_PARTY_ID IN (:doctorPartyIds)
			  AND (
			    :search IS NULL OR :search = '' OR 
			    LOWER(DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
			  )
			ORDER BY HEALTH_CARE_DIRECTIVE_ASSIGN_ID DESC
		    """, 
		    nativeQuery = true)
		List<Object[]> findDirectivesWithSearch(@Param("doctorPartyIds") List<String> doctorPartyIds, @Param("search") String search);
		
		@Query(value = """
			    SELECT 
				    HEALTH_CARE_DIRECTIVE_ASSIGN_ID, 
				    MODULETYPE, 
				    DESCRIPTION,
				    DOCTOR_PARTY_ID
				FROM HEALTH_CARE_DIRECTIVES_ASSIGN
				WHERE DOCTOR_PARTY_ID IN (:doctorPartyIds)
				  AND (:labels IS NULL OR :labels = '' OR EXISTS (
			            SELECT 1 FROM MODULE_LABEL ml 
			            WHERE ml.MODULE_ASSIGN_ID = HEALTH_CARE_DIRECTIVE_ASSIGN_ID
			            AND ml.MODULE = 'DIRECTIVES' 
			            AND ml.LABEL_ID IN (:labels)
			        ))
				ORDER BY HEALTH_CARE_DIRECTIVE_ASSIGN_ID DESC
			    """, 
			    nativeQuery = true)
			List<Object[]> findDirectivesLabelsWithSearch(@Param("doctorPartyIds") List<String> doctorPartyIds,@Param("labels") String labels);
		
		@Query(value = """
			    SELECT CASE WHEN COUNT(*) > 0 THEN TRUE ELSE FALSE END
			    FROM HEALTH_CARE_DIRECTIVES_ASSIGN
			    WHERE DOCTOR_PARTY_ID = :doctorPartyId
			      AND MODULETYPE = :moduleType
			      AND LOWER(DESCRIPTION) = LOWER(:description)
			      AND (:excludeId IS NULL OR HEALTH_CARE_DIRECTIVE_ASSIGN_ID <> :excludeId)
			    """, nativeQuery = true)
		Long  existsDuplicate(@Param("doctorPartyId") String doctorPartyId,
			                        @Param("moduleType") String moduleType,
			                        @Param("description") String description,
			                        @Param("excludeId") String excludeId);

	    boolean existsByDoctorPartyIdAndDescription(String doctorPartyId, String description);

}

