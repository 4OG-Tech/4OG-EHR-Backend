package com.health.admin.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PartyGroup;

@Repository
public interface AdminStorageRepository extends JpaRepository<PartyGroup, String> {

	@Query(value = """
	        SELECT 
	            COUNT(*) OVER() AS TOTAL_ROWS,
	            PG.GROUP_NAME AS ORGANIZATION_NAME,
	            MAX(PFP.FEATURE_ID) AS PLAN,
	            PG.PARTY_ID,
	            COALESCE(FU.USED_IN_GB, 0) AS USED_IN_GB,
	            COALESCE(COUNT(DISTINCT PFP.PARTY_ID_TO), 0) AS ACTIVE_USER_COUNT
	        FROM PARTY_GROUP PG
	        JOIN PARTY_FEATURE_PRICE PFP ON PG.PARTY_ID = PFP.PARTY_ID_FROM
	        LEFT JOIN (
	            SELECT 
	                pr.PARTY_ID_FROM AS PARTY_ID,
	                (SUM(COALESCE(pidr.FILE_SIZE, 0)) / 1073741824.0) +
	                (SUM(COALESCE(hcp.FILE_SIZE, 0)) / 1073741824.0) +
	                (SUM(COALESCE(hcpr.FILE_SIZE, 0)) / 1073741824.0) AS USED_IN_GB
	            FROM PARTY_RELATIONSHIP pr
	            LEFT JOIN PARTY_IMAGE_DATA_RESOURCE pidr ON pr.PARTY_ID_TO = pidr.PARTY_ID
	            LEFT JOIN HEALTH_CARE_PHYSICAL_EXAMINATION hcp ON pr.PARTY_ID_TO = hcp.PARTY_ID
	            LEFT JOIN HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE hcpr ON pr.PARTY_ID_TO = hcpr.PARTY_ID
	            GROUP BY pr.PARTY_ID_FROM
	        ) FU ON PG.PARTY_ID = FU.PARTY_ID
	        WHERE 1=1
	        AND (:hospitalPartyId IS NULL OR PG.PARTY_ID = :hospitalPartyId)
	        GROUP BY PG.PARTY_ID, PG.GROUP_NAME, FU.USED_IN_GB
	        ORDER BY USED_IN_GB DESC
	        """, 
	        countQuery = """
	        SELECT COUNT(DISTINCT PG.PARTY_ID)
	        FROM PARTY_GROUP PG
	        JOIN PARTY_FEATURE_PRICE PFP ON PG.PARTY_ID = PFP.PARTY_ID_FROM
	        WHERE 1=1
	        AND (:hospitalPartyId IS NULL OR PG.PARTY_ID = :hospitalPartyId)
	        """,
	        nativeQuery = true)
	Page<Object[]> findAllHospitalStorage(
	        @Param("hospitalPartyId") String hospitalPartyId,
	        Pageable pageable);

    @Query(value = """
            SELECT 
                PG.GROUP_NAME AS ORGANIZATION_NAME,
                MAX(PFP.FEATURE_ID) AS PLAN,
                PG.PARTY_ID,
                COALESCE(FU.USED_IN_GB, 0) AS USED_IN_GB,
                COALESCE(COUNT(DISTINCT PFP.PARTY_ID_TO), 0) AS ACTIVE_USER_COUNT
            FROM PARTY_GROUP PG
            JOIN PARTY_FEATURE_PRICE PFP ON PG.PARTY_ID = PFP.PARTY_ID_FROM
            LEFT JOIN (
                SELECT 
                    pr.PARTY_ID_FROM AS PARTY_ID,
                    (SUM(COALESCE(pidr.FILE_SIZE, 0)) / 1073741824.0) +
                    (SUM(COALESCE(hcp.FILE_SIZE, 0)) / 1073741824.0) +
                    (SUM(COALESCE(hcpr.FILE_SIZE, 0)) / 1073741824.0) AS USED_IN_GB
                FROM PARTY_RELATIONSHIP pr
                LEFT JOIN PARTY_IMAGE_DATA_RESOURCE pidr ON pr.PARTY_ID_TO = pidr.PARTY_ID
                LEFT JOIN HEALTH_CARE_PHYSICAL_EXAMINATION hcp ON pr.PARTY_ID_TO = hcp.PARTY_ID
                LEFT JOIN HEALTH_CARE_PARTY_IMAGE_DATA_RESOURCE hcpr ON pr.PARTY_ID_TO = hcpr.PARTY_ID
                GROUP BY pr.PARTY_ID_FROM
            ) FU ON PG.PARTY_ID = FU.PARTY_ID
            WHERE 1=1
            AND (:hospitalPartyId IS NULL OR PG.PARTY_ID = :hospitalPartyId)
            GROUP BY PG.PARTY_ID, PG.GROUP_NAME, FU.USED_IN_GB
            ORDER BY USED_IN_GB DESC
            """, nativeQuery = true)
    List<Object[]> findAllHospitalStorageForExport(
            @Param("hospitalPartyId") String hospitalPartyId);
            
    @Query(value = """
            SELECT PG.PARTY_ID, PG.GROUP_NAME
            FROM PARTY_GROUP PG
            WHERE PG.GROUP_NAME IS NOT NULL
            AND TRIM(PG.GROUP_NAME) != ''
            AND (:search IS NULL OR LOWER(PG.GROUP_NAME) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY PG.GROUP_NAME
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> searchHospitals(@Param("search") String search);
}