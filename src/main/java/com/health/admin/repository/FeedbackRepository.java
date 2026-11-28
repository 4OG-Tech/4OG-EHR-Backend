package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.UserRatings;

@Repository
public interface FeedbackRepository extends JpaRepository<UserRatings, String> {

    @Query(value = """
            SELECT 
                COUNT(*) OVER() AS TOTAL_ROWS,
                UR.RATING_ID,
                PR.PARTY_ID_FROM,
                UL.PARTY_ID,
                PG.GROUP_NAME,
                PN.FIRST_NAME,
                PN.LAST_NAME,
                UR.DATA_FROM,
                UR.USER_LOGIN_ID,
                UL.MOBILE_COUNTRY_CODE,
                UR.USER_RATING,
                UL.CREATED_STAMP,
                UR.LAST_UPDATED_STAMP
            FROM USER_LOGIN UL
            INNER JOIN USER_RATINGS UR ON UR.PARTY_ID = UL.PARTY_ID
            INNER JOIN PERSON PN ON PN.PARTY_ID = UL.PARTY_ID
            INNER JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = UL.PARTY_ID
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = UL.PARTY_ID
            WHERE 1=1
            AND (
                (:feedbackType = 'ratings' AND UR.DATA_FROM = 'Rating')
                OR 
                (:feedbackType = 'exitCommend' AND UR.DATA_FROM = 'Deactivation feedback')
            )
            /* Hospital/User filter */
            AND (:hospitalPartyId IS NULL OR PR.PARTY_ID_TO = :hospitalPartyId)
            
            /* User Type filters - exactly matching original JSP logic */
            AND (
                :userType IS NULL
                OR (
                    :userType = 'HOSPITAL' 
                    AND PR.PARTY_ID_FROM = PR.PARTY_ID_TO 
                    AND PG.GROUP_NAME IS NOT NULL
                )
                OR (
                    :userType = 'DOCTOR' 
                    AND PR.ROLE_TYPE_ID_TO = 'DOCTOR' 
                    AND PR.PARTY_ID_FROM != PR.PARTY_ID_TO
                )
                OR (
                    :userType = 'HOSPITAL-USER' 
                    AND PR.ROLE_TYPE_ID_TO = 'HOSPITAL-USER' 
                    AND PR.PARTY_ID_FROM != PR.PARTY_ID_TO
                )
                OR (
                    :userType = 'PATIENT' 
                    AND PR.ROLE_TYPE_ID_TO = 'PATIENT' 
                    AND PR.PARTY_ID_FROM != PR.PARTY_ID_TO
                )
            )
            
            /* Rating filter - only applied for ratings */
            AND (
                :feedbackType != 'ratings' 
                OR :userRating IS NULL 
                OR UR.USER_RATING = :userRating
            )
            
            /* Country filter */
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            
            ORDER BY UR.RATING_ID DESC
            """, 
            countQuery = """
            SELECT COUNT(*)
            FROM USER_LOGIN UL
            INNER JOIN USER_RATINGS UR ON UR.PARTY_ID = UL.PARTY_ID
            INNER JOIN PERSON PN ON PN.PARTY_ID = UL.PARTY_ID
            INNER JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = UL.PARTY_ID
            LEFT JOIN PARTY_GROUP PG ON PG.PARTY_ID = UL.PARTY_ID
            WHERE 1=1
            AND (
                (:feedbackType = 'ratings' AND UR.DATA_FROM = 'Rating')
                OR 
                (:feedbackType = 'exitCommend' AND UR.DATA_FROM = 'Deactivation feedback')
            )
            AND (:hospitalPartyId IS NULL OR PR.PARTY_ID_TO = :hospitalPartyId)
            AND (
                :userType IS NULL
                OR (
                    :userType = 'HOSPITAL' 
                    AND PR.PARTY_ID_FROM = PR.PARTY_ID_TO 
                    AND PG.GROUP_NAME IS NOT NULL
                )
                OR (
                    :userType = 'DOCTOR' 
                    AND PR.ROLE_TYPE_ID_TO = 'DOCTOR' 
                    AND PR.PARTY_ID_FROM != PR.PARTY_ID_TO
                )
                OR (
                    :userType = 'HOSPITAL-USER' 
                    AND PR.ROLE_TYPE_ID_TO = 'HOSPITAL-USER' 
                    AND PR.PARTY_ID_FROM != PR.PARTY_ID_TO
                )
                OR (
                    :userType = 'PATIENT' 
                    AND PR.ROLE_TYPE_ID_TO = 'PATIENT' 
                    AND PR.PARTY_ID_FROM != PR.PARTY_ID_TO
                )
            )
            AND (
                :feedbackType != 'ratings' 
                OR :userRating IS NULL 
                OR UR.USER_RATING = :userRating
            )
            AND (:country IS NULL OR UL.MOBILE_COUNTRY_CODE = :country)
            """,
            nativeQuery = true)
    Page<Object[]> findAllFeedbacks(
            @Param("feedbackType") String feedbackType,
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("userType") String userType,
            @Param("userRating") String userRating,
            @Param("country") String country,
            Pageable pageable);

