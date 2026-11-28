package com.health.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Visit;

@Repository
public interface AdminActiveSessionRepository extends JpaRepository<Visit, String> {

    @Query(value = """
            SELECT
                V.VISIT_ID AS visitId,
                COALESCE(
                    NULLIF(CONCAT(COALESCE(P.FIRST_NAME, ''), ' ', COALESCE(P.LAST_NAME, '')), ' '),
                    NULLIF(CONCAT(COALESCE(AP.FIRST_NAME, ''), ' ', COALESCE(AP.LAST_NAME, '')), ' '),
                    V.USER_LOGIN_ID
                ) AS userName,
                V.USER_LOGIN_ID AS userLoginId,
                DATE_FORMAT(V.FROM_DATE, '%m/%d/%Y %h:%i %p') AS loginTime,
                COALESCE(V.CLIENT_IP_ADDRESS, '-') AS ipAddress,
                COALESCE(V.SERVER_HOST_NAME, '-') AS serverHost
            FROM VISIT V
            LEFT JOIN USER_LOGIN UL ON V.USER_LOGIN_ID = UL.USER_LOGIN_ID
            LEFT JOIN PERSON P ON UL.PARTY_ID = P.PARTY_ID
            LEFT JOIN (
                SELECT USER_LOGIN_ID, MAX(PARTY_ID) AS PARTY_ID
                FROM AUXILIARY_USER_LOGIN
                GROUP BY USER_LOGIN_ID
            ) AUL ON V.USER_LOGIN_ID = AUL.USER_LOGIN_ID
            LEFT JOIN PERSON AP ON AUL.PARTY_ID = AP.PARTY_ID
            WHERE V.THRU_DATE IS NULL
                AND (:search IS NULL
                    OR V.USER_LOGIN_ID LIKE CONCAT('%', :search, '%')
                    OR CONCAT(COALESCE(P.FIRST_NAME, ''), ' ', COALESCE(P.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR CONCAT(COALESCE(AP.FIRST_NAME, ''), ' ', COALESCE(AP.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR V.CLIENT_IP_ADDRESS LIKE CONCAT('%', :search, '%'))
            ORDER BY V.FROM_DATE DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM VISIT V
            LEFT JOIN USER_LOGIN UL ON V.USER_LOGIN_ID = UL.USER_LOGIN_ID
            LEFT JOIN PERSON P ON UL.PARTY_ID = P.PARTY_ID
            LEFT JOIN (
                SELECT USER_LOGIN_ID, MAX(PARTY_ID) AS PARTY_ID
                FROM AUXILIARY_USER_LOGIN
                GROUP BY USER_LOGIN_ID
            ) AUL ON V.USER_LOGIN_ID = AUL.USER_LOGIN_ID
            LEFT JOIN PERSON AP ON AUL.PARTY_ID = AP.PARTY_ID
            WHERE V.THRU_DATE IS NULL
                AND (:search IS NULL
                    OR V.USER_LOGIN_ID LIKE CONCAT('%', :search, '%')
                    OR CONCAT(COALESCE(P.FIRST_NAME, ''), ' ', COALESCE(P.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR CONCAT(COALESCE(AP.FIRST_NAME, ''), ' ', COALESCE(AP.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR V.CLIENT_IP_ADDRESS LIKE CONCAT('%', :search, '%'))
            """,
            nativeQuery = true)
    Page<Object[]> findAllActiveSessions(
            @Param("search") String search,
            Pageable pageable);

    /**
     * Step 1: Flag all users with active sessions for force-logout.
     * Sets HAS_LOGGED_OUT='Y' and FORCE_LOGOUT_AT=NOW() on USER_LOGIN
     * for every user who currently has an active visit (THRU_DATE IS NULL).
     *
     * The main app's auth filter should check:
     *   - IF HAS_LOGGED_OUT = 'Y' → reject request, force re-login
     *   - IF token.issuedAt < FORCE_LOGOUT_AT → reject request, force re-login
     *
     * MUST run BEFORE closeAllVisits() so the subquery can find active visits.
     */
    @Modifying
    @Query(value = """
            UPDATE USER_LOGIN UL
            SET UL.HAS_LOGGED_OUT = 'Y',
                UL.FORCE_LOGOUT_AT = NOW()
            WHERE UL.USER_LOGIN_ID IN (
                SELECT DISTINCT V.USER_LOGIN_ID
                FROM VISIT V
                WHERE V.THRU_DATE IS NULL
            )
            """, nativeQuery = true)
    int forceLogoutActiveUsers();

    /**
     * Step 2: Close all active visits by setting THRU_DATE.
     * Run AFTER forceLogoutActiveUsers().
     */
    @Modifying
    @Query(value = "UPDATE VISIT SET THRU_DATE = NOW() WHERE THRU_DATE IS NULL", nativeQuery = true)
    int closeAllVisits();
}
