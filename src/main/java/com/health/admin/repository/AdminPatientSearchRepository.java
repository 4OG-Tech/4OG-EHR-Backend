package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.health.admin.util.AdminUtils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AdminPatientSearchRepository {

    private final EntityManager entityManager;

    public Page<Object[]> findAllPatients(String search, String hospitalPartyId, String country,
            String accountStatus, String gender, String fromDate, String toDate, Pageable pageable) {

        // Step 1: Get paginated patient IDs only (fast — no org name joins)
        StringBuilder idSql = buildPatientIdSql(search, hospitalPartyId);
        idSql.append(" ORDER BY UL.CREATED_STAMP DESC");

        Query idQuery = entityManager.createNativeQuery(idSql.toString());
        setParameters(idQuery, search, hospitalPartyId, country, accountStatus, gender, fromDate, toDate);
        idQuery.setFirstResult((int) pageable.getOffset());
        idQuery.setMaxResults(pageable.getPageSize());

        @SuppressWarnings("unchecked")
        List<String> patientIds = idQuery.getResultList();

        if (patientIds.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }

        // Step 2: Fetch full details only for the paginated IDs
        StringBuilder detailSql = buildPatientDetailSql(patientIds.size());
        Query detailQuery = entityManager.createNativeQuery(detailSql.toString());
        for (int i = 0; i < patientIds.size(); i++) {
            detailQuery.setParameter("id" + i, patientIds.get(i));
        }

        @SuppressWarnings("unchecked")
        List<Object[]> resultList = detailQuery.getResultList();

        // Step 3: Count query (lightweight — no org name joins)
        StringBuilder countSql = buildCountSql(search, hospitalPartyId);
        Query countQuery = entityManager.createNativeQuery(countSql.toString());
        setParameters(countQuery, search, hospitalPartyId, country, accountStatus, gender, fromDate, toDate);
        long totalElements = ((Number) countQuery.getSingleResult()).longValue();

        return new PageImpl<>(resultList, pageable, totalElements);
    }

    public List<Object[]> findAllPatientsForExport(String search, String hospitalPartyId, String country,
            String accountStatus, String gender, String fromDate, String toDate) {

        StringBuilder sql = buildPatientSql(search, hospitalPartyId, false);
        sql.append(" ORDER BY createdDate DESC");

        Query query = entityManager.createNativeQuery(sql.toString());
        setParameters(query, search, hospitalPartyId, country, accountStatus, gender, fromDate, toDate);

        @SuppressWarnings("unchecked")
        List<Object[]> resultList = query.getResultList();
        return resultList;
    }

    // Fast query: get only patient IDs with filters (no org name joins)
    private StringBuilder buildPatientIdSql(String search, String hospitalPartyId) {
        StringBuilder sql = new StringBuilder();

        if (!AdminUtils.isEmpty(hospitalPartyId)) {
            sql.append("""
                WITH RECURSIVE patient_hierarchy AS (
                    SELECT PARTY_ID_TO AS PATIENT_ID
                    FROM PARTY_RELATIONSHIP
                    WHERE PARTY_ID_FROM = :hospitalPartyId
                      AND ROLE_TYPE_ID_TO = 'PATIENT'
                    UNION
                    SELECT pr.PARTY_ID_TO
                    FROM PARTY_RELATIONSHIP pr
                    INNER JOIN PARTY_RELATIONSHIP pu
                        ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO
                    WHERE pu.PARTY_ID_FROM = :hospitalPartyId
                      AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER', 'FRONT-OFFICE-USER')
                      AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
                )
            """);
        }

        sql.append("""
            SELECT PN.PARTY_ID
            FROM PERSON PN
            INNER JOIN PATIENT P ON P.PARTY_ID = PN.PARTY_ID
            INNER JOIN USER_LOGIN UL ON UL.PARTY_ID = PN.PARTY_ID
            INNER JOIN PARTY PY ON PY.PARTY_ID = PN.PARTY_ID
        """);

        if (!AdminUtils.isEmpty(hospitalPartyId)) {
            sql.append("""
                INNER JOIN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) ph
                    ON PN.PARTY_ID = ph.PATIENT_ID
            """);
        }

        sql.append(" WHERE 1=1\n");

        if (!AdminUtils.isEmpty(search)) {
            sql.append("""
                AND (PN.FIRST_NAME LIKE CONCAT('%', :search, '%')
                     OR PN.LAST_NAME LIKE CONCAT('%', :search, '%')
                     OR CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) LIKE CONCAT('%', :search, '%')
                     OR PN.PARTY_ID LIKE CONCAT('%', :search, '%')
                     OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            """);
        }

        sql.append("""
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:accountStatus IS NULL
                 OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                 OR (:accountStatus != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:gender IS NULL OR PN.GENDER = :gender)
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
        """);

        return sql;
    }

    // Detail query: fetch full data for a small set of IDs (page size, e.g. 50)
    private StringBuilder buildPatientDetailSql(int idCount) {
        StringBuilder sql = new StringBuilder();
        sql.append("""
            SELECT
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
            LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = PN.PARTY_ID AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
            LEFT JOIN PARTY_RELATIONSHIP PR3 ON PR3.PARTY_ID_TO = PR.PARTY_ID_FROM
                AND PR3.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER')
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = COALESCE(PR3.PARTY_ID_FROM, PR.PARTY_ID_FROM)
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE PN.PARTY_ID IN (
        """);

        for (int i = 0; i < idCount; i++) {
            if (i > 0) sql.append(", ");
            sql.append(":id").append(i);
        }

        sql.append(") ORDER BY UL.CREATED_STAMP DESC");
        return sql;
    }

    private StringBuilder buildPatientSql(String search, String hospitalPartyId, boolean isPaginated) {
        StringBuilder sql = new StringBuilder();

        // Use recursive CTE when hospital filter is applied (same as app product)
        if (!AdminUtils.isEmpty(hospitalPartyId)) {
            sql.append("""
                WITH RECURSIVE patient_hierarchy AS (
                    SELECT PARTY_ID_TO AS PATIENT_ID
                    FROM PARTY_RELATIONSHIP
                    WHERE PARTY_ID_FROM = :hospitalPartyId
                      AND ROLE_TYPE_ID_TO = 'PATIENT'
                    UNION
                    SELECT pr.PARTY_ID_TO
                    FROM PARTY_RELATIONSHIP pr
                    INNER JOIN PARTY_RELATIONSHIP pu
                        ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO
                    WHERE pu.PARTY_ID_FROM = :hospitalPartyId
                      AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER', 'FRONT-OFFICE-USER')
                      AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
                )
            """);
        }

        sql.append("""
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
        """);

        if (!isPaginated) {
            sql.append("            WHEN PY.STATUS_ID = 'PARTY_PENDING' THEN 'Reactivated'\n");
        }

        sql.append("""
                    WHEN PY.STATUS_ID = 'PARTY_BLOCKED' THEN 'Blocked'
                    ELSE 'Not Interest'
                END AS status,
                G.GEO_NAME AS country,
                DATE_FORMAT(UL.CREATED_STAMP, '%Y-%m-%d') AS createdDate
            FROM PERSON PN
            INNER JOIN PATIENT P ON P.PARTY_ID = PN.PARTY_ID
            INNER JOIN USER_LOGIN UL ON UL.PARTY_ID = PN.PARTY_ID
            INNER JOIN PARTY PY ON PY.PARTY_ID = PN.PARTY_ID
        """);

        // When hospital filter is applied, INNER JOIN on the CTE to get only matching patients
        if (!AdminUtils.isEmpty(hospitalPartyId)) {
            sql.append("""
                INNER JOIN (SELECT DISTINCT PATIENT_ID FROM patient_hierarchy) ph
                    ON PN.PARTY_ID = ph.PATIENT_ID
            """);
        }

        // Org name: find via PARTY_RELATIONSHIP -> creator -> creator's org
        sql.append("""
            LEFT JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = PN.PARTY_ID AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
            LEFT JOIN PARTY_RELATIONSHIP PR3 ON PR3.PARTY_ID_TO = PR.PARTY_ID_FROM
                AND PR3.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER', 'HOSPITAL-OWNER')
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = COALESCE(PR3.PARTY_ID_FROM, PR.PARTY_ID_FROM)
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE 1=1
        """);

        // Search filter
        if (!AdminUtils.isEmpty(search)) {
            sql.append("""
                AND (PN.FIRST_NAME LIKE CONCAT('%', :search, '%')
                     OR PN.LAST_NAME LIKE CONCAT('%', :search, '%')
                     OR CONCAT(PN.FIRST_NAME, ' ', PN.LAST_NAME) LIKE CONCAT('%', :search, '%')
                     OR PN.PARTY_ID LIKE CONCAT('%', :search, '%')
                     OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            """);
        }

        // Remaining filters use IS NULL pattern for optional params
        sql.append("""
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:accountStatus IS NULL
                 OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                 OR (:accountStatus != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:gender IS NULL OR PN.GENDER = :gender)
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
        """);

        return sql;
    }

    private StringBuilder buildCountSql(String search, String hospitalPartyId) {
        // Reuse the ID query and wrap it with COUNT
        StringBuilder idSql = buildPatientIdSql(search, hospitalPartyId);
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) FROM (");
        sql.append(idSql);
        sql.append(") AS patient_count");
        return sql;
    }

    private void setParameters(Query query, String search, String hospitalPartyId, String country,
            String accountStatus, String gender, String fromDate, String toDate) {

        if (!AdminUtils.isEmpty(hospitalPartyId)) {
            query.setParameter("hospitalPartyId", hospitalPartyId);
        }
        if (!AdminUtils.isEmpty(search)) {
            query.setParameter("search", search);
        }
        query.setParameter("country", country);
        query.setParameter("accountStatus", accountStatus);
        query.setParameter("gender", gender);
        query.setParameter("fromDate", fromDate);
        query.setParameter("toDate", toDate);
    }
}
