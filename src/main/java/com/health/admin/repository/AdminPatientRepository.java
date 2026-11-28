package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Patient;

@Repository
public interface AdminPatientRepository extends JpaRepository<Patient, String> {

    @Query(value = """
            SELECT DISTINCT
            PN.PARTY_ID AS partyId,
            CONCAT(PN.FIRST_NAME, ' ', IFNULL(PN.LAST_NAME, '')) AS name,
            PG.GROUP_NAME AS orgName,
            UL.USER_LOGIN_ID AS email,
            UL.PRIMARY_PHONE AS mobileNo,
            UL.MOBILE_COUNTRY_CODE AS mobileCountryCode,
            PN.GENDER AS gender,
            CASE
                WHEN PY.STATUS_ID = 'PARTY_ACTIVATED' THEN 'Activated'
                WHEN PY.STATUS_ID = 'PARTY_DISABLED' THEN 'Suspended'
                WHEN PY.STATUS_ID = 'PARTY_CANCELLED' THEN 'Deactivated'
                WHEN PY.STATUS_ID = 'PARTY_BLOCKED' THEN 'Blocked'
                ELSE 'Not Interest'
            END AS status,
            G.GEO_NAME AS country,
            DATE_FORMAT(UL.CREATED_STAMP, '%Y-%m-%d') AS createdDate
            FROM PERSON PN
            INNER JOIN PATIENT P ON P.PARTY_ID = PN.PARTY_ID
            INNER JOIN USER_LOGIN UL ON UL.PARTY_ID = PN.PARTY_ID
            INNER JOIN PARTY PY ON PY.PARTY_ID = PN.PARTY_ID
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = COALESCE(
                (SELECT pr3.PARTY_ID_FROM FROM PARTY_RELATIONSHIP pr3
                 WHERE pr3.PARTY_ID_TO = P.PARTY_ID_FROM
                 AND pr3.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER')
                 LIMIT 1),
                P.PARTY_ID_FROM
            )
            LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = PN.PARTY_ID AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE 1=1
            AND (:search IS NULL OR CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) LIKE CONCAT('%', :search, '%')
                 OR PN.PARTY_ID LIKE CONCAT('%', :search, '%')
                 OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            AND (:hospitalPartyId IS NULL OR (
                 COALESCE(PR.PARTY_ID_FROM, P.PARTY_ID_FROM) = :hospitalPartyId
                 OR COALESCE(PR.PARTY_ID_FROM, P.PARTY_ID_FROM) IN (
                    SELECT pr2.PARTY_ID_TO FROM PARTY_RELATIONSHIP pr2
                    WHERE pr2.PARTY_ID_FROM = :hospitalPartyId
                    AND pr2.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER')
                 )
            ))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:accountStatus IS NULL
                 OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                 OR (:accountStatus != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:gender IS NULL OR PN.GENDER = :gender)
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            ORDER BY createdDate DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT PN.PARTY_ID)
            FROM PERSON PN
            INNER JOIN PATIENT P ON P.PARTY_ID = PN.PARTY_ID
            INNER JOIN USER_LOGIN UL ON UL.PARTY_ID = PN.PARTY_ID
            INNER JOIN PARTY PY ON PY.PARTY_ID = PN.PARTY_ID
            LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = PN.PARTY_ID AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
            WHERE 1=1
            AND (:search IS NULL OR CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) LIKE CONCAT('%', :search, '%')
                 OR PN.PARTY_ID LIKE CONCAT('%', :search, '%')
                 OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            AND (:hospitalPartyId IS NULL OR (
                 COALESCE(PR.PARTY_ID_FROM, P.PARTY_ID_FROM) = :hospitalPartyId
                 OR COALESCE(PR.PARTY_ID_FROM, P.PARTY_ID_FROM) IN (
                    SELECT pr2.PARTY_ID_TO FROM PARTY_RELATIONSHIP pr2
                    WHERE pr2.PARTY_ID_FROM = :hospitalPartyId
                    AND pr2.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER')
                 )
            ))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:accountStatus IS NULL
                 OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                 OR (:accountStatus != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:gender IS NULL OR PN.GENDER = :gender)
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            """,
            nativeQuery = true)
    Page<Object[]> findAllPatients(
            @Param("search") String search,
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("country") String country,
            @Param("accountStatus") String accountStatus,
            @Param("gender") String gender,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            Pageable pageable);

    @Query(value = """
            SELECT DISTINCT
            PN.PARTY_ID AS partyId,
            CONCAT(PN.FIRST_NAME, ' ', IFNULL(PN.LAST_NAME, '')) AS name,
            PG.GROUP_NAME AS orgName,
            UL.USER_LOGIN_ID AS email,
            UL.PRIMARY_PHONE AS mobileNo,
            UL.MOBILE_COUNTRY_CODE AS mobileCountryCode,
            PN.GENDER AS gender,
            CASE
                WHEN PY.STATUS_ID = 'PARTY_ACTIVATED' THEN 'Activated'
                WHEN PY.STATUS_ID = 'PARTY_DISABLED' THEN 'Suspended'
                WHEN PY.STATUS_ID = 'PARTY_CANCELLED' THEN 'Deactivated'
                WHEN PY.STATUS_ID = 'PARTY_PENDING' THEN 'Reactivated'
                WHEN PY.STATUS_ID = 'PARTY_BLOCKED' THEN 'Blocked'
                ELSE 'Not Interest'
            END AS status,
            G.GEO_NAME AS country,
            DATE_FORMAT(UL.CREATED_STAMP, '%Y-%m-%d') AS createdDate
            FROM PERSON PN
            INNER JOIN PATIENT P ON P.PARTY_ID = PN.PARTY_ID
            INNER JOIN USER_LOGIN UL ON UL.PARTY_ID = PN.PARTY_ID
            INNER JOIN PARTY PY ON PY.PARTY_ID = PN.PARTY_ID
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = COALESCE(
                (SELECT pr3.PARTY_ID_FROM FROM PARTY_RELATIONSHIP pr3
                 WHERE pr3.PARTY_ID_TO = P.PARTY_ID_FROM
                 AND pr3.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER')
                 LIMIT 1),
                P.PARTY_ID_FROM
            )
            LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = PN.PARTY_ID AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE 1=1
            AND (:search IS NULL OR CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) LIKE CONCAT('%', :search, '%')
                 OR PN.PARTY_ID LIKE CONCAT('%', :search, '%')
                 OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            AND (:hospitalPartyId IS NULL OR (
                 COALESCE(PR.PARTY_ID_FROM, P.PARTY_ID_FROM) = :hospitalPartyId
                 OR COALESCE(PR.PARTY_ID_FROM, P.PARTY_ID_FROM) IN (
                    SELECT pr2.PARTY_ID_TO FROM PARTY_RELATIONSHIP pr2
                    WHERE pr2.PARTY_ID_FROM = :hospitalPartyId
                    AND pr2.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER')
                 )
            ))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:accountStatus IS NULL
                 OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                 OR (:accountStatus != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:gender IS NULL OR PN.GENDER = :gender)
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            ORDER BY createdDate DESC
            """, nativeQuery = true)
    List<Object[]> findAllPatientsForExport(
            @Param("search") String search,
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("country") String country,
            @Param("accountStatus") String accountStatus,
            @Param("gender") String gender,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate);
}
