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
public interface HospitalListRepository extends JpaRepository<Party, String> {

    @Query(value = """
            SELECT DISTINCT
                PY.PARTY_ID,
                PG.GROUP_NAME,
                P.FIRST_NAME,
                P.MIDDLE_NAME,
                P.LAST_NAME,
                UL.USER_LOGIN_ID,
                G.GEO_NAME,
                DATE_FORMAT(UL.CREATED_STAMP, '%Y-%m-%d') As createdDate,
                PY.STATUS_ID,
                PS.SUBSCRIPTION_STATUS,
                PFP.FEATURE_ID,
                UL.CREATED_STAMP
            FROM PARTY PY
            JOIN PARTY_GROUP PG ON PY.PARTY_ID = PG.PARTY_ID
            JOIN USER_LOGIN UL ON PY.PARTY_ID = UL.PARTY_ID
            JOIN PARTY_ROLE PR ON PY.PARTY_ID = PR.PARTY_ID
            JOIN PARTY_FEATURE_PRICE PFP ON PY.PARTY_ID = PFP.PARTY_ID_TO
            JOIN PARTY_SUBSCRIPTION_PLAN PS ON PY.PARTY_ID = PS.PARTY_ID
            JOIN PERSON P ON PY.PARTY_ID = P.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE PR.ROLE_TYPE_ID IN ('HOSPITAL','HOSPITAL-OWNER')
            AND (
                (
                    COALESCE(:subscriptionStatus, '') = 'notactive'
                    AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'NOTINTEREST')
                    AND PY.STATUS_ID IS NULL
                )
                OR (
                    COALESCE(:subscriptionStatus, '') = 'removed'
                    AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'PARTY_CANCELLED')
                    AND PY.STATUS_ID = 'PARTY_CANCELLED'
                )
                OR (
                    NOT (COALESCE(:subscriptionStatus, '') = 'notactive' AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'NOTINTEREST'))
                    AND NOT (COALESCE(:subscriptionStatus, '') = 'removed' AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'PARTY_CANCELLED'))
                    AND (
                        COALESCE(:accountStatus, '') = ''
                        OR (COALESCE(:accountStatus, '') = 'NOTINTEREST' AND PY.STATUS_ID IS NULL)
                        OR (COALESCE(:accountStatus, '') != '' AND COALESCE(:accountStatus, '') != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus)
                    )
                    AND (
                        COALESCE(:subscriptionStatus, '') = ''
                        OR PS.SUBSCRIPTION_STATUS = :subscriptionStatus
                    )
                )
            )
            AND (
                PY.PARTY_ID LIKE :search
                OR COALESCE(PG.GROUP_NAME, '') LIKE :search
                OR COALESCE(UL.USER_LOGIN_ID, '') LIKE :search
            )
            AND (COALESCE(:hospitalPartyId, '') = '' OR PY.PARTY_ID = :hospitalPartyId)
            AND (COALESCE(:country, '') = '' OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (COALESCE(:planStatus, '') = '' OR PFP.FEATURE_ID = :planStatus)
            AND (COALESCE(:fromDate, '') = '' OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (COALESCE(:thruDate, '') = '' OR UL.CREATED_STAMP <= CONCAT(:thruDate, ' 23:59:59'))
            ORDER BY UL.CREATED_STAMP DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT PY.PARTY_ID)
            FROM PARTY PY
            JOIN PARTY_GROUP PG ON PY.PARTY_ID = PG.PARTY_ID
            JOIN USER_LOGIN UL ON PY.PARTY_ID = UL.PARTY_ID
            JOIN PARTY_ROLE PR ON PY.PARTY_ID = PR.PARTY_ID
            JOIN PARTY_FEATURE_PRICE PFP ON PY.PARTY_ID = PFP.PARTY_ID_TO
            JOIN PARTY_SUBSCRIPTION_PLAN PS ON PY.PARTY_ID = PS.PARTY_ID
            JOIN PERSON P ON PY.PARTY_ID = P.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE PR.ROLE_TYPE_ID IN ('HOSPITAL','HOSPITAL-OWNER')
            AND (
                PY.PARTY_ID LIKE :search
                OR COALESCE(PG.GROUP_NAME, '') LIKE :search
                OR COALESCE(UL.USER_LOGIN_ID, '') LIKE :search
            )
            AND (
                (
                    COALESCE(:subscriptionStatus, '') = 'notactive'
                    AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'NOTINTEREST')
                    AND PY.STATUS_ID IS NULL
                )
                OR (
                    COALESCE(:subscriptionStatus, '') = 'removed'
                    AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'PARTY_CANCELLED')
                    AND PY.STATUS_ID = 'PARTY_CANCELLED'
                )
                OR (
                    NOT (COALESCE(:subscriptionStatus, '') = 'notactive' AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'NOTINTEREST'))
                    AND NOT (COALESCE(:subscriptionStatus, '') = 'removed' AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'PARTY_CANCELLED'))
                    AND (
                        COALESCE(:accountStatus, '') = ''
                        OR (COALESCE(:accountStatus, '') = 'NOTINTEREST' AND PY.STATUS_ID IS NULL)
                        OR (COALESCE(:accountStatus, '') != '' AND COALESCE(:accountStatus, '') != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus)
                    )
                    AND (
                        COALESCE(:subscriptionStatus, '') = ''
                        OR PS.SUBSCRIPTION_STATUS = :subscriptionStatus
                    )
                )
            )
            AND (COALESCE(:hospitalPartyId, '') = '' OR PY.PARTY_ID = :hospitalPartyId)
            AND (COALESCE(:country, '') = '' OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (COALESCE(:planStatus, '') = '' OR PFP.FEATURE_ID = :planStatus)
            AND (COALESCE(:fromDate, '') = '' OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (COALESCE(:thruDate, '') = '' OR UL.CREATED_STAMP <= CONCAT(:thruDate, ' 23:59:59'))
            """,
            nativeQuery = true)
    Page<Object[]> findAllHospitals(
            @Param("search") String search,
            @Param("fromDate") String fromDate,
            @Param("thruDate") String thruDate,
            @Param("country") String country,
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("accountStatus") String accountStatus,
            @Param("subscriptionStatus") String subscriptionStatus,
            @Param("planStatus") String planStatus,
            Pageable pageable);
    
