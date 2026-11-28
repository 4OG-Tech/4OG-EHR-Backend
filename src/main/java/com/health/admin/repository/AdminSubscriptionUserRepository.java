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
public interface AdminSubscriptionUserRepository extends JpaRepository<Party, String> {

    @Query(value = """
            SELECT
            P.PARTY_ID AS partyId,
            UL.USER_LOGIN_ID AS email,
            DATE_FORMAT(LV.LAST_VISIT, '%Y-%m-%d') AS lastVisit,
            PY.CREATED_DATE,
            G.GEO_NAME AS country,
            PSP.SUBSCRIPTION_STATUS AS subscriptionStatus,
            PFP.FEATURE_ID AS featureId,
            CASE
                WHEN PY.STATUS_ID = 'PARTY_PENDING' AND PY.REACTIVATED_USER = 'Y' THEN 'PARTY_ACTIVATED'
                WHEN PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING' THEN 'NOTINTEREST'
                ELSE PY.STATUS_ID
            END AS statusId,
            COALESCE(PRL.ROLE_TYPE_ID, PR.ROLE_TYPE_ID_TO) AS roleTypeIdTo
            FROM PERSON P
            INNER JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
            INNER JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
            INNER JOIN PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
            INNER JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PR.PARTY_ID_FROM
            INNER JOIN PARTY_FEATURE_PRICE PFP ON PFP.PARTY_ID_FROM = PR.PARTY_ID_FROM AND PFP.PARTY_ID_TO = PR.PARTY_ID_FROM
            LEFT JOIN (SELECT PARTY_ID, MAX(FROM_DATE) AS LAST_VISIT FROM VISIT GROUP BY PARTY_ID) LV ON LV.PARTY_ID = P.PARTY_ID
            LEFT JOIN (SELECT PRL2.PARTY_ID, 'HOSPITAL-OWNER' AS ROLE_TYPE_ID FROM PARTY_ROLE PRL2 WHERE PRL2.ROLE_TYPE_ID = 'HOSPITAL') PRL ON PRL.PARTY_ID = P.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE
            (:partyId IS NULL OR PR.PARTY_ID_FROM = :partyId)
            AND (:search IS NULL OR P.PARTY_ID = :search OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:plan IS NULL OR PFP.FEATURE_ID = :plan)
            AND (:subscriptionStatus IS NULL OR PSP.SUBSCRIPTION_STATUS = :subscriptionStatus)
            AND (:accountStatus IS NULL
                OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                OR (:accountStatus = 'PARTY_ACTIVATED' AND (PY.STATUS_ID = 'PARTY_ACTIVATED' OR (PY.STATUS_ID = 'PARTY_PENDING' AND PY.REACTIVATED_USER = 'Y')))
                OR (:accountStatus NOT IN ('NOTINTEREST', 'PARTY_ACTIVATED') AND PY.STATUS_ID = :accountStatus))
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND PR.ROLE_TYPE_ID_TO NOT IN ('PHARMACY-USER', 'LAB-USER', 'FRONT-OFFICE-USER', 'PATIENT')
            AND PR.PARTY_ID_FROM NOT IN (3230936, 3350644, 3555535, 3348214, 3227419, 3631478, 3599780, 3469497)
            GROUP BY P.PARTY_ID, UL.USER_LOGIN_ID, LV.LAST_VISIT, PY.CREATED_DATE, G.GEO_NAME, PSP.SUBSCRIPTION_STATUS, PFP.FEATURE_ID, PY.STATUS_ID, PY.REACTIVATED_USER, PR.ROLE_TYPE_ID_TO, PRL.ROLE_TYPE_ID
            ORDER BY
            PY.CREATED_DATE DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT P.PARTY_ID)
            FROM PERSON P
            INNER JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
            INNER JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
            INNER JOIN PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
            INNER JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PR.PARTY_ID_FROM
            INNER JOIN PARTY_FEATURE_PRICE PFP ON PFP.PARTY_ID_FROM = PR.PARTY_ID_FROM AND PFP.PARTY_ID_TO = PR.PARTY_ID_FROM
            WHERE
            (:partyId IS NULL OR PR.PARTY_ID_FROM = :partyId)
            AND (:search IS NULL OR P.PARTY_ID = :search OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:plan IS NULL OR PFP.FEATURE_ID = :plan)
            AND (:subscriptionStatus IS NULL OR PSP.SUBSCRIPTION_STATUS = :subscriptionStatus)
            AND (:accountStatus IS NULL
                OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                OR (:accountStatus = 'PARTY_ACTIVATED' AND (PY.STATUS_ID = 'PARTY_ACTIVATED' OR (PY.STATUS_ID = 'PARTY_PENDING' AND PY.REACTIVATED_USER = 'Y')))
                OR (:accountStatus NOT IN ('NOTINTEREST', 'PARTY_ACTIVATED') AND PY.STATUS_ID = :accountStatus))
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND PR.ROLE_TYPE_ID_TO NOT IN ('PHARMACY-USER', 'LAB-USER', 'FRONT-OFFICE-USER', 'PATIENT')
            AND PR.PARTY_ID_FROM NOT IN (3230936, 3350644, 3555535, 3348214, 3227419, 3631478, 3599780, 3469497)
            """,
            nativeQuery = true)
    Page<Object[]> findAllSubscriptionUsers(
            @Param("partyId") String partyId,
            @Param("search") String search,
            @Param("country") String country,
            @Param("plan") String plan,
            @Param("subscriptionStatus") String subscriptionStatus,
            @Param("accountStatus") String accountStatus,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            Pageable pageable);

