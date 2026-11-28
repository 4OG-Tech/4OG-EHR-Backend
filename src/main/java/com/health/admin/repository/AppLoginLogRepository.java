package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.health.model.entity.Visit;

@Repository
public interface AppLoginLogRepository extends JpaRepository<Visit, String> {

	@Query(value = """
	        SELECT
	            V.USER_LOGIN_ID,
	            V.ROLE_TYPE_ID,
	            V.CLIENT_IP_ADDRESS,
	            V.FROM_DATE,
	            V.THRU_DATE,
	            TIMESTAMPDIFF(MINUTE, V.FROM_DATE, V.THRU_DATE) as DIFF
	        FROM VISIT V
	        WHERE 1=1
	            AND (COALESCE(:hospitalEmail, '') = '' OR V.PARTY_ID IN (
	                SELECT PR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PR
	                WHERE PR.PARTY_ID_FROM = (
	                    SELECT P.PARTY_ID FROM USER_LOGIN U, PARTY_ROLE P
	                    WHERE U.USER_LOGIN_ID = :hospitalEmail
	                    AND P.PARTY_ID = U.PARTY_ID AND P.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
	                )
	            ))
	            AND (COALESCE(:userEmail, '') = '' OR V.PARTY_ID IN (
	                SELECT U.PARTY_ID FROM USER_LOGIN U WHERE U.USER_LOGIN_ID = :userEmail
	            ))
	            AND (COALESCE(:signInfromDate, '') = '' OR date(V.FROM_DATE) >= date(:signInfromDate))
	            AND (COALESCE(:signInthruDate, '') = '' OR date(V.FROM_DATE) <= date(:signInthruDate))
	            AND (COALESCE(:signOutfromDate, '') = '' OR COALESCE(:frequent, '') = 'frequent' OR date(V.THRU_DATE) >= date(:signOutfromDate))
	            AND (COALESCE(:signOutthruDate, '') = '' OR COALESCE(:frequent, '') = 'frequent' OR date(V.THRU_DATE) <= date(:signOutthruDate))
	            AND (COALESCE(:frequent, '') != 'frequent' OR V.USER_LOGIN_ID IN (
	                SELECT L.USER_LOGIN_ID FROM VISIT L
	                WHERE L.FROM_DATE BETWEEN DATE_SUB(COALESCE(:signInfromDate, CURDATE()), INTERVAL 2 MONTH)
	                AND DATE_SUB(COALESCE(:signInthruDate, CURDATE()), INTERVAL 1 DAY)
	            ))
	            AND (
	                (COALESCE(:hospitalEmail, '') != '' OR COALESCE(:userEmail, '') != '')
	                OR V.PARTY_ID IN (
	                    SELECT PRR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PRR
	                    WHERE PRR.PARTY_ID_FROM IN (
	                        SELECT PR.PARTY_ID FROM PARTY_ROLE PR, USER_LOGIN U
	                        WHERE PR.PARTY_ID = U.PARTY_ID AND PR.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
	                        AND (COALESCE(:country, '') = '' OR U.MOBILE_COUNTRY_CODE = :country)
	                    )
	                    AND (
	                        (COALESCE(:userFilter, '') = 'PATIENT' AND PRR.ROLE_TYPE_ID_TO = 'PATIENT')
	                        OR (COALESCE(:userFilter, '') = 'USER' AND PRR.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-USER', 'HOSPITAL-OWNER'))
	                        OR COALESCE(:userFilter, '') = ''
	                    )
	                )
	            )
	        GROUP BY V.VISIT_ID
	        ORDER BY V.FROM_DATE DESC
	        """,
	        countQuery = """
	        SELECT COUNT(DISTINCT V.VISIT_ID) FROM VISIT V
	        WHERE 1=1
	            AND (COALESCE(:hospitalEmail, '') = '' OR V.PARTY_ID IN (
	                SELECT PR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PR
	                WHERE PR.PARTY_ID_FROM = (
	                    SELECT P.PARTY_ID FROM USER_LOGIN U, PARTY_ROLE P
	                    WHERE U.USER_LOGIN_ID = :hospitalEmail
	                    AND P.PARTY_ID = U.PARTY_ID AND P.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
	                )
	            ))
	            AND (COALESCE(:userEmail, '') = '' OR V.PARTY_ID IN (
	                SELECT U.PARTY_ID FROM USER_LOGIN U WHERE U.USER_LOGIN_ID = :userEmail
	            ))
	            AND (COALESCE(:signInfromDate, '') = '' OR date(V.FROM_DATE) >= date(:signInfromDate))
	            AND (COALESCE(:signInthruDate, '') = '' OR date(V.FROM_DATE) <= date(:signInthruDate))
	            AND (COALESCE(:signOutfromDate, '') = '' OR COALESCE(:frequent, '') = 'frequent' OR date(V.THRU_DATE) >= date(:signOutfromDate))
	            AND (COALESCE(:signOutthruDate, '') = '' OR COALESCE(:frequent, '') = 'frequent' OR date(V.THRU_DATE) <= date(:signOutthruDate))
	            AND (COALESCE(:frequent, '') != 'frequent' OR V.USER_LOGIN_ID IN (
	                SELECT L.USER_LOGIN_ID FROM VISIT L
	                WHERE L.FROM_DATE BETWEEN DATE_SUB(COALESCE(:signInfromDate, CURDATE()), INTERVAL 2 MONTH)
	                AND DATE_SUB(COALESCE(:signInthruDate, CURDATE()), INTERVAL 1 DAY)
	            ))
	            AND (
	                (COALESCE(:hospitalEmail, '') != '' OR COALESCE(:userEmail, '') != '')
	                OR V.PARTY_ID IN (
	                    SELECT PRR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PRR
	                    WHERE PRR.PARTY_ID_FROM IN (
	                        SELECT PR.PARTY_ID FROM PARTY_ROLE PR, USER_LOGIN U
	                        WHERE PR.PARTY_ID = U.PARTY_ID AND PR.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
	                        AND (COALESCE(:country, '') = '' OR U.MOBILE_COUNTRY_CODE = :country)
	                    )
	                    AND (
	                        (COALESCE(:userFilter, '') = 'PATIENT' AND PRR.ROLE_TYPE_ID_TO = 'PATIENT')
	                        OR (COALESCE(:userFilter, '') = 'USER' AND PRR.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-USER', 'HOSPITAL-OWNER'))
	                        OR COALESCE(:userFilter, '') = ''
	                    )
	                )
	            )
	        """,
	        nativeQuery = true)
	Page<Object[]> findAllLoginLogs(
	        @Param("hospitalEmail") String hospitalEmail,
	        @Param("userEmail") String userEmail,
	        @Param("signInfromDate") String signInfromDate,
	        @Param("signInthruDate") String signInthruDate,
	        @Param("signOutfromDate") String signOutfromDate,
	        @Param("signOutthruDate") String signOutthruDate,
	        @Param("country") String country,
	        @Param("userFilter") String userFilter,
	        @Param("frequent") String frequent,
	        Pageable pageable);

