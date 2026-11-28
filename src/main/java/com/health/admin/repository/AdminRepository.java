package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareAudit;

@Repository
public interface AdminRepository extends JpaRepository<HealthCareAudit, String> {

    @Query(value = """
            SELECT
                DATE_FORMAT(A.TIME_STAMP, '%Y-%m-%d %H:%i') AS dateTime,
                A.TYPE AS type,
                A.ACTION AS action,
                CONCAT(COALESCE(PF.FIRST_NAME, ''), ' ', COALESCE(PF.LAST_NAME, '')) AS userFullName,
                CONCAT(COALESCE(PT.FIRST_NAME, ''), ' ', COALESCE(PT.LAST_NAME, '')) AS patientFullName,
                A.DESCRIPTION AS description
            FROM HEALTH_CARE_AUDIT A
            LEFT JOIN PERSON PF ON A.PARTY_ID_FROM = PF.PARTY_ID
            LEFT JOIN PERSON PT ON A.PARTY_ID_TO = PT.PARTY_ID
            WHERE
                (:partyId IS NULL OR A.PARENT_ID = :partyId)
                AND (:type IS NULL OR A.TYPE = :type)
                AND (:action IS NULL OR A.ACTION = :action)
                AND (:fromDate IS NULL OR A.TIME_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
                AND (:toDate IS NULL OR A.TIME_STAMP <= CONCAT(:toDate, ' 23:59:59'))
                AND (:search IS NULL
                    OR CONCAT(COALESCE(PF.FIRST_NAME, ''), ' ', COALESCE(PF.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR CONCAT(COALESCE(PT.FIRST_NAME, ''), ' ', COALESCE(PT.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR A.DESCRIPTION LIKE CONCAT('%', :search, '%')
                    OR A.TYPE LIKE CONCAT('%', :search, '%')
                    OR A.ACTION LIKE CONCAT('%', :search, '%')
                )
            ORDER BY A.TIME_STAMP DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM HEALTH_CARE_AUDIT A
            WHERE
                (:partyId IS NULL OR A.PARENT_ID = :partyId)
                AND (:type IS NULL OR A.TYPE = :type)
                AND (:action IS NULL OR A.ACTION = :action)
                AND (:fromDate IS NULL OR A.TIME_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
                AND (:toDate IS NULL OR A.TIME_STAMP <= CONCAT(:toDate, ' 23:59:59'))
                AND (:search IS NULL
                    OR A.DESCRIPTION LIKE CONCAT('%', :search, '%')
                    OR A.TYPE LIKE CONCAT('%', :search, '%')
                    OR A.ACTION LIKE CONCAT('%', :search, '%')
                )
            """,
            nativeQuery = true)
    Page<Object[]> findAllAuditRecords(
            @Param("partyId") String partyId,
            @Param("search") String search,
            @Param("type") String type,
            @Param("action") String action,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate,
            Pageable pageable);

    @Query(value = """
            SELECT
                DATE_FORMAT(A.TIME_STAMP, '%Y-%m-%d %H:%i') AS dateTime,
                A.TYPE AS type,
                A.ACTION AS action,
                CONCAT(COALESCE(PF.FIRST_NAME, ''), ' ', COALESCE(PF.LAST_NAME, '')) AS userFullName,
                CONCAT(COALESCE(PT.FIRST_NAME, ''), ' ', COALESCE(PT.LAST_NAME, '')) AS patientFullName,
                A.DESCRIPTION AS description
            FROM HEALTH_CARE_AUDIT A
            LEFT JOIN PERSON PF ON A.PARTY_ID_FROM = PF.PARTY_ID
            LEFT JOIN PERSON PT ON A.PARTY_ID_TO = PT.PARTY_ID
            WHERE
                (:partyId IS NULL OR A.PARENT_ID = :partyId)
                AND (:type IS NULL OR A.TYPE = :type)
                AND (:action IS NULL OR A.ACTION = :action)
                AND (:fromDate IS NULL OR A.TIME_STAMP >= CONCAT(:fromDate, ' 00:00:00'))
                AND (:toDate IS NULL OR A.TIME_STAMP <= CONCAT(:toDate, ' 23:59:59'))
                AND (:search IS NULL
                    OR CONCAT(COALESCE(PF.FIRST_NAME, ''), ' ', COALESCE(PF.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR CONCAT(COALESCE(PT.FIRST_NAME, ''), ' ', COALESCE(PT.LAST_NAME, '')) LIKE CONCAT('%', :search, '%')
                    OR A.DESCRIPTION LIKE CONCAT('%', :search, '%')
                    OR A.TYPE LIKE CONCAT('%', :search, '%')
                    OR A.ACTION LIKE CONCAT('%', :search, '%')
                )
            ORDER BY A.TIME_STAMP DESC
            """, nativeQuery = true)
    List<Object[]> findAllAuditRecordsForExport(
            @Param("partyId") String partyId,
            @Param("search") String search,
            @Param("type") String type,
            @Param("action") String action,
            @Param("fromDate") String fromDate,
            @Param("toDate") String toDate);
}
