package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Party;

@Repository
public interface AdminUserQueryRepository extends JpaRepository<Party, String> {

    @Query(value = """
            SELECT DISTINCT
            PY.PARTY_ID AS partyId,
            CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS name,
            COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID) AS email,
            UL.CREATED_STAMP AS createdOn,
            CASE
                WHEN PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING' THEN 'NOTINTEREST'
                ELSE PY.STATUS_ID
            END AS statusId,
            G.GEO_NAME AS country
            FROM PARTY PY
            JOIN PARTY_RELATIONSHIP PRP ON PY.PARTY_ID = PRP.PARTY_ID_TO
            LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = PY.PARTY_ID
            LEFT JOIN PERSON P ON P.PARTY_ID = PY.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.PARTY_ID = PY.PARTY_ID
            WHERE PRP.ROLE_TYPE_ID_TO NOT IN ('PATIENT', 'HOSPITAL-OWNER', 'HOSPITAL')
            AND PY.PARTY_ID REGEXP '^[0-9]+$'
            AND (:accountStatus IS NULL
                OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING'))
                OR (:accountStatus <> 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:hospitalPartyId IS NULL OR PRP.PARTY_ID_FROM = :hospitalPartyId)
            AND (:doctorPartyId IS NULL OR PRP.PARTY_ID_TO = :doctorPartyId)
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:gender IS NULL OR P.GENDER = :gender)
            AND (:search IS NULL OR P.FIRST_NAME LIKE CONCAT('%', :search, '%') OR P.LAST_NAME LIKE CONCAT('%', :search, '%') OR CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%') OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%') OR AUL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            ORDER BY UL.CREATED_STAMP DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT PY.PARTY_ID)
            FROM PARTY PY
            JOIN PARTY_RELATIONSHIP PRP ON PY.PARTY_ID = PRP.PARTY_ID_TO
            WHERE PRP.ROLE_TYPE_ID_TO NOT IN ('PATIENT', 'HOSPITAL-OWNER', 'HOSPITAL')
            AND PY.PARTY_ID REGEXP '^[0-9]+$'
            AND (:accountStatus IS NULL
                OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING'))
                OR (:accountStatus <> 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:hospitalPartyId IS NULL OR PRP.PARTY_ID_FROM = :hospitalPartyId)
            AND (:doctorPartyId IS NULL OR PRP.PARTY_ID_TO = :doctorPartyId)
            AND (:fromDate IS NULL OR EXISTS (SELECT 1 FROM USER_LOGIN UL WHERE UL.PARTY_ID = PY.PARTY_ID AND UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00')))
            AND (:toDate IS NULL OR EXISTS (SELECT 1 FROM USER_LOGIN UL WHERE UL.PARTY_ID = PY.PARTY_ID AND UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59')))
            AND (:country IS NULL OR EXISTS (SELECT 1 FROM USER_LOGIN UL WHERE UL.PARTY_ID = PY.PARTY_ID AND UL.MOBILE_COUNTRY_CODE = :country))
            AND (:gender IS NULL OR EXISTS (SELECT 1 FROM PERSON P WHERE P.PARTY_ID = PY.PARTY_ID AND P.GENDER = :gender))
            AND (:search IS NULL OR EXISTS (SELECT 1 FROM PERSON P LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = P.PARTY_ID LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.PARTY_ID = P.PARTY_ID WHERE P.PARTY_ID = PY.PARTY_ID
            AND (P.FIRST_NAME LIKE CONCAT('%', :search, '%') OR P.LAST_NAME LIKE CONCAT('%', :search, '%') OR CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%') OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%') OR AUL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))))
            """,
            nativeQuery = true)
    Page<Object[]> findAllUsers(
            @Param("accountStatus") String accountStatus,
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("doctorPartyId") String doctorPartyId,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("country") String country,
            @Param("gender") String gender,
            @Param("search") String search,
            Pageable pageable);

//    @Query(value = """
//            SELECT DISTINCT
//            PY.PARTY_ID AS partyId,
//            CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS name,
//            UL.USER_LOGIN_ID AS email,
//            UL.CREATED_STAMP AS createdOn,
//            PY.STATUS_ID AS statusId,
//            G.GEO_NAME AS country
//            FROM USER_LOGIN UL
//            JOIN PARTY PY ON PY.PARTY_ID = UL.PARTY_ID
//            JOIN PERSON P ON P.PARTY_ID = PY.PARTY_ID
//            JOIN E_PRESCRIBING EP ON EP.PARTY_ID = PY.PARTY_ID
//            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
//            WHERE (:hospitalPartyId IS NULL OR EP.PARTY_ID_FROM = :hospitalPartyId)
//            AND (:doctorPartyId IS NULL OR EP.PARTY_ID = :doctorPartyId)
//            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
//            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
//            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
//            AND (:gender IS NULL OR P.GENDER = :gender)
//            AND (:search IS NULL OR CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%') OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
//            ORDER BY UL.CREATED_STAMP DESC
//            """,
//            countQuery = """
//            SELECT COUNT(DISTINCT PY.PARTY_ID)
//            FROM USER_LOGIN UL
//            JOIN PARTY PY ON PY.PARTY_ID = UL.PARTY_ID
//            JOIN E_PRESCRIBING EP ON EP.PARTY_ID = PY.PARTY_ID
//            WHERE (:hospitalPartyId IS NULL OR EP.PARTY_ID_FROM = :hospitalPartyId)
//            AND (:doctorPartyId IS NULL OR EP.PARTY_ID = :doctorPartyId)
//            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
//            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
//            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
//            AND (:gender IS NULL OR EXISTS (SELECT 1 FROM PERSON P WHERE P.PARTY_ID = PY.PARTY_ID AND P.GENDER = :gender))
//            AND (:search IS NULL OR EXISTS (SELECT 1 FROM PERSON P WHERE P.PARTY_ID = PY.PARTY_ID AND (CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%') OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))))
//            """,
//            nativeQuery = true)
//    Page<Object[]> findAllEprescriptionUsers(
//            @Param("hospitalPartyId") String hospitalPartyId,
//            @Param("doctorPartyId") String doctorPartyId,
//            @Param("fromDate") String fromDate,
//            @Param("toDate") String toDate,
//            @Param("country") String country,
//            @Param("gender") String gender,
//            @Param("search") String search,
//            Pageable pageable);