    @Query(value = "SELECT GEO_NAME FROM GEO WHERE GEO_ID = :countryCode", nativeQuery = true)
    String getCountryName(@Param("countryCode") String countryCode);
    
    @Query(value = "SELECT LAST_UPDATED_STAMP FROM PARTY WHERE STATUS_ID = 'PARTY_CANCELLED' AND PARTY_ID = :partyId", nativeQuery = true)
    List<Object[]> findDeactivateUser(@Param("partyId") String partyId);
    
    @Query(value = "SELECT V.FROM_DATE FROM VISIT V WHERE PARTY_ID = :partyId ORDER BY FROM_DATE DESC LIMIT 1", nativeQuery = true)
    List<Object[]> findLastVisit(@Param("partyId") String partyId);
    
    @Query(value = "SELECT V.FROM_DATE, V.THRU_DATE FROM VISIT V WHERE PARTY_ID = :partyId ORDER BY FROM_DATE DESC LIMIT 5", nativeQuery = true)
    List<Object[]> findVisitTimes(@Param("partyId") String partyId);
    
    @Query(value = "SELECT H.GEO_LOCATION, H.USER_AGENT, H.REFERED, H.REFERENCE FROM HEALTH_ACCOUNT_TRACK H WHERE H.PARTY_ID = :partyId", nativeQuery = true)
    List<Object[]> findSource(@Param("partyId") String partyId);
    
    @Query(value = "SELECT PS.SUBSCRIPTION_STATUS, PFP.FEATURE_ID FROM PARTY_SUBSCRIPTION_PLAN PS JOIN PARTY_FEATURE_PRICE PFP ON PFP.PARTY_ID_TO = PS.PARTY_ID WHERE PS.PARTY_ID = :partyId", nativeQuery = true)
    List<Object[]> findSubscriptionService(@Param("partyId") String partyId);
    
