package com.health.admin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Party;

@Repository
public interface AdminUserSummaryRepository extends JpaRepository<Party, String> {

    // ======================== ACCOUNT STATUS ========================
    // Returns 1 row with customer (owner) counts and user (non-owner, non-patient) counts per status
    // Owner = ROLE_TYPE_ID_TO IN ('HOSPITAL-OWNER', 'HOSPITAL')
    // User  = all other roles except PATIENT
    // [ownerTotal, ownerActivated, ownerSuspended, ownerDeactivated, ownerNotInterest,
    //  userTotal, userActivated, userSuspended, userDeactivated, userNotInterest]
    @Query(value = """
            SELECT
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO IN ('HOSPITAL-OWNER', 'HOSPITAL') THEN PY.PARTY_ID END) AS ownerTotal,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO IN ('HOSPITAL-OWNER', 'HOSPITAL') AND PY.STATUS_ID = 'PARTY_ACTIVATED' THEN PY.PARTY_ID END) AS ownerActivated,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO IN ('HOSPITAL-OWNER', 'HOSPITAL') AND PY.STATUS_ID = 'PARTY_DISABLED' THEN PY.PARTY_ID END) AS ownerSuspended,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO IN ('HOSPITAL-OWNER', 'HOSPITAL') AND PY.STATUS_ID = 'PARTY_CANCELLED' THEN PY.PARTY_ID END) AS ownerDeactivated,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO IN ('HOSPITAL-OWNER', 'HOSPITAL') AND (PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING') THEN PY.PARTY_ID END) AS ownerNotInterest,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO NOT IN ('HOSPITAL-OWNER', 'HOSPITAL', 'PATIENT') THEN PY.PARTY_ID END) AS userTotal,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO NOT IN ('HOSPITAL-OWNER', 'HOSPITAL', 'PATIENT') AND PY.STATUS_ID = 'PARTY_ACTIVATED' THEN PY.PARTY_ID END) AS userActivated,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO NOT IN ('HOSPITAL-OWNER', 'HOSPITAL', 'PATIENT') AND PY.STATUS_ID = 'PARTY_DISABLED' THEN PY.PARTY_ID END) AS userSuspended,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO NOT IN ('HOSPITAL-OWNER', 'HOSPITAL', 'PATIENT') AND PY.STATUS_ID = 'PARTY_CANCELLED' THEN PY.PARTY_ID END) AS userDeactivated,
                COUNT(DISTINCT CASE WHEN PRP.ROLE_TYPE_ID_TO NOT IN ('HOSPITAL-OWNER', 'HOSPITAL', 'PATIENT') AND (PY.STATUS_ID IS NULL OR PY.STATUS_ID = 'PARTY_PENDING') THEN PY.PARTY_ID END) AS userNotInterest
            FROM PARTY PY
            JOIN PARTY_RELATIONSHIP PRP ON PY.PARTY_ID = PRP.PARTY_ID_TO
            WHERE PRP.ROLE_TYPE_ID_TO != 'PATIENT'
              AND PY.PARTY_ID REGEXP '^[0-9]+$'
            """, nativeQuery = true)
    Object[] findAccountStatusCounts();

    // ======================== SUBSCRIPTION STATUS ========================
    // Returns 1 row: [subscribed, trial, pastDue, cancelled]
    @Query(value = """
            SELECT
                COUNT(DISTINCT CASE WHEN PS.SUBSCRIPTION_STATUS = 'active' THEN PY.PARTY_ID END) AS subscribed,
                COUNT(DISTINCT CASE WHEN PS.SUBSCRIPTION_STATUS = 'trialing' THEN PY.PARTY_ID END) AS trial,
                COUNT(DISTINCT CASE WHEN PS.SUBSCRIPTION_STATUS = 'past_due' THEN PY.PARTY_ID END) AS pastDue,
                COUNT(DISTINCT CASE WHEN PS.SUBSCRIPTION_STATUS = 'canceled' THEN PY.PARTY_ID END) AS cancelled
            FROM PARTY PY
            JOIN PARTY_FEATURE_PRICE PFP ON PY.PARTY_ID = PFP.PARTY_ID_TO
            JOIN PARTY_SUBSCRIPTION_PLAN PS ON PS.PARTY_ID = PFP.PARTY_ID_TO
            WHERE PY.STATUS_ID = 'PARTY_ACTIVATED'
              AND PFP.FEATURE_SERVICE != 'LITE'
            """, nativeQuery = true)
    Object[] findSubscriptionStatusCounts();