    @Query(value = """
            SELECT
                COUNT(DISTINCT V.USER_LOGIN_ID) as UNIQUE_USERS,
                COALESCE(SUM(TIMESTAMPDIFF(MINUTE, V.FROM_DATE, V.THRU_DATE)), 0) as TOTAL_MINUTES
            FROM VISIT V
            WHERE 1=1
            AND (COALESCE(:hospitalEmail, '') = '' OR V.PARTY_ID IN (
                SELECT PR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PR
                WHERE PR.PARTY_ID_FROM = (
                    SELECT P.PARTY_ID FROM USER_LOGIN U, PARTY_ROLE P
                    WHERE U.USER_LOGIN_ID = :hospitalEmail
                    AND P.PARTY_ID = U.PARTY_ID AND P.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
                )
            ))
            AND (COALESCE(:userEmail, '') = '' OR V.PARTY_ID IN (
                SELECT U.PARTY_ID FROM USER_LOGIN U WHERE U.USER_LOGIN_ID = :userEmail
            ))
            AND (COALESCE(:signInfromDate, '') = '' OR date(V.FROM_DATE) >= date(:signInfromDate))
            AND (COALESCE(:signInthruDate, '') = '' OR date(V.FROM_DATE) <= date(:signInthruDate))
            AND (COALESCE(:signOutfromDate, '') = '' OR COALESCE(:frequent, '') = 'frequent' OR date(V.THRU_DATE) >= date(:signOutfromDate))
            AND (COALESCE(:signOutthruDate, '') = '' OR COALESCE(:frequent, '') = 'frequent' OR date(V.THRU_DATE) <= date(:signOutthruDate))
            AND (COALESCE(:frequent, '') != 'frequent' OR V.USER_LOGIN_ID IN (
                SELECT L.USER_LOGIN_ID FROM VISIT L
                WHERE L.FROM_DATE BETWEEN DATE_SUB(COALESCE(:signInfromDate, CURDATE()), INTERVAL 2 MONTH)
                AND DATE_SUB(COALESCE(:signInthruDate, CURDATE()), INTERVAL 1 DAY)
            ))
            AND (
                (COALESCE(:hospitalEmail, '') != '' OR COALESCE(:userEmail, '') != '')
                OR V.PARTY_ID IN (
                    SELECT PRR.PARTY_ID_TO FROM PARTY_RELATIONSHIP PRR
                    WHERE PRR.PARTY_ID_FROM IN (
                        SELECT PR.PARTY_ID FROM PARTY_ROLE PR, USER_LOGIN U
                        WHERE PR.PARTY_ID = U.PARTY_ID AND PR.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
                        AND (COALESCE(:country, '') = '' OR U.MOBILE_COUNTRY_CODE = :country)
                    )
                    AND (
                        (COALESCE(:userFilter, '') = 'PATIENT' AND PRR.ROLE_TYPE_ID_TO = 'PATIENT')
                        OR (COALESCE(:userFilter, '') = 'USER' AND PRR.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-USER', 'HOSPITAL-OWNER'))
                        OR COALESCE(:userFilter, '') = ''
                    )
                )
            )
            """, nativeQuery = true)
    List<Object[]> getLoginLogStats(
            @Param("hospitalEmail") String hospitalEmail,
            @Param("userEmail") String userEmail,
            @Param("signInfromDate") String signInfromDate,
            @Param("signInthruDate") String signInthruDate,
            @Param("signOutfromDate") String signOutfromDate,
            @Param("signOutthruDate") String signOutthruDate,
            @Param("country") String country,
            @Param("userFilter") String userFilter,
            @Param("frequent") String frequent);

    @Query(value = """
            SELECT DISTINCT U.USER_LOGIN_ID
            FROM USER_LOGIN U, PARTY_ROLE PR
            WHERE U.PARTY_ID = PR.PARTY_ID
            AND PR.ROLE_TYPE_ID IN ('HOSPITAL', 'HOSPITAL-OWNER')
            AND (COALESCE(:search, '') = '' OR LOWER(U.USER_LOGIN_ID) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY U.USER_LOGIN_ID
            LIMIT 10
            """, nativeQuery = true)
    List<String> searchHospitalEmails(@Param("search") String search);

    @Query(value = """
            SELECT DISTINCT V.USER_LOGIN_ID
            FROM VISIT V
            WHERE (COALESCE(:search, '') = '' OR LOWER(V.USER_LOGIN_ID) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY V.USER_LOGIN_ID
            LIMIT 10
            """, nativeQuery = true)
    List<String> searchUserEmails(@Param("search") String search);
}
