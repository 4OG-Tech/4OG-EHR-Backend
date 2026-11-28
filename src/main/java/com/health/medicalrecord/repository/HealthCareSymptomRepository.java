package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareSymptom;

@Repository
public interface HealthCareSymptomRepository extends JpaRepository<HealthCareSymptom, String> {
	
	@Query(value = """
            SELECT 
                hcvr.HEALTH_CARE_VISIT_ID, 
                hcd.HEALTH_CARE_SYMPTOM_ID, 
                hcd.PARTY_ID, 
                hcd.ICD10_CM_ID, 
                hcd.DESCRIPTION, 
                hcd.SHORT_DESCRIPTION,
                hcd.DURATION_DAYS, 
                hcd.FROM_DATE, 
                hcd.THRU_DATE,
                DATE_FORMAT(hcd.CREATED_STAMP, '%Y-%m-%d %r') AS createdStamp,
                DATE_FORMAT(hcd.LAST_UPDATED_STAMP, '%Y-%m-%d %r') AS lastUpdatedStamp,
                hcd.USER_FULLNAME
            FROM HEALTH_CARE_SYMPTOM hcd
            JOIN HEALTH_CARE_VISIT_REASON hcvr 
              ON hcd.HEALTH_CARE_SYMPTOM_ID = hcvr.HEALTH_CARE_SYMPTOM_ID
            WHERE hcvr.HEALTH_CARE_VISIT_ID = :visitId
            ORDER BY hcd.HEALTH_CARE_SYMPTOM_ID ASC
            """, nativeQuery = true)
    List<Object[]> findRawSymptomData( @Param("visitId") String visitId);
    
    
    @Query(value = """
            SELECT 
                hcvr.HEALTH_CARE_VISIT_ID, 
                hcd.HEALTH_CARE_SYMPTOM_ID, 
                hcd.PARTY_ID, 
                hcd.ICD10_CM_ID,
                hcd.SHORT_DESCRIPTION, 
                hcd.DESCRIPTION, 
                hcd.DURATION_DAYS, 
                hcd.FROM_DATE, 
                hcd.THRU_DATE
            FROM HEALTH_CARE_SYMPTOM hcd
            JOIN HEALTH_CARE_VISIT_REASON hcvr 
              ON hcd.HEALTH_CARE_SYMPTOM_ID = hcvr.HEALTH_CARE_SYMPTOM_ID
            WHERE hcd.THRU_DATE IS NULL 
              AND hcd.PARTY_ID = :partyId
              AND ((:visitId IS NULL OR :visitId = '') OR hcvr.HEALTH_CARE_VISIT_ID < :visitId)
            ORDER BY hcd.HEALTH_CARE_SYMPTOM_ID ASC
            """,
           countQuery = """
            SELECT COUNT(*) 
            FROM HEALTH_CARE_SYMPTOM hcd
            JOIN HEALTH_CARE_VISIT_REASON hcvr 
              ON hcd.HEALTH_CARE_SYMPTOM_ID = hcvr.HEALTH_CARE_SYMPTOM_ID
            WHERE hcd.THRU_DATE IS NULL 
              AND hcd.PARTY_ID = :partyId
              AND ((:visitId IS NULL OR :visitId = '') OR hcvr.HEALTH_CARE_VISIT_ID < :visitId)
            """,
           nativeQuery = true)
    Page<Object[]> findUncuredSymptomData( @Param("partyId") String partyId,@Param("visitId") String visitId, Pageable pageable);


    
    @Query(value = """
            SELECT 
                hcvr.HEALTH_CARE_VISIT_ID, 
                hcd.HEALTH_CARE_SYMPTOM_ID, 
                hcd.PARTY_ID, 
                hcd.ICD10_CM_ID, 
                hcd.SHORT_DESCRIPTION,
                hcd.DESCRIPTION, 
                hcd.DURATION_DAYS, 
                hcd.FROM_DATE, 
                hcd.THRU_DATE
            FROM HEALTH_CARE_SYMPTOM hcd
            JOIN HEALTH_CARE_VISIT_REASON hcvr 
              ON hcd.HEALTH_CARE_SYMPTOM_ID = hcvr.HEALTH_CARE_SYMPTOM_ID
            WHERE hcd.PARTY_ID = :partyId AND hcd.THRU_DATE IS NOT NULL
            ORDER BY hcd.THRU_DATE DESC
            """,
           countQuery = """
            SELECT COUNT(*) 
            FROM HEALTH_CARE_SYMPTOM hcd
            JOIN HEALTH_CARE_VISIT_REASON hcvr 
              ON hcd.HEALTH_CARE_SYMPTOM_ID = hcvr.HEALTH_CARE_SYMPTOM_ID
            WHERE hcd.PARTY_ID = :partyId AND hcd.THRU_DATE IS NOT NULL
            """,
           nativeQuery = true)
    Page<Object[]> findPastSymptomData(@Param("partyId") String patientPartyId, Pageable pageable);

    @Query("SELECT hcs FROM HealthCareSymptom hcs JOIN HealthCareVisitReason hcvr ON hcs.healthCareSymptomId = hcvr.symptom.healthCareSymptomId WHERE hcvr.visit.healthCareVisitId = :healthCareVisitId")
    List<HealthCareSymptom> findAllByHealthCareVisitId(@Param("healthCareVisitId") String healthCareVisitId);
}