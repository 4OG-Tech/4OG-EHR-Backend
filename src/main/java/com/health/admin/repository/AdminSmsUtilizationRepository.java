package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.Party;

@Repository
public interface AdminSmsUtilizationRepository extends JpaRepository<Party, String> {

    @Query(value = """
            SELECT
                HCSC.PARTY_ID_FROM,
                PG.GROUP_NAME,
                HCSC.SUBSCRIPTION_PLAN,
                (SELECT COUNT(DISTINCT P.PARTY_ID)
                 FROM USER_ROLE UR
                 LEFT JOIN PARTY P ON UR.USER_PARTY_ID = P.PARTY_ID
                 WHERE UR.PARENT_PARTY_ID = PG.PARTY_ID
                 AND P.STATUS_ID != 'PARTY_CANCELLED') AS PARTY_COUNT,
                HCSC.SMS_COUNT,
                HCSC.SMS_LIMIT
            FROM PARTY_GROUP PG
            JOIN HEALTH_CARE_SMS_COUNT HCSC ON PG.PARTY_ID = HCSC.PARTY_ID_FROM
            JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PG.PARTY_ID = PSP.PARTY_ID
            WHERE PSP.SUBSCRIPTION_STATUS = 'active'
              AND (:search IS NULL OR PG.GROUP_NAME LIKE CONCAT('%', :search, '%'))
            ORDER BY HCSC.SMS_COUNT DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT HCSC.PARTY_ID_FROM)
            FROM PARTY_GROUP PG
            JOIN HEALTH_CARE_SMS_COUNT HCSC ON PG.PARTY_ID = HCSC.PARTY_ID_FROM
            JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PG.PARTY_ID = PSP.PARTY_ID
            WHERE PSP.SUBSCRIPTION_STATUS = 'active'
              AND (:search IS NULL OR PG.GROUP_NAME LIKE CONCAT('%', :search, '%'))
            """,
            nativeQuery = true)
    Page<Object[]> findSmsUtilization(
            @Param("search") String search,
            Pageable pageable);

    @Query(value = """
            SELECT
                HCSC.PARTY_ID_FROM,
                PG.GROUP_NAME,
                HCSC.SUBSCRIPTION_PLAN,
                (SELECT COUNT(DISTINCT P.PARTY_ID)
                 FROM USER_ROLE UR
                 LEFT JOIN PARTY P ON UR.USER_PARTY_ID = P.PARTY_ID
                 WHERE UR.PARENT_PARTY_ID = PG.PARTY_ID
                 AND P.STATUS_ID != 'PARTY_CANCELLED') AS PARTY_COUNT,
                HCSC.SMS_COUNT,
                HCSC.SMS_LIMIT
            FROM PARTY_GROUP PG
            JOIN HEALTH_CARE_SMS_COUNT HCSC ON PG.PARTY_ID = HCSC.PARTY_ID_FROM
            JOIN PARTY_SUBSCRIPTION_PLAN PSP ON PG.PARTY_ID = PSP.PARTY_ID
            WHERE PSP.SUBSCRIPTION_STATUS = 'active'
              AND (:search IS NULL OR PG.GROUP_NAME LIKE CONCAT('%', :search, '%'))
            ORDER BY HCSC.SMS_COUNT DESC
            """, nativeQuery = true)
    List<Object[]> findSmsUtilizationForExport(@Param("search") String search);

    @Modifying
    @Transactional
    @Query(value = "UPDATE HEALTH_CARE_SMS_COUNT SET SMS_COUNT = 0 WHERE PARTY_ID_FROM = :orgId",
            nativeQuery = true)
    int resetSmsCount(@Param("orgId") String orgId);
}
