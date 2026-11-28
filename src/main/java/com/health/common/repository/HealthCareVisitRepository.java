package com.health.common.repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.external.dto.VisitIdProjection;
import com.health.model.entity.HealthCareVisit;

@Repository
public interface HealthCareVisitRepository extends JpaRepository<HealthCareVisit, String> {
    
	/*
	 * @Query( value = "WITH latest_reason AS (" +
	 * "    SELECT HEALTH_CARE_VISIT_ID, TRIAGE " + "    FROM (" +
	 * "        SELECT HEALTH_CARE_VISIT_ID, TRIAGE, " +
	 * "               ROW_NUMBER() OVER (PARTITION BY HEALTH_CARE_VISIT_ID ORDER BY CREATED_STAMP DESC) AS rn "
	 * + "        FROM HEALTH_CARE_VISIT_REASON " +
	 * "        WHERE TRIAGE IS NOT NULL " + "    ) r " + "    WHERE rn = 1 " +
	 * "), " + "diagnosis_match AS (" +
	 * "    SELECT DISTINCT r2.HEALTH_CARE_VISIT_ID " +
	 * "    FROM HEALTH_CARE_VISIT_REASON r2 " +
	 * "    JOIN HEALTH_CARE_DIAGNOSIS d2 ON r2.HEALTH_CARE_DIAGNOSIS_ID = d2.HEALTH_CARE_DIAGNOSIS_ID "
	 * + "    WHERE :diagnosisValue IS NOT NULL " +
	 * "      AND LOWER(TRIM(d2.SHORT_DESCRIPTION)) = LOWER(TRIM(:diagnosisValue)) "
	 * + "), " + "symptom_match AS (" +
	 * "    SELECT DISTINCT r2.HEALTH_CARE_VISIT_ID " +
	 * "    FROM HEALTH_CARE_VISIT_REASON r2 " +
	 * "    JOIN HEALTH_CARE_SYMPTOM d2 ON r2.HEALTH_CARE_SYMPTOM_ID = d2.HEALTH_CARE_SYMPTOM_ID "
	 * + "    WHERE :symptomsValue IS NOT NULL " +
	 * "      AND LOWER(TRIM(d2.SHORT_DESCRIPTION)) = LOWER(TRIM(:symptomsValue)) "
	 * + ") " + "SELECT v.HEALTH_CARE_VISIT_ID AS visitId, " +
	 * "       DATE_FORMAT(v.FROM_DATE, '%Y-%m-%d %r') AS createdOn, " +
	 * "       DATE_FORMAT(v.THRU_DATE, '%Y-%m-%d %r') AS updatedOn, " +
	 * "       p.FIRST_NAME AS firstName, " + "       p.LAST_NAME AS lastName, " +
	 * "       p.PARTY_ID AS patientPartyId, " +
	 * "       s.STATUS_ID AS visitStatus, " + "       r.TRIAGE AS appointmentType "
	 * + "FROM HEALTH_CARE_VISIT v " +
	 * "LEFT JOIN PERSON p ON v.PARTY_ID = p.PARTY_ID " +
	 * "LEFT JOIN HEALTH_CARE_VISIT_STATUS s ON v.HEALTH_CARE_VISIT_ID = s.HEALTH_CARE_VISIT_ID "
	 * +
	 * "LEFT JOIN latest_reason r ON v.HEALTH_CARE_VISIT_ID = r.HEALTH_CARE_VISIT_ID "
	 * +
	 * "LEFT JOIN diagnosis_match dm ON v.HEALTH_CARE_VISIT_ID = dm.HEALTH_CARE_VISIT_ID "
	 * +
	 * "LEFT JOIN symptom_match sm ON v.HEALTH_CARE_VISIT_ID = sm.HEALTH_CARE_VISIT_ID "
	 * + "WHERE v.DOCTOR_PARTY_ID IN (:doctorIds) " +
	 * "  AND (:patientPartyId IS NULL OR v.PARTY_ID = :patientPartyId) " +
	 * "  AND (:fromDate IS NULL OR v.FROM_DATE >= :fromDate) " +
	 * "  AND (:toDate IS NULL OR v.FROM_DATE < :toDate) " +
	 * "  AND (:appointmentType IS NULL OR r.TRIAGE = :appointmentType) " +
	 * "  AND (:appointmentStatus IS NULL OR s.STATUS_ID = :appointmentStatus) " +
	 * "  AND (:diagnosisValue IS NULL OR dm.HEALTH_CARE_VISIT_ID IS NOT NULL) " +
	 * "  AND (:symptomsValue IS NULL OR sm.HEALTH_CARE_VISIT_ID IS NOT NULL) " +
	 * "ORDER BY v.FROM_DATE DESC",
	 * 
	 * countQuery =
	 * "SELECT COUNT(*) FROM HEALTH_CARE_VISIT v WHERE v.DOCTOR_PARTY_ID IN (:doctorIds)"
	 * , nativeQuery = true ) Page<Map<String, Object>> findVisitsWithFilters(
	 * 
	 * @Param("doctorIds") List<String> doctorIds,
	 * 
	 * @Param("patientPartyId") String patientPartyId,
	 * 
	 * @Param("fromDate") Date fromDate,
	 * 
	 * @Param("toDate") Date toDate,
	 * 
	 * @Param("appointmentType") String appointmentType,
	 * 
	 * @Param("appointmentStatus") String appointmentStatus,
	 * 
	 * @Param("diagnosisValue") String diagnosisValue,
	 * 
	 * @Param("symptomsValue") String symptomsValue, Pageable pageable );
	 */

    
//	@Query(value = """
//		    SELECT
//		        v.HEALTH_CARE_VISIT_ID AS visitId,
//		        DATE_FORMAT(v.FROM_DATE, '%Y-%m-%d %r') AS createdOn,
//		        DATE_FORMAT(v.THRU_DATE, '%Y-%m-%d %r') AS updatedOn,
//		        p.FIRST_NAME AS firstName,
//		        p.LAST_NAME AS lastName,
//		       	CASE 
//		            WHEN p1.PERSONAL_TITLE IS NOT NULL AND p1.PERSONAL_TITLE != '' 
//		                THEN CONCAT(p1.PERSONAL_TITLE, '. ', p1.FIRST_NAME, ' ', p1.LAST_NAME) 
//		            ELSE CONCAT(p1.FIRST_NAME, ' ', p1.LAST_NAME) 
//		        END AS doctorName,
//		        p.PARTY_ID AS patientPartyId,
//		        s.STATUS_ID AS visitStatus,
//		        vr.TRIAGE AS appointmentType
//		    FROM HEALTH_CARE_VISIT v
//		    LEFT JOIN PERSON p ON v.PARTY_ID = p.PARTY_ID
//		    LEFT JOIN PERSON p1 ON v.DOCTOR_PARTY_ID = p1.PARTY_ID
//		    LEFT JOIN HEALTH_CARE_VISIT_STATUS s ON v.HEALTH_CARE_VISIT_ID = s.HEALTH_CARE_VISIT_ID
//		    LEFT JOIN (
//		        SELECT r1.HEALTH_CARE_VISIT_ID, r1.TRIAGE
//		        FROM HEALTH_CARE_VISIT_REASON r1
//		        LEFT JOIN HEALTH_CARE_VISIT_REASON r2
//		          ON r1.HEALTH_CARE_VISIT_ID = r2.HEALTH_CARE_VISIT_ID
//		         AND r1.CREATED_STAMP < r2.CREATED_STAMP
//		        WHERE r2.HEALTH_CARE_VISIT_ID IS NULL
//		          AND r1.TRIAGE IS NOT NULL
//		    ) vr ON v.HEALTH_CARE_VISIT_ID = vr.HEALTH_CARE_VISIT_ID
//		    WHERE v.DOCTOR_PARTY_ID IN (:doctorIds)
//		      AND (:patientPartyId IS NULL OR v.PARTY_ID = :patientPartyId)
//		      AND (:fromDate IS NULL OR v.FROM_DATE >= :fromDate)
//		      AND (:toDate IS NULL OR v.FROM_DATE < :toDate)
//		      AND (:appointmentType IS NULL OR vr.TRIAGE = :appointmentType)
//		      AND (:appointmentStatus IS NULL OR s.STATUS_ID = :appointmentStatus)
//		      AND (
//		        :diagnosisValue IS NULL OR EXISTS (
//		          SELECT 1
//		          FROM HEALTH_CARE_VISIT_REASON r2
//		          JOIN HEALTH_CARE_DIAGNOSIS d2 ON r2.HEALTH_CARE_DIAGNOSIS_ID = d2.HEALTH_CARE_DIAGNOSIS_ID
//		          WHERE r2.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
//		            AND LOWER(TRIM(d2.SHORT_DESCRIPTION)) = LOWER(TRIM(:diagnosisValue))
//		        )
//		      )
//		      AND (
//		        :symptomsValue IS NULL OR EXISTS (
//		          SELECT 1
//		          FROM HEALTH_CARE_VISIT_REASON r3
//		          JOIN HEALTH_CARE_SYMPTOM s3 ON r3.HEALTH_CARE_SYMPTOM_ID = s3.HEALTH_CARE_SYMPTOM_ID
//		          WHERE r3.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
//		            AND LOWER(TRIM(s3.SHORT_DESCRIPTION)) = LOWER(TRIM(:symptomsValue))
//		        )
//		      )
//		    ORDER BY v.FROM_DATE DESC
//		    """,
//
//		    countQuery = """
//		    SELECT COUNT(*)
//		    FROM HEALTH_CARE_VISIT v
//		    LEFT JOIN PERSON p ON v.PARTY_ID = p.PARTY_ID
//		    LEFT JOIN HEALTH_CARE_VISIT_STATUS s ON v.HEALTH_CARE_VISIT_ID = s.HEALTH_CARE_VISIT_ID
//		    LEFT JOIN (
//		        SELECT r1.HEALTH_CARE_VISIT_ID, r1.TRIAGE
//		        FROM HEALTH_CARE_VISIT_REASON r1
//		        LEFT JOIN HEALTH_CARE_VISIT_REASON r2
//		          ON r1.HEALTH_CARE_VISIT_ID = r2.HEALTH_CARE_VISIT_ID
//		         AND r1.CREATED_STAMP < r2.CREATED_STAMP
//		        WHERE r2.HEALTH_CARE_VISIT_ID IS NULL
//		          AND r1.TRIAGE IS NOT NULL
//		    ) vr ON v.HEALTH_CARE_VISIT_ID = vr.HEALTH_CARE_VISIT_ID
//		    WHERE v.DOCTOR_PARTY_ID IN (:doctorIds)
//		      AND (:patientPartyId IS NULL OR v.PARTY_ID = :patientPartyId)
//		      AND (:fromDate IS NULL OR v.FROM_DATE >= :fromDate)
//		      AND (:toDate IS NULL OR v.FROM_DATE < :toDate)
//		      AND (:appointmentType IS NULL OR vr.TRIAGE = :appointmentType)
//		      AND (:appointmentStatus IS NULL OR s.STATUS_ID = :appointmentStatus)
//		      AND (
//		        :diagnosisValue IS NULL OR EXISTS (
//		          SELECT 1
//		          FROM HEALTH_CARE_VISIT_REASON r2
//		          JOIN HEALTH_CARE_DIAGNOSIS d2 ON r2.HEALTH_CARE_DIAGNOSIS_ID = d2.HEALTH_CARE_DIAGNOSIS_ID
//		          WHERE r2.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
//		            AND LOWER(TRIM(d2.SHORT_DESCRIPTION)) = LOWER(TRIM(:diagnosisValue))
//		        )
//		      )
//		      AND (
//		        :symptomsValue IS NULL OR EXISTS (
//		          SELECT 1
//		          FROM HEALTH_CARE_VISIT_REASON r3
//		          JOIN HEALTH_CARE_SYMPTOM s3 ON r3.HEALTH_CARE_SYMPTOM_ID = s3.HEALTH_CARE_SYMPTOM_ID
//		          WHERE r3.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
//		            AND LOWER(TRIM(s3.SHORT_DESCRIPTION)) = LOWER(TRIM(:symptomsValue))
//		        )
//		      )
//		    """,
//		    nativeQuery = true)
//		Page<Map<String, Object>> findVisitsWithFilters(
//		    @Param("doctorIds") List<String> doctorIds,
//		    @Param("patientPartyId") String patientPartyId,
//		    @Param("fromDate") Date fromDate,
//		    @Param("toDate") Date toDate,
//		    @Param("appointmentType") String appointmentType,
//		    @Param("appointmentStatus") String appointmentStatus,
//		    @Param("diagnosisValue") String diagnosisValue,
//		    @Param("symptomsValue") String symptomsValue,
//		    @Param("singleTime") String singleTime,
//		    @Param("startTime") String startTime,
//		    @Param("endTime") String endTime,
//		    Pageable pageable);
	@Query(value = """
	        SELECT
	            v.HEALTH_CARE_VISIT_ID AS visitId,
	            DATE_FORMAT(v.FROM_DATE, '%Y-%m-%d %r') AS createdOn,
	            DATE_FORMAT(v.THRU_DATE, '%Y-%m-%d %r') AS updatedOn,
	            p.FIRST_NAME AS firstName,
	            p.LAST_NAME AS lastName,
	            CASE
	                WHEN p1.PERSONAL_TITLE IS NOT NULL AND p1.PERSONAL_TITLE != ''
	                    THEN CONCAT(p1.PERSONAL_TITLE, '. ', p1.FIRST_NAME, ' ', p1.LAST_NAME)
	                ELSE CONCAT(p1.FIRST_NAME, ' ', p1.LAST_NAME)
	            END AS doctorName,
	            p.PARTY_ID AS patientPartyId,
	            s.STATUS_ID AS visitStatus,
	            vr.TRIAGE AS appointmentType,
	            CASE
	                WHEN iat.HEALTH_CARE_VISIT_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED' THEN 'PIP'
	                WHEN iat.HEALTH_CARE_VISIT_ID IS NOT NULL THEN 'IP'
	                ELSE 'OP'
	            END AS patientType
	        FROM HEALTH_CARE_VISIT v
	        LEFT JOIN PERSON p ON v.PARTY_ID = p.PARTY_ID
	        LEFT JOIN PERSON p1 ON v.DOCTOR_PARTY_ID = p1.PARTY_ID
	        LEFT JOIN HEALTH_CARE_VISIT_STATUS s ON v.HEALTH_CARE_VISIT_ID = s.HEALTH_CARE_VISIT_ID
	        LEFT JOIN (
	            SELECT r1.HEALTH_CARE_VISIT_ID, r1.TRIAGE
	            FROM HEALTH_CARE_VISIT_REASON r1
	            LEFT JOIN HEALTH_CARE_VISIT_REASON r2
	                ON r1.HEALTH_CARE_VISIT_ID = r2.HEALTH_CARE_VISIT_ID
	                AND r1.CREATED_STAMP < r2.CREATED_STAMP
	            WHERE r2.HEALTH_CARE_VISIT_ID IS NULL
	                AND r1.TRIAGE IS NOT NULL
	        ) vr ON v.HEALTH_CARE_VISIT_ID = vr.HEALTH_CARE_VISIT_ID
	        LEFT JOIN INPATIENT_ADMISSION_TRACK iat ON v.HEALTH_CARE_VISIT_ID = iat.HEALTH_CARE_VISIT_ID
	        LEFT JOIN INPATIENT_ADMISSION ia ON iat.ADMISSION_ID = ia.ADMISSION_ID
	        WHERE v.DOCTOR_PARTY_ID IN (:doctorIds)
	          AND (:patientPartyId IS NULL OR v.PARTY_ID = :patientPartyId)
	          AND (:fromDate IS NULL OR v.FROM_DATE >= :fromDate)
	          AND (:toDate IS NULL OR v.FROM_DATE < :toDate)
	          AND (:appointmentType IS NULL OR vr.TRIAGE = :appointmentType)
	          AND (:appointmentStatus IS NULL OR s.STATUS_ID = :appointmentStatus)
	          AND (
	              :patientType IS NULL
	              OR (:patientType = 'PIP' AND iat.HEALTH_CARE_VISIT_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED')
	              OR (:patientType = 'IP' AND iat.HEALTH_CARE_VISIT_ID IS NOT NULL AND ia.STATUS != 'DISCHARGED')
	              OR (:patientType = 'OP' AND iat.HEALTH_CARE_VISIT_ID IS NULL)
	          )
	          AND (:admissionId IS NULL OR iat.ADMISSION_ID = :admissionId)
	          AND (
	            :diagnosisValue IS NULL OR EXISTS (
	              SELECT 1
	              FROM HEALTH_CARE_VISIT_REASON r2
	              JOIN HEALTH_CARE_DIAGNOSIS d2 ON r2.HEALTH_CARE_DIAGNOSIS_ID = d2.HEALTH_CARE_DIAGNOSIS_ID
	              WHERE r2.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
	                AND LOWER(TRIM(d2.SHORT_DESCRIPTION)) = LOWER(TRIM(:diagnosisValue))
	            )
	          )
	          AND (
	            :symptomsValue IS NULL OR EXISTS (
	              SELECT 1
	              FROM HEALTH_CARE_VISIT_REASON r3
	              JOIN HEALTH_CARE_SYMPTOM s3 ON r3.HEALTH_CARE_SYMPTOM_ID = s3.HEALTH_CARE_SYMPTOM_ID
	              WHERE r3.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
	                AND LOWER(TRIM(s3.SHORT_DESCRIPTION)) = LOWER(TRIM(:symptomsValue))
	            )
	          )
	          AND (
	              :singleTime IS NULL OR 
	              (
	                  TIME(v.FROM_DATE) >= STR_TO_DATE(:singleTime, '%H:%i')
	                  AND TIME(v.FROM_DATE) < DATE_ADD(STR_TO_DATE(:singleTime, '%H:%i'), INTERVAL 1 MINUTE)
	              )
	          )
	          AND (
	              :startTime IS NULL OR :endTime IS NULL OR
	              (
	                  TIME(v.FROM_DATE) BETWEEN STR_TO_DATE(:startTime, '%H:%i')
	                                      AND STR_TO_DATE(:endTime, '%H:%i')
	              )
	          )
	        ORDER BY v.FROM_DATE DESC
	        """,

	        countQuery = """
	        SELECT COUNT(*)
	        FROM HEALTH_CARE_VISIT v
	        LEFT JOIN PERSON p ON v.PARTY_ID = p.PARTY_ID
	        LEFT JOIN HEALTH_CARE_VISIT_STATUS s ON v.HEALTH_CARE_VISIT_ID = s.HEALTH_CARE_VISIT_ID
	        LEFT JOIN (
	            SELECT r1.HEALTH_CARE_VISIT_ID, r1.TRIAGE
	            FROM HEALTH_CARE_VISIT_REASON r1
	            LEFT JOIN HEALTH_CARE_VISIT_REASON r2
	                ON r1.HEALTH_CARE_VISIT_ID = r2.HEALTH_CARE_VISIT_ID
	                AND r1.CREATED_STAMP < r2.CREATED_STAMP
	            WHERE r2.HEALTH_CARE_VISIT_ID IS NULL
	                AND r1.TRIAGE IS NOT NULL
	        ) vr ON v.HEALTH_CARE_VISIT_ID = vr.HEALTH_CARE_VISIT_ID
	        LEFT JOIN INPATIENT_ADMISSION_TRACK iat ON v.HEALTH_CARE_VISIT_ID = iat.HEALTH_CARE_VISIT_ID
	        LEFT JOIN INPATIENT_ADMISSION ia ON iat.ADMISSION_ID = ia.ADMISSION_ID
	        WHERE v.DOCTOR_PARTY_ID IN (:doctorIds)
	          AND (:patientPartyId IS NULL OR v.PARTY_ID = :patientPartyId)
	          AND (:fromDate IS NULL OR v.FROM_DATE >= :fromDate)
	          AND (:toDate IS NULL OR v.FROM_DATE < :toDate)
	          AND (:appointmentType IS NULL OR vr.TRIAGE = :appointmentType)
	          AND (:appointmentStatus IS NULL OR s.STATUS_ID = :appointmentStatus)
	          AND (
	              :patientType IS NULL
	              OR (:patientType = 'PIP' AND iat.HEALTH_CARE_VISIT_ID IS NOT NULL AND ia.STATUS = 'DISCHARGED')
	              OR (:patientType = 'IP' AND iat.HEALTH_CARE_VISIT_ID IS NOT NULL AND ia.STATUS != 'DISCHARGED')
	              OR (:patientType = 'OP' AND iat.HEALTH_CARE_VISIT_ID IS NULL)
	          )
	          AND (:admissionId IS NULL OR iat.ADMISSION_ID = :admissionId)
	          AND (
	            :diagnosisValue IS NULL OR EXISTS (
	              SELECT 1
	              FROM HEALTH_CARE_VISIT_REASON r2
	              JOIN HEALTH_CARE_DIAGNOSIS d2 ON r2.HEALTH_CARE_DIAGNOSIS_ID = d2.HEALTH_CARE_DIAGNOSIS_ID
	              WHERE r2.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
	                AND LOWER(TRIM(d2.SHORT_DESCRIPTION)) = LOWER(TRIM(:diagnosisValue))
	            )
	          )
	          AND (
	            :symptomsValue IS NULL OR EXISTS (
	              SELECT 1
	              FROM HEALTH_CARE_VISIT_REASON r3
	              JOIN HEALTH_CARE_SYMPTOM s3 ON r3.HEALTH_CARE_SYMPTOM_ID = s3.HEALTH_CARE_SYMPTOM_ID
	              WHERE r3.HEALTH_CARE_VISIT_ID = v.HEALTH_CARE_VISIT_ID
	                AND LOWER(TRIM(s3.SHORT_DESCRIPTION)) = LOWER(TRIM(:symptomsValue))
	            )
	          )

	          AND (
	              :singleTime IS NULL OR
	              (
	                  TIME(v.FROM_DATE) >= STR_TO_DATE(:singleTime, '%H:%i')
	                  AND TIME(v.FROM_DATE) < DATE_ADD(STR_TO_DATE(:singleTime, '%H:%i'), INTERVAL 1 MINUTE)
	              )
	          )

	          AND (
	              :startTime IS NULL OR :endTime IS NULL OR
	              (
	                  TIME(v.FROM_DATE) BETWEEN STR_TO_DATE(:startTime, '%H:%i')
	                                      AND STR_TO_DATE(:endTime, '%H:%i')
	              )
	          )
	        """,
	        nativeQuery = true)
	Page<Map<String, Object>> findVisitsWithFilters(
	        @Param("doctorIds") List<String> doctorIds,
	        @Param("patientPartyId") String patientPartyId,
	        @Param("fromDate") Date fromDate,
	        @Param("toDate") Date toDate,
	        @Param("appointmentType") String appointmentType,
	        @Param("appointmentStatus") String appointmentStatus,
	        @Param("patientType") String patientType,
	        @Param("admissionId") String admissionId,
	        @Param("diagnosisValue") String diagnosisValue,
	        @Param("symptomsValue") String symptomsValue,
	        @Param("singleTime") String singleTime,
	        @Param("startTime") String startTime,
	        @Param("endTime") String endTime,
	        Pageable pageable);



//	Mulitple search query change
//    AND (
//		    (:icd10Values IS NULL OR d.ICD10_CM_ID IN (:icd10Values)) OR
//		    (:snomedValues IS NULL OR d.SNOMED_CT IN (:snomedValues)) OR
//		    (:shortDescValues IS NULL OR d.SHORT_DESCRIPTION IN (:shortDescValues))
//		)

