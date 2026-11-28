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

import com.health.model.entity.HealthCareClinicalHistory;

@Repository
public interface HealthCareClinicalHistoryRepository extends JpaRepository<HealthCareClinicalHistory, String>  {

	@Query(value = """
		    SELECT 
		        HEALTH_CARE_CLINICAL_HISTORY_ID,
		        HEALTH_CARE_VISIT_ID,
		        PARTY_ID,
		        DOCTOR_PARTY_ID,
		        HISTORY_OF_PRESENT_ILLNESS,
		        PAST_CLINICAL_HISTORY,
		        PROBLEM_HISTORY,
		        HOSPITALIZATION,
		        SURGICAL_HISTORY,
		        MEDICATION_HISTORY,
		        CREATED_STAMP,
                LAST_UPDATED_STAMP,
		        USER_FULLNAME
		    FROM HEALTH_CARE_CLINICAL_HISTORY
		    WHERE PARTY_ID = :patientPartyId
		    ORDER BY HEALTH_CARE_CLINICAL_HISTORY_ID
		    """, nativeQuery = true)
		List<Object[]> findClinicalHistoryByPatientPartyId(
		    @Param("patientPartyId") String patientPartyId
		);
		
		@Query(value = """
			    SELECT 
			        HEALTH_CARE_CLINICAL_HISTORY_ID,
			        HEALTH_CARE_VISIT_ID,
			        PARTY_ID,
			        DOCTOR_PARTY_ID,
			        HISTORY_OF_PRESENT_ILLNESS,
			        PAST_CLINICAL_HISTORY,
			        PROBLEM_HISTORY,
			        HOSPITALIZATION,
			        SURGICAL_HISTORY,
			        MEDICATION_HISTORY
			    FROM HEALTH_CARE_CLINICAL_HISTORY
			    WHERE HEALTH_CARE_VISIT_ID = :visitId
			    ORDER BY HEALTH_CARE_CLINICAL_HISTORY_ID
			    """, nativeQuery = true)
			List<Object[]> findClinicalHistoryByVisitId(
			    @Param("visitId") String visitId
			);

		boolean existsByHealthCareVisitId(String visitId);
		
		@Query(value = """
			    SELECT 
			        HEALTH_CARE_CLINICAL_HISTORY_ID,
			        HEALTH_CARE_VISIT_ID,
			        PARTY_ID,
			        DOCTOR_PARTY_ID,
			        HISTORY_OF_PRESENT_ILLNESS,
			        PAST_CLINICAL_HISTORY,
			        PROBLEM_HISTORY,
			        HOSPITALIZATION,
			        SURGICAL_HISTORY,
			        MEDICATION_HISTORY
			    FROM HEALTH_CARE_CLINICAL_HISTORY
			    WHERE PARTY_ID = :patientPartyId
			      AND (
			        LOWER(HISTORY_OF_PRESENT_ILLNESS) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(PAST_CLINICAL_HISTORY) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(PROBLEM_HISTORY) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(HOSPITALIZATION) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(SURGICAL_HISTORY) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(MEDICATION_HISTORY) LIKE LOWER(CONCAT('%', :search, '%'))
			      )
			    ORDER BY HEALTH_CARE_CLINICAL_HISTORY_ID
			    """,
			    countQuery = """
			    SELECT COUNT(*) FROM HEALTH_CARE_CLINICAL_HISTORY
			    WHERE PARTY_ID = :patientPartyId
			      AND (
			        LOWER(HISTORY_OF_PRESENT_ILLNESS) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(PAST_CLINICAL_HISTORY) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(PROBLEM_HISTORY) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(HOSPITALIZATION) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(SURGICAL_HISTORY) LIKE LOWER(CONCAT('%', :search, '%')) OR
			        LOWER(MEDICATION_HISTORY) LIKE LOWER(CONCAT('%', :search, '%'))
			      )
			    """,
			    nativeQuery = true)
			Page<Object[]> searchClinicalHistoryByPatientPartyId(
			    @Param("patientPartyId") String patientPartyId,
			    @Param("search") String search,
			    Pageable pageable);
			
			
			@Transactional
	        @Modifying
	        @Query("DELETE FROM HealthCareClinicalHistory h WHERE h.healthCareVisitId = :visitId")
	        void deleteByVisitId(@Param("visitId") String visitId);

	List<HealthCareClinicalHistory> findAllByHealthCareVisitId(String visitId);
	
}


