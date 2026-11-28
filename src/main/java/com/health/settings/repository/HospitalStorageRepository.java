package com.health.settings.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.model.entity.HealthCarePartyImageDataResource;


public interface HospitalStorageRepository extends JpaRepository<HealthCarePartyImageDataResource, String>{
    
    //Hospital total storage consumption
    
    // ✅ New method for total hospital file size
    @Query(value = """
        SELECT 
            SUM(FILE_SIZE) AS TOTAL_FILE_SIZE 
        FROM ( 
            SELECT pidr.FILE_SIZE 
            FROM PARTY_RELATIONSHIP pr 
            JOIN PARTY_IMAGE_DATA_RESOURCE pidr ON pr.PARTY_ID_TO = pidr.PARTY_ID 
            WHERE pr.PARTY_ID_FROM = :parentId 

            UNION ALL 

            SELECT pidr.FILE_SIZE 
            FROM PARTY_RELATIONSHIP pr 
            JOIN HEALTH_CARE_PHYSICAL_EXAMINATION pidr ON pr.PARTY_ID_TO = pidr.PARTY_ID 
            WHERE pr.PARTY_ID_FROM = :parentId 

            UNION ALL 

            SELECT pidr.FILE_SIZE 
            FROM PARTY_RELATIONSHIP pr 
            JOIN HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE pidr ON pr.PARTY_ID_TO = pidr.PARTY_ID 
            WHERE pr.PARTY_ID_FROM = :parentId 
        ) AS FILE_SIZES
        """, nativeQuery = true)
    Long fetchTotalHospitalFileSize(@Param("parentId") String parentId);
    
