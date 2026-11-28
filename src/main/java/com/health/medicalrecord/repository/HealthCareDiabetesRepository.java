package com.health.medicalrecord.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareDiabetes;

@Repository
public interface HealthCareDiabetesRepository  extends JpaRepository<HealthCareDiabetes, String>{
	
	boolean existsByHealthCareVisitId(String visitId);

	Optional<HealthCareDiabetes> findByHealthCareVisitId(String healthCareVisitId);
	
	@Query(value = """
            SELECT 
                DATE_FORMAT(t.CREATED_STAMP, '%d %b ''%y') AS MONTH_NAME,
                CAST(t.FASTING_GLUCOSE AS DECIMAL(10,2)),
                CAST(t.POST_PRANDIAL_GLUCOSE AS DECIMAL(10,2)),
                CAST(t.HBA1C_RESULT AS DECIMAL(10,2))
            FROM 
                HEALTH_CARE_DIABETES t
            INNER JOIN (
                SELECT 
                    DATE(CREATED_STAMP) AS date_only,
                    MAX(CREATED_STAMP) AS max_timestamp
                FROM 
                    HEALTH_CARE_DIABETES
                WHERE 
                    PARTY_ID = :partyId
                    AND (
                        (FASTING_GLUCOSE IS NOT NULL AND FASTING_GLUCOSE != '')
                        OR (POST_PRANDIAL_GLUCOSE IS NOT NULL AND POST_PRANDIAL_GLUCOSE != '')
                        OR (HBA1C_RESULT IS NOT NULL AND HBA1C_RESULT != '')
                    )
                GROUP BY DATE(CREATED_STAMP)
            ) latest ON DATE(t.CREATED_STAMP) = latest.date_only AND t.CREATED_STAMP = latest.max_timestamp
            WHERE 
                t.PARTY_ID = :partyId
                AND (
                    (t.FASTING_GLUCOSE IS NOT NULL AND t.FASTING_GLUCOSE != '')
                    OR (t.POST_PRANDIAL_GLUCOSE IS NOT NULL AND t.POST_PRANDIAL_GLUCOSE != '')
                    OR (t.HBA1C_RESULT IS NOT NULL AND t.HBA1C_RESULT != '')
                )
            ORDER BY t.CREATED_STAMP ASC
            """, nativeQuery = true)
    List<Object[]> getDiabetesTrends(@Param("partyId") String partyId);

	
	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCareDiabetes h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);


	
}
