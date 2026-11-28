package com.health.medicalrecord.repository;

import com.health.model.entity.HealthCareDiagnosis;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HealthCareDiagnosisRepository extends JpaRepository<HealthCareDiagnosis, String> {
	
	@Query(value = """
		    SELECT 
			    hcd.HEALTH_CARE_DIAGNOSIS_ID AS healthCareDiagnosisId,
			    hcd.ICD10_CM_ID AS icd10CmId,
			    hcd.SNOMED_CT AS snomedCt,
			    hcd.PARTY_ID AS patientPartyId,
			    hcd.DESCRIPTION AS description,
			    hcd.SHORT_DESCRIPTION AS shortDescription,
			    hcd.FROM_DATE AS fromDate,
			    hcd.THRU_DATE AS thruDate,
			    hcvr.HEALTH_CARE_VISIT_ID AS healthCareVisitId,
			    hcvr.HEALTH_CARE_VISIT_REASON_ID AS healthCareVisitReasonId,
			    DATE_FORMAT(hcd.CREATED_STAMP, '%Y-%m-%d %H:%i:%s') AS createdStamp,
			    DATE_FORMAT(hcd.LAST_UPDATED_STAMP, '%Y-%m-%d %H:%i:%s') AS lastUpdatedStamp,
			    hcd.USER_FULLNAME AS userFullname
			FROM HEALTH_CARE_DIAGNOSIS hcd
			LEFT JOIN HEALTH_CARE_VISIT_REASON hcvr 
			  ON hcd.HEALTH_CARE_DIAGNOSIS_ID = hcvr.HEALTH_CARE_DIAGNOSIS_ID
			WHERE hcd.THRU_DATE IS NULL
			  AND hcvr.HEALTH_CARE_VISIT_ID = :visitId
			ORDER BY hcd.HEALTH_CARE_DIAGNOSIS_ID ASC
		    """, nativeQuery = true)
		List<Object[]> getDiagnosisByVisitId(@Param("visitId") String visitId);
	
	
	@Query(value = """
		    SELECT 
		        hcd.HEALTH_CARE_DIAGNOSIS_ID, 
		        hcd.ICD10_CM_ID,
		        hcd.SNOMED_CT,
		        hcd.PARTY_ID,
		        hcd.DESCRIPTION,
		        hcd.SHORT_DESCRIPTION,
		        hcd.FROM_DATE,
		        hcd.THRU_DATE,
		        hcvr.HEALTH_CARE_VISIT_ID,
			    hcvr.HEALTH_CARE_VISIT_REASON_ID
		    FROM HEALTH_CARE_DIAGNOSIS hcd 
		    LEFT JOIN HEALTH_CARE_VISIT_REASON hcvr 
			ON hcd.HEALTH_CARE_DIAGNOSIS_ID = hcvr.HEALTH_CARE_DIAGNOSIS_ID
		    WHERE hcd.PARTY_ID = :partyId 
		        AND hcd.THRU_DATE IS NOT NULL 
		        AND hcd.HEALTH_CARE_DRUG_ID IS NULL 
		    ORDER BY hcd.THRU_DATE DESC
		    """, nativeQuery = true)
		Page<Object[]> findPastHealthCareDiagnosis(@Param("partyId") String patientPartyId, Pageable pageable);
		
		@Query(value = """
			    SELECT 
			        hcd.HEALTH_CARE_DIAGNOSIS_ID, 
			        hcd.ICD10_CM_ID,
			        hcd.SNOMED_CT,
			        hcd.PARTY_ID,
			        hcd.DESCRIPTION,
			        hcd.SHORT_DESCRIPTION,
			        hcd.FROM_DATE,
			        hcd.THRU_DATE,
			        hcvr.HEALTH_CARE_VISIT_ID,
			        hcvr.HEALTH_CARE_VISIT_REASON_ID
			    FROM HEALTH_CARE_DIAGNOSIS hcd 
			    LEFT JOIN HEALTH_CARE_VISIT_REASON hcvr 
			        ON hcd.HEALTH_CARE_DIAGNOSIS_ID = hcvr.HEALTH_CARE_DIAGNOSIS_ID
			    WHERE hcd.PARTY_ID = :partyId 
			        AND hcd.THRU_DATE IS NULL 
			        AND hcd.HEALTH_CARE_DRUG_ID IS NULL 
			        AND ((:visitId IS NULL OR :visitId = '') OR hcvr.HEALTH_CARE_VISIT_ID < :visitId)
			    ORDER BY hcd.HEALTH_CARE_DIAGNOSIS_ID DESC
			    """, nativeQuery = true)
			Page<Object[]> findUncuredHealthCareDiagnosis(@Param("partyId") String patientPartyId,@Param("visitId") String visitId, Pageable pageable);

			
		
		 // Case 1: If visitId is empty (get latest visit for doctor and patient)
	    @Query(value = """
	        SELECT 
	            hcd.HEALTH_CARE_DIAGNOSIS_ID AS healthCareDiagnosisId,
	            hcd.ICD10_CM_ID AS icd10CmId,
	            hcd.SNOMED_CT AS snomedCt,
	            hcd.PARTY_ID AS partyId,
	            hcd.DESCRIPTION AS description,
	            hcd.SHORT_DESCRIPTION AS shortDescription,
	            hcd.FROM_DATE AS fromDate,
	            hcd.THRU_DATE AS thruDate,
	            hcvr.HEALTH_CARE_VISIT_ID AS healthCareVisitId,
	            hcvr.HEALTH_CARE_VISIT_REASON_ID AS healthCareVisitReasonId
	        FROM HEALTH_CARE_DIAGNOSIS hcd
	        JOIN HEALTH_CARE_VISIT_REASON hcvr 
	          ON hcd.HEALTH_CARE_DIAGNOSIS_ID = hcvr.HEALTH_CARE_DIAGNOSIS_ID
	        WHERE hcd.PARTY_ID = :partyId
	          AND hcvr.HEALTH_CARE_VISIT_ID = (
	              SELECT HEALTH_CARE_VISIT_ID FROM HEALTH_CARE_VISIT
	              WHERE DOCTOR_PARTY_ID = :doctorPartyId
	              AND PARTY_ID = hcd.PARTY_ID
	              ORDER BY HEALTH_CARE_VISIT_ID DESC LIMIT 1
	          )
	        ORDER BY hcd.HEALTH_CARE_DIAGNOSIS_ID
	        """, nativeQuery = true)
	    List<Object[]> findLatestDiagnosisByDoctorAndPatient(@Param("partyId") String partyId, @Param("doctorPartyId") String doctorPartyId);

	    // Case 2: If visitId is present (get previous visit before current one)
	    @Query(value = """
	        SELECT 
	            hcd.HEALTH_CARE_DIAGNOSIS_ID AS healthCareDiagnosisId,
	            hcd.ICD10_CM_ID AS icd10CmId,
	            hcd.SNOMED_CT AS snomedCt,
	            hcd.PARTY_ID AS partyId,
	            hcd.DESCRIPTION AS description,
	            hcd.SHORT_DESCRIPTION AS shortDescription,
	            hcd.FROM_DATE AS fromDate,
	            hcd.THRU_DATE AS thruDate,
	            hcvr.HEALTH_CARE_VISIT_ID AS healthCareVisitId,
	            hcvr.HEALTH_CARE_VISIT_REASON_ID AS healthCareVisitReasonId
	        FROM HEALTH_CARE_DIAGNOSIS hcd
	        JOIN HEALTH_CARE_VISIT_REASON hcvr 
	          ON hcd.HEALTH_CARE_DIAGNOSIS_ID = hcvr.HEALTH_CARE_DIAGNOSIS_ID
	        WHERE hcd.PARTY_ID = :partyId
	          AND hcvr.HEALTH_CARE_VISIT_ID = (
	              SELECT HEALTH_CARE_VISIT_ID FROM HEALTH_CARE_VISIT
	              WHERE DOCTOR_PARTY_ID = :doctorPartyId
	              AND PARTY_ID = hcd.PARTY_ID
	              AND HEALTH_CARE_VISIT_ID < :visitId
	              ORDER BY HEALTH_CARE_VISIT_ID DESC LIMIT 1
	          )
	        ORDER BY hcd.HEALTH_CARE_DIAGNOSIS_ID
	        """, nativeQuery = true)
	    List<Object[]> findPreviousDiagnosisByDoctorAndPatientBeforeVisit(@Param("partyId") String partyId, @Param("doctorPartyId") String doctorPartyId, @Param("visitId") String visitId);



	        @Query(value = """
	            SELECT
	                SHORT_DESCRIPTION
	            FROM HEALTH_CARE_DIAGNOSIS
	            WHERE HEALTH_CARE_DIAGNOSIS_ID IN (
	                SELECT HEALTH_CARE_DIAGNOSIS_ID
	                FROM HEALTH_CARE_VISIT_REASON
	                WHERE HEALTH_CARE_VISIT_ID IN (
	                    SELECT HEALTH_CARE_VISIT_ID
	                    FROM HEALTH_CARE_VISIT
	                    WHERE DOCTOR_PARTY_ID = :doctorPartyId
	                )
	            )
	            AND (ICD10_CM_ID = '' OR ICD10_CM_ID IS NULL)
	            AND (SNOMED_CT = '' OR SNOMED_CT IS NULL)
	            AND LOWER(SHORT_DESCRIPTION) LIKE LOWER(CONCAT('%', :search, '%'))
	            GROUP BY SHORT_DESCRIPTION
	            LIMIT 10
	            """, nativeQuery = true)
	        List<String> findShortDescriptionsByDoctorAndSearch( @Param("doctorPartyId") String doctorPartyId, @Param("search") String search);

	@Query("SELECT hcd FROM HealthCareDiagnosis hcd JOIN HealthCareVisitReason hcvr ON hcd.healthCareDiagnosisId = hcvr.diagnosis.healthCareDiagnosisId WHERE hcvr.visit.healthCareVisitId = :visitId")
	List<HealthCareDiagnosis> findAllByHealthCareVisitId(@Param("visitId") String visitId);
}

