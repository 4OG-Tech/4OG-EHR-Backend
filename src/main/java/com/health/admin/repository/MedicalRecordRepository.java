package com.health.admin.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareVisit;

@Repository
public interface MedicalRecordRepository extends JpaRepository<HealthCareVisit, String> {

    @Query(value = """
            SELECT
                HV.HEALTH_CARE_VISIT_ID,
                HS.STATUS_ID,
                HV.FROM_DATE,
                HV.THRU_DATE,
                U.USER_LOGIN_ID,
                HV.DOCTOR_PARTY_ID AS DOCTOR_ID,
                PN.FIRST_NAME,
                PN.LAST_NAME,
                DU.USER_LOGIN_ID AS DOCTOR_EMAIL
            FROM HEALTH_CARE_VISIT HV
            JOIN HEALTH_CARE_VISIT_STATUS HS ON HV.HEALTH_CARE_VISIT_ID = HS.HEALTH_CARE_VISIT_ID
            JOIN USER_LOGIN U ON HV.PARTY_ID = U.PARTY_ID
            JOIN PERSON PN ON HV.PARTY_ID = PN.PARTY_ID
            LEFT JOIN USER_LOGIN DU ON HV.DOCTOR_PARTY_ID = DU.PARTY_ID
            WHERE 1=1
            AND (:fromDate IS NULL OR HV.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:thruDate IS NULL OR HV.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
            AND (:modifiedFromDate IS NULL OR HV.THRU_DATE >= CONCAT(:modifiedFromDate, ' 00:00:00'))
            AND (:modifiedThruDate IS NULL OR HV.THRU_DATE <= CONCAT(:modifiedThruDate, ' 23:59:59'))
            AND (:doctorPartyId IS NULL OR HV.DOCTOR_PARTY_ID = :doctorPartyId)
            AND (:patientPartyId IS NULL OR HV.PARTY_ID = :patientPartyId)
            AND (:statusId IS NULL OR EXISTS (
                SELECT 1 FROM HEALTH_CARE_VISIT_STATUS HCVS
                WHERE HV.HEALTH_CARE_VISIT_ID = HCVS.HEALTH_CARE_VISIT_ID
                AND HCVS.STATUS_ID = :statusId
            ))
            AND (:country IS NULL OR HV.PARTY_ID IN (
                SELECT PRR.PARTY_ID_TO
                FROM PARTY_RELATIONSHIP PRR
                JOIN PARTY_ROLE PR ON PRR.PARTY_ID_FROM = PR.PARTY_ID
                JOIN USER_LOGIN UU ON PR.PARTY_ID = UU.PARTY_ID
                WHERE PR.ROLE_TYPE_ID = 'HOSPITAL'
                AND UU.MOBILE_COUNTRY_CODE = :country
                AND PRR.ROLE_TYPE_ID_TO = 'PATIENT'
            ))
            ORDER BY HV.LAST_UPDATED_STAMP DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM HEALTH_CARE_VISIT HV
            JOIN HEALTH_CARE_VISIT_STATUS HS ON HV.HEALTH_CARE_VISIT_ID = HS.HEALTH_CARE_VISIT_ID
            WHERE 1=1
            AND (:fromDate IS NULL OR HV.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:thruDate IS NULL OR HV.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
            AND (:modifiedFromDate IS NULL OR HV.THRU_DATE >= CONCAT(:modifiedFromDate, ' 00:00:00'))
            AND (:modifiedThruDate IS NULL OR HV.THRU_DATE <= CONCAT(:modifiedThruDate, ' 23:59:59'))
            AND (:doctorPartyId IS NULL OR HV.DOCTOR_PARTY_ID = :doctorPartyId)
            AND (:patientPartyId IS NULL OR HV.PARTY_ID = :patientPartyId)
            AND (:statusId IS NULL OR EXISTS (
                SELECT 1 FROM HEALTH_CARE_VISIT_STATUS HCVS
                WHERE HV.HEALTH_CARE_VISIT_ID = HCVS.HEALTH_CARE_VISIT_ID
                AND HCVS.STATUS_ID = :statusId
            ))
            AND (:country IS NULL OR HV.PARTY_ID IN (
                SELECT PRR.PARTY_ID_TO
                FROM PARTY_RELATIONSHIP PRR
                JOIN PARTY_ROLE PR ON PRR.PARTY_ID_FROM = PR.PARTY_ID
                JOIN USER_LOGIN UU ON PR.PARTY_ID = UU.PARTY_ID
                WHERE PR.ROLE_TYPE_ID = 'HOSPITAL'
                AND UU.MOBILE_COUNTRY_CODE = :country
                AND PRR.ROLE_TYPE_ID_TO = 'PATIENT'
            ))
            """,
            nativeQuery = true)
    Page<Object[]> findAllMedicalRecords(
            @Param("fromDate") String fromDate,
            @Param("thruDate") String thruDate,
            @Param("modifiedFromDate") String modifiedFromDate,
            @Param("modifiedThruDate") String modifiedThruDate,
            @Param("doctorPartyId") String doctorPartyId,
            @Param("patientPartyId") String patientPartyId,
            @Param("statusId") String statusId,
            @Param("country") String country,
            Pageable pageable);

    @Query(value = "SELECT USER_LOGIN_ID AS DOCTOR_EMAIL FROM USER_LOGIN WHERE PARTY_ID = :partyId", nativeQuery = true)
    List<Object[]> findDoctorEmailByPartyId(@Param("partyId") String partyId);
}