    @Query(value = """
            SELECT DISTINCT
            PY.PARTY_ID AS partyId,
            CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS name,
            COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID) AS email,
            UL.CREATED_STAMP AS createdOn,
            CASE
                WHEN PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING' THEN 'NOTINTEREST'
                ELSE PY.STATUS_ID
            END AS statusId,
            G.GEO_NAME AS country
            FROM PARTY PY
            JOIN PARTY_RELATIONSHIP PRP ON PY.PARTY_ID = PRP.PARTY_ID_TO
            LEFT JOIN USER_LOGIN UL ON UL.PARTY_ID = PY.PARTY_ID
            LEFT JOIN PERSON P ON P.PARTY_ID = PY.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.PARTY_ID = PY.PARTY_ID
            WHERE PRP.ROLE_TYPE_ID_TO NOT IN ('PATIENT', 'HOSPITAL-OWNER', 'HOSPITAL')
            AND PY.PARTY_ID REGEXP '^[0-9]+$'
            AND (:accountStatus IS NULL
                OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING'))
                OR (:accountStatus <> 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus))
            AND (:hospitalPartyId IS NULL OR PRP.PARTY_ID_FROM = :hospitalPartyId)
            AND (:doctorPartyId IS NULL OR PRP.PARTY_ID_TO = :doctorPartyId)
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:gender IS NULL OR P.GENDER = :gender)
            AND (:search IS NULL OR P.FIRST_NAME LIKE CONCAT('%', :search, '%') OR P.LAST_NAME LIKE CONCAT('%', :search, '%') OR CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) LIKE CONCAT('%', :search, '%') OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%') OR AUL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            ORDER BY UL.CREATED_STAMP DESC
            """, nativeQuery = true)
    List<Object[]> findAllUsersForExport(
            @Param("accountStatus") String accountStatus,
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("doctorPartyId") String doctorPartyId,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            @Param("country") String country,
            @Param("gender") String gender,
            @Param("search") String search);

    @Query(value = """
            SELECT
            UL.USER_LOGIN_ID,
            UL.PRIMARY_PHONE,
            UL.MOBILE_COUNTRY_CODE,
            P.FIRST_NAME,
            P.LAST_NAME,
            P.TEXT_NOTIFICATIONS,
            P.EMAIL_NOTIFICATIONS,
            CASE
                WHEN PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING' THEN 'NOTINTEREST'
                ELSE PY.STATUS_ID
            END AS statusId,
            UL.CREATED_STAMP,
            G.GEO_NAME AS country,
            UL.CURRENT_PASSWORD
            FROM USER_LOGIN UL
            JOIN PERSON P ON P.PARTY_ID = UL.PARTY_ID
            JOIN PARTY PY ON PY.PARTY_ID = P.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE P.PARTY_ID = :partyId
            LIMIT 1
            """, nativeQuery = true)
    Object[] findUserPersonalInfo(@Param("partyId") String partyId);

    @Query(value = """
            SELECT
            PR.PARTY_ID_FROM,
            UL.USER_LOGIN_ID,
            UL.PRIMARY_PHONE,
            PY.STATUS_ID
            FROM PARTY_RELATIONSHIP PR
            JOIN USER_LOGIN UL ON PR.PARTY_ID_FROM = UL.PARTY_ID
            JOIN PARTY PY ON PY.PARTY_ID = PR.PARTY_ID_FROM
            WHERE PR.PARTY_ID_TO = :partyId
            LIMIT 1
            """, nativeQuery = true)
    Object[] findUserRelation(@Param("partyId") String partyId);

    @Query(value = """
            SELECT V.FROM_DATE, V.THRU_DATE
            FROM VISIT V
            WHERE V.PARTY_ID = :partyId
            ORDER BY V.FROM_DATE DESC
            LIMIT 5
            """, nativeQuery = true)
    List<Object[]> findUserRecentVisits(@Param("partyId") String partyId);

    @Query(value = """
            SELECT ACCOUNT_SOURCE, USER_AGENT
            FROM HEALTH_ACCOUNT_TRACK
            WHERE PARTY_ID = :partyId
            LIMIT 1
            """, nativeQuery = true)
    Object[] findUserAccountTrack(@Param("partyId") String partyId);

    @Query(value = """
            SELECT VENDOR, E_PRESCRIBING_STATUS
            FROM E_PRESCRIBING_FORM
            WHERE PARTY_ID = :partyId
            LIMIT 1
            """, nativeQuery = true)
    Object[] findUserEprescribing(@Param("partyId") String partyId);
}