    // ======================== VENDOR STATUS ========================
    @Query(value = """
            SELECT COUNT(DISTINCT PY.PARTY_ID)
            FROM PARTY PY
            JOIN E_PRESCRIBING EP ON PY.PARTY_ID = EP.PARTY_ID
            """, nativeQuery = true)
    Long findEPrescribingCount();

    // ======================== PLAN STATUS ========================
    // Returns 1 row with all plan counts
    @Query(value = """
            SELECT
                COUNT(CASE WHEN PFP.FEATURE_ID = 'LITE' THEN PY.PARTY_ID END) AS liteCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'BASIC_MONTHLY' THEN PY.PARTY_ID END) AS basicMonthlyCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'BASIC_YEARLY' THEN PY.PARTY_ID END) AS basicYearlyCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'PREMIUM_MONTHLY' THEN PY.PARTY_ID END) AS premiumMonthlyCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'PREMIUM_YEARLY' THEN PY.PARTY_ID END) AS premiumYearlyCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'PREMIUM_MONTHLY_PLUS' THEN PY.PARTY_ID END) AS premiumMonthlyPlusCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'PREMIUM_YEARLY_PLUS' THEN PY.PARTY_ID END) AS premiumYearlyPlusCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'ENTERPRISE_MONTHLY' THEN PY.PARTY_ID END) AS enterpriseMonthlyCount,
                COUNT(CASE WHEN PFP.FEATURE_ID = 'ENTERPRISE_YEARLY' THEN PY.PARTY_ID END) AS enterpriseYearlyCount
            FROM PARTY_FEATURE_PRICE PFP
            JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PFP.PARTY_ID_FROM
            JOIN PARTY PY ON PY.PARTY_ID = PFP.PARTY_ID_FROM
            WHERE PSP.SUBSCRIPTION_STATUS = 'active'
            """, nativeQuery = true)
    Object[] findPlanStatusCounts();

    // ======================== COUNTRY STATUS ========================
    // Returns multiple rows: [countryName, activeUserCount, inactiveUserCount]
    @Query(value = """
            SELECT
                G.GEO_NAME AS countryName,
                COUNT(CASE WHEN PY.STATUS_ID = 'PARTY_ACTIVATED' THEN U.USER_LOGIN_ID END) AS activeUserCount,
                COUNT(CASE WHEN PY.STATUS_ID = 'PARTY_DISABLED' OR PY.STATUS_ID = 'PARTY_CANCELLED' THEN U.USER_LOGIN_ID END) AS inactiveUserCount
            FROM USER_LOGIN U
            JOIN PARTY PY ON U.PARTY_ID = PY.PARTY_ID
            JOIN GEO G ON U.MOBILE_COUNTRY_CODE = G.GEO_ID
            JOIN PARTY_RELATIONSHIP PRP ON PY.PARTY_ID = PRP.PARTY_ID_TO
            JOIN PARTY_GROUP PG ON PG.PARTY_ID = PRP.PARTY_ID_FROM
            JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PSP.PARTY_ID = PRP.PARTY_ID_FROM
            JOIN PARTY_FEATURE_PRICE PFP ON PFP.PARTY_ID_TO = PRP.PARTY_ID_TO
            WHERE PRP.ROLE_TYPE_ID_TO != 'PATIENT'
              AND PSP.SUBSCRIPTION_STATUS IN ('active', 'trialing', 'past_due')
              AND PFP.FEATURE_ID != 'LITE'
            GROUP BY G.GEO_NAME
            HAVING COUNT(CASE WHEN PY.STATUS_ID = 'PARTY_ACTIVATED' THEN U.USER_LOGIN_ID END) > 0
            ORDER BY activeUserCount DESC
            """, nativeQuery = true)
    List<Object[]> findCountryStatusCounts();
}