    @Query(
            value = """
            SELECT DISTINCT v.HEALTH_CARE_VISIT_ID as healthCareVisitId, 
                            v.PARTY_ID as partyId, 
                            v.DOCTOR_PARTY_ID as doctorPartyId,
                            DATE_FORMAT(v.FROM_DATE, '%Y-%m-%d %r') as createdDate
            FROM HEALTH_CARE_VISIT v
            WHERE (:patientPartyId IS NULL OR v.PARTY_ID = :patientPartyId)
              AND (:fromDate IS NULL OR v.FROM_DATE >= :fromDate)
              AND (:toDate IS NULL OR v.FROM_DATE <= :toDate)
            """,
            nativeQuery = true
        )
        List<VisitIdProjection> findVisitIdsByPatientAndDateRange(
            @Param("patientPartyId") String patientPartyId,
            @Param("fromDate") Date fromDate,
            @Param("toDate") Date toDate
        );

	
	 @Query(value = """
		        SELECT 
		            h.healthCareVisitId AS healthCareVisitId, 
		            DATE(h.fromDate) AS visitedDate 
		        FROM HealthCareVisit h 
		        WHERE h.patientId = :patientPartyId 
		        ORDER BY h.healthCareVisitId DESC
		    """)
		    List<Object[]> findVisitSummariesByPartyId(@Param("patientPartyId") String patientPartyId);
		    
