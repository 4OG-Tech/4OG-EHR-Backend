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
public interface AdminAccountStatisticsRepository extends JpaRepository<Party, String> {

    @Query(value = """
            SELECT
                DATE(CREATED_STAMP) AS createdOn,
                COUNT(*) AS accountsCreated
            FROM USER_LOGIN
            WHERE (:country IS NULL OR MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            GROUP BY DATE(CREATED_STAMP)
            ORDER BY DATE(CREATED_STAMP) DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT DATE(CREATED_STAMP))
            FROM USER_LOGIN
            WHERE (:country IS NULL OR MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            """,
            nativeQuery = true)
    Page<Object[]> findAccountStats(
            @Param("country") String country,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            Pageable pageable);

    @Query(value = """
            SELECT
                DATE(CREATED_STAMP) AS createdOn,
                COUNT(*) AS accountsCreated
            FROM USER_LOGIN
            WHERE (:country IS NULL OR MOBILE_COUNTRY_CODE = :country)
              AND (:fromDate IS NULL OR CREATED_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
              AND (:toDate IS NULL OR CREATED_STAMP <= CONCAT(:toDate, ' 23:59:59'))
            GROUP BY DATE(CREATED_STAMP)
            ORDER BY DATE(CREATED_STAMP) DESC
            """,
            nativeQuery = true)
    List<Object[]> findAccountStatsForExport(
            @Param("country") String country,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate);
}
