package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareDirectives;

@Repository
public interface HealthCareDirectivesRepository extends JpaRepository<HealthCareDirectives, String> {
	
	@Query(value = """
		    SELECT 
		        HEALTH_CARE_DIRECTIVE_ID,
		        HEALTH_CARE_VISIT_ID,
		        PARTY_ID,
		        MODULETYPE,
		        DESCRIPTION,
		        DATE_FORMAT(CREATED_STAMP, '%Y-%m-%d %H:%i:%s') AS CREATED_STAMP,
		        DATE_FORMAT(LAST_UPDATED_STAMP, '%Y-%m-%d %H:%i:%s') AS LAST_UPDATED_STAMP,
		        USER_FULLNAME
		    FROM HEALTH_CARE_DIRECTIVES
		    WHERE PARTY_ID = :patientPartyId
		      AND HEALTH_CARE_VISIT_ID = :healthCareVisitId
		    ORDER BY HEALTH_CARE_DIRECTIVE_ID
		    """, nativeQuery = true)
		List<Object[]> findDirectivesByPatientPartyIdAndVisitId(
		    @Param("patientPartyId") String patientPartyId,
		    @Param("healthCareVisitId") String healthCareVisitId
		);

		@Query(value = """
			    SELECT 
			        HEALTH_CARE_DIRECTIVE_ID,
			        HEALTH_CARE_VISIT_ID,
			        PARTY_ID,
			        MODULETYPE,
			        DESCRIPTION
			    FROM HEALTH_CARE_DIRECTIVES
			    WHERE HEALTH_CARE_VISIT_ID = :healthCareVisitId
			    ORDER BY HEALTH_CARE_DIRECTIVE_ID
			    """, nativeQuery = true)
			List<Object[]> findDirectivesByVisitId(
			    @Param("healthCareVisitId") String healthCareVisitId
			);
	
			boolean existsByHealthCareVisitId(String visitId);

	List<HealthCareDirectives> findAllByHealthCareVisitId(String visitId);
}