    //Fetching Plan limit using plan name
    @Query(value = "SELECT PLAN_LIMIT FROM PLAN_LIMITS WHERE PLAN_NAME = :planName", nativeQuery = true)
    Integer findPlanLimitByPlanName(@Param("planName") String planName);

    
    //Check whether it is unlimited plan
    @Query(value = "SELECT IS_UNLIMITED FROM PLAN_LIMITS WHERE PLAN_NAME = :planName", nativeQuery = true)
    Boolean isUnlimitedPlan(@Param("planName") String planName);

    
    //Patient storage consumption list
    @Query(value = """
            SELECT * FROM (
                SELECT
                    CONCAT(p.FIRST_NAME, ' ', p.LAST_NAME) AS name,
                    ul.USER_LOGIN_ID AS email,
                    p.PARTY_ID AS patientId,
                    COALESCE(
                        (SELECT SUM(FILE_SIZE) FROM HEALTH_CARE_PHYSICAL_EXAMINATION WHERE PARTY_ID = p.PARTY_ID), 
                        0
                    ) + COALESCE(
                        (SELECT SUM(FILE_SIZE) FROM HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE WHERE PARTY_ID = p.PARTY_ID), 
                        0
                    ) AS storage,
                    (
                        SELECT MAX(hcvs.LAST_UPDATED_STAMP)
                        FROM HEALTH_CARE_VISIT hcv
                        JOIN HEALTH_CARE_VISIT_STATUS hcvs
                            ON hcv.HEALTH_CARE_VISIT_ID = hcvs.HEALTH_CARE_VISIT_ID
                        WHERE hcv.PARTY_ID = p.PARTY_ID
                          AND (:startDate IS NULL OR hcvs.LAST_UPDATED_STAMP BETWEEN :startDate AND :endDate)
                    ) AS lastVisitDate
                FROM (
                    SELECT PARTY_ID_TO AS PATIENT_ID
                    FROM PARTY_RELATIONSHIP
                    WHERE PARTY_ID_FROM = :parentId
                      AND ROLE_TYPE_ID_TO = 'PATIENT'

                    UNION ALL

                    SELECT pr.PARTY_ID_TO
                    FROM PARTY_RELATIONSHIP pr
                    INNER JOIN PARTY_RELATIONSHIP pu 
                        ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO 
                    WHERE pu.PARTY_ID_FROM = :parentId
                      AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER')  
                      AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
                ) AS patient_ids
                JOIN PERSON p ON p.PARTY_ID = patient_ids.PATIENT_ID
                JOIN USER_LOGIN ul ON ul.PARTY_ID = p.PARTY_ID
                WHERE (
                    :searchText IS NULL OR 
                    p.FIRST_NAME LIKE CONCAT('%', :searchText, '%') OR 
                    p.LAST_NAME LIKE CONCAT('%', :searchText, '%') OR
                    ul.USER_LOGIN_ID LIKE CONCAT('%', :searchText, '%') OR
                    CAST(p.PARTY_ID AS CHAR) LIKE CONCAT('%', :searchText, '%')
                )
                AND (
                    (SELECT SUM(FILE_SIZE) FROM HEALTH_CARE_PHYSICAL_EXAMINATION WHERE PARTY_ID = p.PARTY_ID) IS NOT NULL OR
                    (SELECT SUM(FILE_SIZE) FROM HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE WHERE PARTY_ID = p.PARTY_ID) IS NOT NULL
                )
                AND (
                    :startDate IS NULL OR :endDate IS NULL OR
                    EXISTS (
                        SELECT 1 FROM HEALTH_CARE_VISIT hcv
                        JOIN HEALTH_CARE_VISIT_STATUS hcvs
                            ON hcv.HEALTH_CARE_VISIT_ID = hcvs.HEALTH_CARE_VISIT_ID
                        WHERE hcv.PARTY_ID = p.PARTY_ID
                        AND hcvs.LAST_UPDATED_STAMP BETWEEN :startDate AND :endDate
                    )
                )
            ) AS patient_data
            ORDER BY
                CASE WHEN :sortOrder IS NULL THEN lastVisitDate END DESC,
                CASE WHEN :sortOrder = 'asc' THEN storage END ASC,
                CASE WHEN :sortOrder = 'desc' THEN storage END DESC
            """,
            countQuery = """
                SELECT COUNT(*) FROM (
                    SELECT p.PARTY_ID
                    FROM (
                        SELECT PARTY_ID_TO AS PATIENT_ID
                        FROM PARTY_RELATIONSHIP
                        WHERE PARTY_ID_FROM = :parentId
                          AND ROLE_TYPE_ID_TO = 'PATIENT'

                        UNION ALL

                        SELECT pr.PARTY_ID_TO
                        FROM PARTY_RELATIONSHIP pr
                        INNER JOIN PARTY_RELATIONSHIP pu 
                            ON pr.PARTY_ID_FROM = pu.PARTY_ID_TO 
                        WHERE pu.PARTY_ID_FROM = :parentId
                          AND pu.ROLE_TYPE_ID_TO IN ('DOCTOR', 'HOSPITAL-ADMIN', 'HOSPITAL-USER')  
                          AND pr.ROLE_TYPE_ID_TO = 'PATIENT'
                    ) AS patient_ids
                    JOIN PERSON p ON p.PARTY_ID = patient_ids.PATIENT_ID
                    JOIN USER_LOGIN ul ON ul.PARTY_ID = p.PARTY_ID
                    WHERE (
                        :searchText IS NULL OR 
                        p.FIRST_NAME LIKE CONCAT('%', :searchText, '%') OR 
                        p.LAST_NAME LIKE CONCAT('%', :searchText, '%') OR
                        ul.USER_LOGIN_ID LIKE CONCAT('%', :searchText, '%') OR
                        CAST(p.PARTY_ID AS CHAR) LIKE CONCAT('%', :searchText, '%')
                    )
                    AND (
                        (SELECT SUM(FILE_SIZE) FROM HEALTH_CARE_PHYSICAL_EXAMINATION WHERE PARTY_ID = p.PARTY_ID) IS NOT NULL OR
                        (SELECT SUM(FILE_SIZE) FROM HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE WHERE PARTY_ID = p.PARTY_ID) IS NOT NULL
                    )
                    AND (
                        :startDate IS NULL OR :endDate IS NULL OR
                        EXISTS (
                            SELECT 1 FROM HEALTH_CARE_VISIT hcv
                            JOIN HEALTH_CARE_VISIT_STATUS hcvs
                                ON hcv.HEALTH_CARE_VISIT_ID = hcvs.HEALTH_CARE_VISIT_ID
                            WHERE hcv.PARTY_ID = p.PARTY_ID
                            AND hcvs.LAST_UPDATED_STAMP BETWEEN :startDate AND :endDate
                        )
                    )
                ) AS count_data
            """,
            nativeQuery = true)
        Page<Object[]> fetchPatientStorage(
            @Param("parentId") String parentId,
            @Param("searchText") String searchText,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable,
            @Param("sortOrder") String sortOrder
        );
        // Physical examination 
        @Query(value = """
                SELECT DATA_RESOURCE_ID FROM HEALTH_CARE_PHYSICAL_EXAMINATION 
                WHERE PARTY_ID IN (:partyId) AND DATA_RESOURCE_ID IS NOT NULL
                """, nativeQuery = true)
        List<String> findPhysicalDataResourceIdsBypartyId(@Param("partyId") List<String> partyId);
        
        // Attach file
        @Query(value = """
            SELECT DATA_RESOURCE_ID FROM HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE 
            WHERE PARTY_ID IN (:partyId) AND DATA_RESOURCE_ID IS NOT NULL
            """, nativeQuery = true)
        List<String> findAttachDataResourceIdsBypartyId(@Param("partyId") List<String> partyId);

        
}