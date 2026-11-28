package com.health.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HealthCareCalendar;

@Repository
public interface AdminAppointmentRepository extends JpaRepository<HealthCareCalendar, String> {

	// Default view: grouped by date
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                DATE(HCC.FROM_DATE) AS DATE,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(HCC.FROM_DATE)
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        ORDER BY DATE DESC
	        """,
	        countQuery = """
	        SELECT COUNT(*) FROM (
	            SELECT
	                DATE(HCC.FROM_DATE) AS DATE,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(HCC.FROM_DATE)
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findAllAppointments(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Provider email view: grouped by provider email (date range + provider filter)
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        ORDER BY COUNT DESC
	        """,
	        countQuery = """
	        SELECT COUNT(*) FROM (
	            SELECT
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findAppointmentsByProviderEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Patient email view: grouped by patient email (date range + patient filter)
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID_TO
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        ORDER BY COUNT DESC
	        """,
	        countQuery = """
	        SELECT COUNT(*) FROM (
	            SELECT
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID_TO
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findAppointmentsByPatientEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Single date + provider: grouped by date and provider email
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                DATE(HCC.FROM_DATE) AS DATE,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(HCC.FROM_DATE), UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        ORDER BY DATE DESC, COUNT DESC
	        """,
	        countQuery = """
	        SELECT COUNT(*) FROM (
	            SELECT
	                DATE(HCC.FROM_DATE) AS DATE,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(HCC.FROM_DATE), UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findAppointmentsByDateAndProviderEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Single date + patient: grouped by date and patient email
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                DATE(HCC.FROM_DATE) AS DATE,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID_TO
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(HCC.FROM_DATE), UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        ORDER BY DATE DESC, COUNT DESC
	        """,
	        countQuery = """
	        SELECT COUNT(*) FROM (
	            SELECT
	                DATE(HCC.FROM_DATE) AS DATE,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM HEALTH_CARE_CALENDAR HCC
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = HCC.PARTY_ID_TO
	            WHERE 1=1
	            AND (:fromDate IS NULL OR HCC.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR HCC.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(HCC.FROM_DATE), UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findAppointmentsByDateAndPatientEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);
}