    @Query(value = "SELECT U.USER_LOGIN_ID, U.PRIMARY_PHONE, U.MOBILE_COUNTRY_CODE, P.FIRST_NAME, P.LAST_NAME, P.TEXT_NOTIFICATIONS, P.EMAIL_NOTIFICATIONS, P.PARTY_ID, PY.STATUS_ID, U.CREATED_STAMP, PG.GROUP_NAME FROM USER_LOGIN U JOIN PERSON P ON P.PARTY_ID = U.PARTY_ID JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID JOIN PARTY_GROUP PG ON P.PARTY_ID = PG.PARTY_ID WHERE P.PARTY_ID = :partyId", nativeQuery = true)
    List<Object[]> findHospitalDetails(@Param("partyId") String partyId);
    
    @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP WHERE ROLE_TYPE_ID_TO = 'DOCTOR' AND PARTY_ID_FROM = :partyId", nativeQuery = true)
    Long countDoctors(@Param("partyId") String partyId);
    
    @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP WHERE ROLE_TYPE_ID_TO IN ('HOSPITAL-USER', 'HOSPITAL-ADMIN', 'FRONT-OFFICE-USER', 'LAB-USER', 'PHARMACY-USER') AND PARTY_ID_FROM = :partyId", nativeQuery = true)
    Long countHospitalUsers(@Param("partyId") String partyId);
    
    @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP WHERE ROLE_TYPE_ID_TO = 'PATIENT' AND PARTY_ID_FROM = :partyId", nativeQuery = true)
    Long countPatients(@Param("partyId") String partyId);
    
    @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP PR JOIN PARTY PY ON PY.PARTY_ID = PR.PARTY_ID_TO WHERE ROLE_TYPE_ID_TO = 'DOCTOR' AND PY.STATUS_ID IN ('PARTY_ACTIVATED', 'PARTY_DISABLED') AND PARTY_ID_FROM = :partyId", nativeQuery = true)
    Long countActiveDoctors(@Param("partyId") String partyId);
    
    @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP PR JOIN PARTY PY ON PY.PARTY_ID = PR.PARTY_ID_TO WHERE ROLE_TYPE_ID_TO = 'DOCTOR' AND (PY.STATUS_ID NOT IN ('PARTY_ACTIVATED', 'PARTY_DISABLED') OR PY.STATUS_ID IS NULL) AND PARTY_ID_FROM = :partyId", nativeQuery = true)
    Long countDeactivatedDoctors(@Param("partyId") String partyId);
    
    @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP PR JOIN PARTY PY ON PY.PARTY_ID = PR.PARTY_ID_TO WHERE ROLE_TYPE_ID_TO IN ('HOSPITAL-USER', 'HOSPITAL-ADMIN', 'FRONT-OFFICE-USER', 'LAB-USER', 'PHARMACY-USER') AND PY.STATUS_ID IN ('PARTY_ACTIVATED', 'PARTY_DISABLED') AND PARTY_ID_FROM = :partyId", nativeQuery = true)
    Long countActiveUsers(@Param("partyId") String partyId);
    
    @Query(value = "SELECT COUNT(*) FROM PARTY_RELATIONSHIP PR JOIN PARTY PY ON PY.PARTY_ID = PR.PARTY_ID_TO WHERE ROLE_TYPE_ID_TO IN ('HOSPITAL-USER', 'HOSPITAL-ADMIN', 'FRONT-OFFICE-USER', 'LAB-USER', 'PHARMACY-USER') AND (PY.STATUS_ID NOT IN ('PARTY_ACTIVATED', 'PARTY_DISABLED') OR PY.STATUS_ID IS NULL) AND PARTY_ID_FROM = :partyId", nativeQuery = true)
    Long countDeactivatedUsers(@Param("partyId") String partyId);
    
    // For Deactivate/Block: find active related users (not already disabled)
    @Query(value = "SELECT PR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PR JOIN PARTY P ON P.PARTY_ID = PR.PARTY_ID_TO WHERE PR.PARTY_ID_FROM = :partyId AND PR.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-USER', 'HOSPITAL-ADMIN') AND (P.STATUS_ID NOT IN ('PARTY_DISABLED') OR P.STATUS_ID IS NULL)", nativeQuery = true)
    List<String> findRelatedPartyIdsForDeactivate(@Param("partyId") String partyId);