    @Query(value = """
            SELECT
                CU.CANCELLATION_ID,
                CU.PARTY_ID,
                CU.ORG_NAME,
                CU.NAME,
                CU.USER_LOGIN_ID,
                UL2.MOBILE_COUNTRY_CODE,
                CU.CREATED_STAMP,
                CU.CANCELED_TIMESTAMP
            FROM CANCELLED_USER CU
            LEFT JOIN USER_LOGIN UL2 ON UL2.PARTY_ID = CU.PARTY_ID
            WHERE 1=1
            AND (:hospitalPartyId IS NULL OR CU.PARTY_ID = :hospitalPartyId)
            AND (:country IS NULL OR UL2.MOBILE_COUNTRY_CODE = :country)
            ORDER BY CU.CANCELED_TIMESTAMP DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM CANCELLED_USER CU
            LEFT JOIN USER_LOGIN UL2 ON UL2.PARTY_ID = CU.PARTY_ID
            WHERE 1=1
            AND (:hospitalPartyId IS NULL OR CU.PARTY_ID = :hospitalPartyId)
            AND (:country IS NULL OR UL2.MOBILE_COUNTRY_CODE = :country)
            """,
            nativeQuery = true)
    Page<Object[]> findAllCancelledUsers(
            @Param("hospitalPartyId") String hospitalPartyId,
            @Param("country") String country,
            Pageable pageable);

    @Query(value = "SELECT USER_LIKED, USER_FEEDBACK, DATA_FROM FROM USER_RATINGS WHERE RATING_ID = :ratingId", nativeQuery = true)
    List<Object[]> findFeedbackInfo(@Param("ratingId") String ratingId);

    @Query(value = """
            SELECT CANCELLATION_ID, PARTY_ID, USER_LOGIN_ID, NAME, ORG_NAME,
                   REASON_EXPENSIVE, REASON_PRODUCT_EXPECTATION, REASON_LACK_OF_NEW_FEATURES,
                   REASON_SLOW_PERFORMANCE, REASON_POOR_USER_INTERFACE, REASON_SECURITY_CONCERNS,
                   REASON_LACK_OF_SUPPORT, EXPANSIVE_REPORTS, EXTRA_REASON, CANCELED_TIMESTAMP
            FROM CANCELLED_USER WHERE CANCELLATION_ID = :cancellationId
            """, nativeQuery = true)
    List<Object[]> findCancelledUserInfo(@Param("cancellationId") String cancellationId);

    @Query(value = "SELECT GEO_NAME FROM GEO WHERE GEO_ID = :countryCode", nativeQuery = true)
    String getCountryName(@Param("countryCode") String countryCode);

    @Query(value = "SELECT LAST_UPDATED_STAMP FROM PARTY WHERE STATUS_ID = 'PARTY_CANCELLED' AND PARTY_ID = :partyId", nativeQuery = true)
    List<Object[]> findDeactivateUser(@Param("partyId") String partyId);

    @Query(value = """
            SELECT * FROM (
                SELECT DISTINCT UL.PARTY_ID AS value,
                       CONCAT(PN.FIRST_NAME, ' ', COALESCE(PN.LAST_NAME, ''), ' (', UL.PARTY_ID, ')') AS label
                FROM USER_RATINGS UR
                INNER JOIN USER_LOGIN UL ON UL.PARTY_ID = UR.PARTY_ID
                INNER JOIN PERSON PN ON PN.PARTY_ID = UL.PARTY_ID
                WHERE UR.DATA_FROM = 'Deactivation feedback'
                AND (:search = '' OR CONCAT(PN.FIRST_NAME, ' ', COALESCE(PN.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                     OR UL.PARTY_ID LIKE CONCAT('%', :search, '%')
                     OR UR.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))

                UNION

                SELECT DISTINCT CU.PARTY_ID AS value,
                       CONCAT(CU.NAME, ' (', CU.PARTY_ID, ')') AS label
                FROM CANCELLED_USER CU
                WHERE (:search = '' OR CU.NAME LIKE CONCAT('%', :search, '%')
                       OR CU.PARTY_ID LIKE CONCAT('%', :search, '%')
                       OR CU.USER_LOGIN_ID LIKE CONCAT('%', :search, '%'))
            ) AS RESULT
            ORDER BY label
            """, nativeQuery = true)
    List<Object[]> searchFeedbackUsers(@Param("search") String search);
}