    @Query(value = """
            SELECT
            P.PARTY_ID AS partyId,
            UL.USER_LOGIN_ID AS email,
            DATE_FORMAT(LV.LAST_VISIT, '%Y-%m-%d') AS lastVisit,
            PY.CREATED_DATE,
            G.GEO_NAME AS country,
            PSP.SUBSCRIPTION_STATUS AS subscriptionStatus,
            PFP.FEATURE_ID AS featureId,
            CASE
                WHEN PY.STATUS_ID = 'PARTY_PENDING' AND PY.REACTIVATED_USER = 'Y' THEN 'PARTY_ACTIVATED'
                WHEN PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING' THEN 'NOTINTEREST'
                ELSE PY.STATUS_ID
            END AS statusId,
            COALESCE(PRL.ROLE_TYPE_ID, PR.ROLE_TYPE_ID_TO) AS roleTypeIdTo
            FROM PERSON P
            INNER JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
            INNER JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
            INNER JOIN PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
            INNER JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PR.PARTY_ID_FROM
            INNER JOIN PARTY_FEATURE_PRICE PFP ON PFP.PARTY_ID_FROM = PR.PARTY_ID_FROM AND PFP.PARTY_ID_TO = PR.PARTY_ID_FROM
            LEFT JOIN (SELECT PARTY_ID, MAX(FROM_DATE) AS LAST_VISIT FROM VISIT GROUP BY PARTY_ID) LV ON LV.PARTY_ID = P.PARTY_ID
            LEFT JOIN (SELECT PRL2.PARTY_ID, 'HOSPITAL-OWNER' AS ROLE_TYPE_ID FROM PARTY_ROLE PRL2 WHERE PRL2.ROLE_TYPE_ID = 'HOSPITAL') PRL ON PRL.PARTY_ID = P.PARTY_ID
            LEFT JOIN GEO G ON UL.MOBILE_COUNTRY_CODE = G.GEO_ID
            WHERE
            (:partyId IS NULL OR PR.PARTY_ID_FROM = :partyId)
            AND (:search IS NULL OR P.PARTY_ID = :search OR UL.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            AND (:plan IS NULL OR PFP.FEATURE_ID = :plan)
            AND (:subscriptionStatus IS NULL OR PSP.SUBSCRIPTION_STATUS = :subscriptionStatus)
            AND (:accountStatus IS NULL
                OR (:accountStatus = 'NOTINTEREST' AND (PY.STATUS_ID IS NULL OR (PY.STATUS_ID = 'PARTY_PENDING' AND (PY.REACTIVATED_USER IS NULL OR PY.REACTIVATED_USER <> 'Y'))))
                OR (:accountStatus = 'PARTY_ACTIVATED' AND (PY.STATUS_ID = 'PARTY_ACTIVATED' OR (PY.STATUS_ID = 'PARTY_PENDING' AND PY.REACTIVATED_USER = 'Y')))
                OR (:accountStatus NOT IN ('NOTINTEREST', 'PARTY_ACTIVATED') AND PY.STATUS_ID = :accountStatus))
            AND (:fromDate IS NULL OR UL.CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
            AND (:toDate IS NULL OR UL.CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            AND PR.ROLE_TYPE_ID_TO NOT IN ('PHARMACY-USER', 'LAB-USER', 'FRONT-OFFICE-USER', 'PATIENT')
            AND PR.PARTY_ID_FROM NOT IN (3230936, 3350644, 3555535, 3348214, 3227419, 3631478, 3599780, 3469497)
            GROUP BY P.PARTY_ID, UL.USER_LOGIN_ID, LV.LAST_VISIT, PY.CREATED_DATE, G.GEO_NAME, PSP.SUBSCRIPTION_STATUS, PFP.FEATURE_ID, PY.STATUS_ID, PY.REACTIVATED_USER, PR.ROLE_TYPE_ID_TO, PRL.ROLE_TYPE_ID
            ORDER BY
            PY.CREATED_DATE DESC
            """, nativeQuery = true)
    List<Object[]> findAllSubscriptionUsersForExport(
            @Param("partyId") String partyId,
            @Param("search") String search,
            @Param("country") String country,
            @Param("plan") String plan,
            @Param("subscriptionStatus") String subscriptionStatus,
            @Param("accountStatus") String accountStatus,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate);

