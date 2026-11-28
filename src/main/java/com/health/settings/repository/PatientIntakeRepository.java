package com.health.settings.repository;

import com.health.model.entity.HealthCarePatientIntakeRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.Map;

@Repository
public interface PatientIntakeRepository extends JpaRepository<HealthCarePatientIntakeRequest, String> {

    @Query(value = """
        SELECT 
    		CASE 
			    WHEN PN.PERSONAL_TITLE IS NOT NULL AND PN.PERSONAL_TITLE != '' 
			        THEN CONCAT(PN.PERSONAL_TITLE, '. ', PN.FIRST_NAME, ' ', PN.LAST_NAME) 
			    ELSE CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) 
			END AS doctorName,
            CONCAT(PN1.FIRST_NAME, ' ', PN1.LAST_NAME) AS patientName,
            UL.USER_LOGIN_ID AS userLoginId,
            UL.COUNTRY_CODE AS countryCode,
            UL.PRIMARY_PHONE AS mobileNumber,
            PN1.BIRTH_DATE AS birthDate,
            PN1.GENDER AS gender,
            HCPIR.EMAIL_ID AS emailId,
            HCPIR.DESCRIPTION AS description,
            HCPIR.CREATED_STAMP AS date,
            DATE_FORMAT(HCPIR.CREATED_STAMP, '%h:%i %p') AS time
        FROM HEALTH_CARE_PATIENT_INTAKE_REQUEST HCPIR
        LEFT JOIN PARTY_RELATIONSHIP PR ON HCPIR.DOCTOR_PARTY_ID = PR.PARTY_ID_TO
        LEFT JOIN PERSON PN ON PN.PARTY_ID = HCPIR.DOCTOR_PARTY_ID
        LEFT JOIN PERSON PN1 ON PN1.PARTY_ID = HCPIR.PATIENT_PARTY_ID
        LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = HCPIR.PATIENT_PARTY_ID
        WHERE PR.PARTY_ID_FROM = :partyIdFrom      
        AND PR.ROLE_TYPE_ID_FROM IN ('HOSPITAL-OWNER', 'HOSPITAL')
    	AND (:doctorPartyId IS NULL OR HCPIR.DOCTOR_PARTY_ID = :doctorPartyId)
        AND (:patientPartyId IS NULL OR HCPIR.PATIENT_PARTY_ID = :patientPartyId)
        AND (
            :dateFilter IS NULL OR (
    		    (:fromDate IS NULL OR HCPIR.CREATED_STAMP BETWEEN :fromDate AND :toDate)
            )
        )
        ORDER BY HCPIR.CREATED_STAMP DESC
        """,
        countQuery = """
        SELECT COUNT(*) 
        FROM HEALTH_CARE_PATIENT_INTAKE_REQUEST HCPIR
        LEFT JOIN PARTY_RELATIONSHIP PR ON HCPIR.DOCTOR_PARTY_ID = PR.PARTY_ID_TO
        LEFT JOIN PERSON PN ON PN.PARTY_ID = HCPIR.DOCTOR_PARTY_ID
        LEFT JOIN PERSON PN1 ON PN1.PARTY_ID = HCPIR.PATIENT_PARTY_ID
        LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = HCPIR.PATIENT_PARTY_ID
        WHERE PR.PARTY_ID_FROM = :partyIdFrom       
        AND PR.ROLE_TYPE_ID_FROM IN ('HOSPITAL-OWNER', 'HOSPITAL')
        AND (:doctorPartyId IS NULL OR HCPIR.DOCTOR_PARTY_ID = :doctorPartyId)
        AND (:patientPartyId IS NULL OR HCPIR.PATIENT_PARTY_ID = :patientPartyId)
        AND (
            :dateFilter IS NULL OR (
                (:fromDate IS NULL OR HCPIR.CREATED_STAMP BETWEEN :fromDate AND :toDate)
            )
        )
        """,
        nativeQuery = true)
    Page<Map<String, Object>> findPatientIntakeRequests(
        @Param("partyIdFrom") String partyIdFrom,
        @Param("doctorPartyId") String doctorPartyId,
        @Param("patientPartyId") String patientPartyId,
        @Param("dateFilter") String dateFilter,
        @Param("fromDate") Date fromDate,
        @Param("toDate") Date toDate,
        Pageable pageable
    );
}

