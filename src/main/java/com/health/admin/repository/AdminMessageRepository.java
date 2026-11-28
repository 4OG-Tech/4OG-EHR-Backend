package com.health.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Message;

@Repository
public interface AdminMessageRepository extends JpaRepository<Message, String> {

	// Default view: grouped by date
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                DATE(M.FROM_DATE) AS DATE,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(M.FROM_DATE)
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
	                DATE(M.FROM_DATE) AS DATE,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(M.FROM_DATE)
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findAllMessages(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Provider (sender) email view: grouped by sender email (date range + provider filter)
	// Excludes PATIENT senders via PARTY_RELATIONSHIP, resolves lab/pharmacy emails via AUXILIARY_USER_LOGIN
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID) AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO != 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID)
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
	                COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID) AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO != 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID)
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findMessagesByProviderEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Patient (sender) email view: grouped by patient sender email (date range + patient filter)
	// Filters only PATIENT role senders via PARTY_RELATIONSHIP on PARTY_ID_FROM
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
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
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findMessagesByPatientEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Single date + provider: grouped by date and sender email
	// Excludes PATIENT senders via PARTY_RELATIONSHIP, resolves lab/pharmacy emails via AUXILIARY_USER_LOGIN
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                DATE(M.FROM_DATE) AS DATE,
	                COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID) AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO != 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(M.FROM_DATE), COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID)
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
	                DATE(M.FROM_DATE) AS DATE,
	                COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID) AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            LEFT JOIN AUXILIARY_USER_LOGIN AUL ON AUL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO != 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(M.FROM_DATE), COALESCE(AUL.USER_LOGIN_ID, UL.USER_LOGIN_ID)
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findMessagesByDateAndProviderEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);

	// Single date + patient: grouped by date and patient sender email
	// Filters only PATIENT role senders via PARTY_RELATIONSHIP on PARTY_ID_FROM
	@Query(value = """
	        SELECT * FROM (
	            SELECT
	                COUNT(*) OVER() AS TOTAL_ROWS,
	                DATE(M.FROM_DATE) AS DATE,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(M.FROM_DATE), UL.USER_LOGIN_ID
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
	                DATE(M.FROM_DATE) AS DATE,
	                UL.USER_LOGIN_ID AS EMAIL,
	                COUNT(*) AS COUNT
	            FROM MESSAGE M
	            JOIN USER_LOGIN UL ON UL.PARTY_ID = M.PARTY_ID_FROM
	            JOIN PARTY_RELATIONSHIP PR ON PR.PARTY_ID_TO = M.PARTY_ID_FROM
	                AND PR.ROLE_TYPE_ID_TO = 'PATIENT'
	            WHERE 1=1
	            AND (:fromDate IS NULL OR M.FROM_DATE >= CONCAT(:fromDate, ' 00:00:00'))
	            AND (:thruDate IS NULL OR M.FROM_DATE <= CONCAT(:thruDate, ' 23:59:59'))
	            GROUP BY DATE(M.FROM_DATE), UL.USER_LOGIN_ID
	        ) AS GROUPED_RESULTS
	        WHERE 1=1
	        AND (:search IS NULL OR
	             DATE LIKE CONCAT('%', :search, '%') OR
	             EMAIL LIKE CONCAT('%', :search, '%') OR
	             CAST(COUNT AS CHAR) LIKE CONCAT('%', :search, '%'))
	        """,
	        nativeQuery = true)
	Page<Object[]> findMessagesByDateAndPatientEmail(
	        @Param("search") String search,
	        @Param("fromDate") String fromDate,
	        @Param("thruDate") String thruDate,
	        Pageable pageable);
}