    @Query(value = """
            SELECT DISTINCT
            P.PARTY_ID AS partyId,
            CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS name,
            UL.USER_LOGIN_ID AS email,
            CASE
                WHEN PY.STATUS_ID = 'PARTY_PENDING' AND PY.REACTIVATED_USER = 'Y' THEN 'PARTY_ACTIVATED'
                WHEN PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING' THEN 'NOTINTEREST'
                ELSE PY.STATUS_ID
            END AS statusId,
            PY.CREATED_DATE
            FROM PERSON P
            INNER JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
            INNER JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
            INNER JOIN PARTY_RELATIONSHIP PR ON P.PARTY_ID = PR.PARTY_ID_TO
            INNER JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PR.PARTY_ID_FROM
            WHERE
            (:partyId IS NULL OR :partyId = '' OR PR.PARTY_ID_FROM = :partyId)
            AND PR.PARTY_ID_FROM != PR.PARTY_ID_TO
            AND PR.ROLE_TYPE_ID_TO NOT IN ('PHARMACY-USER', 'LAB-USER', 'FRONT-OFFICE-USER', 'PATIENT')
            AND NOT EXISTS (
                SELECT 1 FROM AUXILIARY_USER_LOGIN AUL
                WHERE AUL.PARTY_ID = P.PARTY_ID
            )
            AND NOT EXISTS (
                SELECT 1 FROM USER_ROLE UR
                WHERE UR.USER_PARTY_ID = P.PARTY_ID
                AND UR.ROLE_NAME IN ('Lab Technician', 'Pharmacist', 'Front-Office-User')
            )
            AND PY.STATUS_ID = 'PARTY_ACTIVATED'
            AND PSP.SUBSCRIPTION_STATUS IN ('active', 'trialing', 'past_due')
            ORDER BY
            PY.CREATED_DATE DESC
            """, nativeQuery = true)
    Page<Object[]> findActiveSubscriptionUsers(@Param("partyId") String partyId, Pageable pageable);

    @Query(value = """
            SELECT
            CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS name,
            UL.USER_LOGIN_ID AS email,
            PG.GROUP_NAME AS organizationName,
            DATE(PY.CREATED_DATE) AS createdOn,
            UL.COUNTRY_CODE AS countryCode,
            UL.PRIMARY_PHONE AS mobile
            FROM PERSON P
            INNER JOIN USER_LOGIN UL ON P.PARTY_ID = UL.PARTY_ID
            INNER JOIN PARTY PY ON P.PARTY_ID = PY.PARTY_ID
            LEFT JOIN PARTY_GROUP PG ON P.PARTY_ID = PG.PARTY_ID
            WHERE P.PARTY_ID = :partyId
            LIMIT 1
            """, nativeQuery = true)
    Object[] findUserGeneralInfo(@Param("partyId") String partyId);

    @Query(value = """
            SELECT
            SPN.AMOUNT AS amount,
            SPN.CURRENCY_SYMBOL AS currencySymbol,
            SPN.PLAN_INTERVAL AS planInterval,
            SPN.SUBSCRIPTION_TYPE AS subscriptionType
            FROM PARTY_FEATURE_PRICE PFP
            JOIN SUBSCRIPTION_PLAN_NEW SPN ON PFP.FEATURE_ID = SPN.PLAN_NAME
            WHERE PFP.PARTY_ID_TO = :partyId
            AND SPN.GEO_COUNTRY_ID = PFP.COUNTRY_GEO_ID
            AND SPN.SUBSCRIPTION_TYPE = 'STRIPE'
            LIMIT 1
            """, nativeQuery = true)
    Object[] findSubscriptionPlanNewDetails(@Param("partyId") String partyId);

    @Query(value = """
            SELECT
            SP.AMOUNT AS amount,
            SP.CURRENCY_SYMBOL AS currencySymbol,
            SP.PLAN_INTERVAL AS planInterval,
            SP.SUBSCRIPTION_TYPE AS subscriptionType
            FROM PARTY_FEATURE_PRICE PFP
            JOIN SUBSCRIPTION_PLAN SP ON PFP.FEATURE_ID = SP.PLAN_NAME
            WHERE PFP.PARTY_ID_TO = :partyId
            AND SP.GEO_COUNTRY_ID = PFP.COUNTRY_GEO_ID
            AND SP.SUBSCRIPTION_TYPE = 'STRIPE'
            LIMIT 1
            """, nativeQuery = true)
    Object[] findSubscriptionPlanOldDetails(@Param("partyId") String partyId);

    @Query(value = """
            SELECT PFP.FEATURE_ID
            FROM PARTY_FEATURE_PRICE PFP
            WHERE PFP.PARTY_ID_TO = :partyId
            LIMIT 1
            """, nativeQuery = true)
    String findFeatureIdByPartyId(@Param("partyId") String partyId);
}