    @Query("Select h.patientId FROM HealthCareVisit h WHERE h.healthCareVisitId = :visitId")
	String findPatientIdByVisitId(@Param("visitId") String visitId);
    
    @Query(value = "SELECT HEALTH_CARE_VISIT_ID FROM HEALTH_CARE_VISIT WHERE PARTY_ID = :partyId ORDER BY HEALTH_CARE_VISIT_ID DESC LIMIT 1", nativeQuery = true)
    String findLatestVisitIdByPatientId(@Param("partyId") String partyId);
    
    
    @Query(value = """
            SELECT 
                HCV.HEALTH_CARE_VISIT_ID AS visitId,
                DATE_FORMAT(HCV.FROM_DATE, '%Y-%m-%d %r') AS createdOn,
                DATE_FORMAT(HCV.THRU_DATE, '%Y-%m-%d %r') AS updatedOn,
                CASE 
                    WHEN PN.PERSONAL_TITLE IS NOT NULL AND PN.PERSONAL_TITLE != '' 
                        THEN CONCAT(PN.PERSONAL_TITLE, '. ', PN.FIRST_NAME, ' ', PN.LAST_NAME) 
                    ELSE CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) 
                END AS doctorName,
                COALESCE(MAX(NULLIF(HCVR.DESCRIPTION, '')), 'N/A') AS visitDescription,
                HCVS.STATUS_ID AS visitStatus
            FROM HEALTH_CARE_VISIT HCV
            JOIN PERSON PN 
                ON PN.PARTY_ID = HCV.DOCTOR_PARTY_ID
            JOIN HEALTH_CARE_VISIT_STATUS HCVS 
                ON HCVS.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            LEFT JOIN HEALTH_CARE_VISIT_REASON HCVR
                ON HCVR.HEALTH_CARE_VISIT_ID = HCV.HEALTH_CARE_VISIT_ID
            WHERE HCV.PARTY_ID = :partyId
            GROUP BY HCV.HEALTH_CARE_VISIT_ID, HCV.FROM_DATE, PN.PERSONAL_TITLE, PN.FIRST_NAME, PN.LAST_NAME, HCVS.STATUS_ID
            ORDER BY HCV.LAST_UPDATED_STAMP DESC
            LIMIT 5
            """,
            nativeQuery = true)
        List<Object[]> findLastFiveVisitsByPartyId(@Param("partyId") String partyId);
        
        @Query("SELECT h.doctorPartyId FROM HealthCareVisit h WHERE h.healthCareVisitId = :visitId")
        String findDoctorIdByVisitId(@Param("visitId") String visitId);
        
        @Query("SELECT h.createdDoctorPartyId FROM HealthCareVisit h WHERE h.healthCareVisitId = :visitId")
        String findCreatedDoctorIdByVisitId(@Param("visitId") String visitId);

    @Query("Select h.healthCareVisitId FROM HealthCareVisit h WHERE h.patientId = :patientId")
	List<String> findAllVisitIdsByPatientId(@Param("patientId") String patientId);
}