    // For Activate: find cancelled/blocked related users
    @Query(value = "SELECT PR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PR JOIN PARTY P ON P.PARTY_ID = PR.PARTY_ID_TO WHERE PR.PARTY_ID_FROM = :partyId AND PR.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-USER', 'HOSPITAL-ADMIN') AND P.STATUS_ID IN ('PARTY_CANCELLED', 'PARTY_BLOCKED')", nativeQuery = true)
    List<String> findRelatedPartyIdsForActivate(@Param("partyId") String partyId);

    @Query(value = """
            SELECT DISTINCT
                PY.PARTY_ID,
                PG.GROUP_NAME,
                P.FIRST_NAME,
                P.MIDDLE_NAME,
                P.LAST_NAME,
                UL.USER_LOGIN_ID,
                UL.PRIMARY_PHONE,
                G.GEO_NAME as COUNTRY_NAME,
                UL.MOBILE_COUNTRY_CODE,
                DATE_FORMAT(UL.CREATED_STAMP, '%Y-%m-%d %H:%i:%s') As CREATED_DATE,
                PY.STATUS_ID,
                PS.SUBSCRIPTION_STATUS,
                PFP.FEATURE_ID,
                UL.CREATED_STAMP
            FROM PARTY PY
            JOIN PARTY_GROUP PG ON PY.PARTY_ID = PG.PARTY_ID
            JOIN USER_LOGIN UL ON PY.PARTY_ID = UL.PARTY_ID
            JOIN PARTY_ROLE PR ON PY.PARTY_ID = PR.PARTY_ID
            JOIN PARTY_FEATURE_PRICE PFP ON PY.PARTY_ID = PFP.PARTY_ID_TO
            JOIN PARTY_SUBSCRIPTION_PLAN PS ON PY.PARTY_ID = PS.PARTY_ID
            JOIN PERSON P ON PY.PARTY_ID = P.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE PR.ROLE_TYPE_ID IN ('HOSPITAL','HOSPITAL-OWNER')
            AND (
                (
                    COALESCE(:subscriptionStatus, '') = 'notactive'
                    AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'NOTINTEREST')
                    AND PY.STATUS_ID IS NULL
                )
                OR (
                    COALESCE(:subscriptionStatus, '') = 'removed'
                    AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'PARTY_CANCELLED')
                    AND PY.STATUS_ID = 'PARTY_CANCELLED'
                )
                OR (
                    NOT (COALESCE(:subscriptionStatus, '') = 'notactive' AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'NOTINTEREST'))
                    AND NOT (COALESCE(:subscriptionStatus, '') = 'removed' AND (COALESCE(:accountStatus, '') = '' OR COALESCE(:accountStatus, '') = 'PARTY_CANCELLED'))
                    AND (
                        COALESCE(:accountStatus, '') = ''
                        OR (COALESCE(:accountStatus, '') = 'NOTINTEREST' AND PY.STATUS_ID IS NULL)
                        OR (COALESCE(:accountStatus, '') != '' AND COALESCE(:accountStatus, '') != 'NOTINTEREST' AND PY.STATUS_ID = :accountStatus)
                    )
                    AND (
                        COALESCE(:subscriptionStatus, '') = ''
                        OR PS.SUBSCRIPTION_STATUS = :subscriptionStatus
                    )
                )
            )
            AND (
                PY.PARTY_ID LIKE :search
                OR COALESCE(PG.GROUP_NAME, '') LIKE :search
                OR COALESCE(UL.USER_LOGIN_ID, '') LIKE :search
            )
            AND (COALESCE(:hospitalPartyId, '') = '' OR PY.PARTY_ID = :hospitalPartyId)
            AND (COALESCE(:country, '') = '' OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (COALESCE(:planStatus, '') = '' OR PFP.FEATURE_ID = :planStatus)
            AND (COALESCE(:fromDate, '') = '' OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (COALESCE(:thruDate, '') = '' OR UL.CREATED_STAMP <= CONCAT(:thruDate, ' 23:59:59'))
            ORDER BY UL.CREATED_STAMP DESC
            """,
            nativeQuery = true)
    List<Object[]> downloadAllHospitals(
            @Param("search") String search,
            @Param("fromDate") String fromDate,
            @Param("thruDate") String thruDate,
            @Param("country") String country,
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("accountStatus") String accountStatus,
            @Param("subscriptionStatus") String subscriptionStatus,
            @Param("planStatus") String planStatus);
}