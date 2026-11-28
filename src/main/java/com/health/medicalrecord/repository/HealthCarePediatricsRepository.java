package com.health.medicalrecord.repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.medicalrecord.dto.BmiComparisonProjection;
import com.health.medicalrecord.dto.HeadCircumferenceComparisonProjection;
import com.health.medicalrecord.dto.HeightMonthlyProjection;
import com.health.medicalrecord.dto.WeightComparisonProjection;
import com.health.medicalrecord.dto.WhoGrowthForHeightAndWeight;
import com.health.model.entity.HealthCarePediatrics;

import jakarta.transaction.Transactional;

@Repository
public interface HealthCarePediatricsRepository extends JpaRepository<HealthCarePediatrics, String> {
	
	
	boolean existsByHealthCareVisitId(String visitId);
	
	@Query(value = "SELECT DESCRIPTION, RESULT, RESULT_UNIT " +
            "FROM HEALTH_CARE_RESULTS " +
            "WHERE DESCRIPTION = :description " +
            "AND HEALTH_CARE_VISIT_ID = :visitId " +
            "ORDER BY FROM_DATE DESC", 
    nativeQuery = true)
	List<Object[]> findvisitRaw(@Param("description") String description,@Param("visitId") String visitId);

	Optional<HealthCarePediatrics> findByHealthCareVisitId(String visitId);
	
	
	@Query(value = """
		    SELECT PARTY_ID, BIRTH_DATE, GENDER
		    FROM PERSON
		    WHERE PARTY_ID = :partyId
		    """, nativeQuery = true)
		Map<String, Object> getPersonInfo(@Param("partyId") String partyId);

	
//	@Query(value = """
//		    WITH months AS (
//		        SELECT 0 AS month UNION ALL 
//		        SELECT 1 UNION ALL 
//		        SELECT 2 UNION ALL 
//		        SELECT 3 UNION ALL 
//		        SELECT 4 UNION ALL 
//		        SELECT 5 UNION ALL 
//		        SELECT 6
//		    ),
//		    raw_weights AS (
//		        SELECT
//		            r.PARTY_ID,
//		            r.RESULT_UNIT,
//		            CAST(r.RESULT AS DECIMAL(5,2)) AS ORIGINAL_WEIGHT,
//		            CASE 
//		                WHEN LOWER(r.RESULT_UNIT) = 'pounds' THEN CAST(r.RESULT AS DECIMAL(5,2)) * 0.453592
//		                ELSE CAST(r.RESULT AS DECIMAL(5,2))
//		            END AS KG_WEIGHT,
//		            r.FROM_DATE
//		        FROM HEALTH_CARE_RESULTS r
//		        WHERE r.DESCRIPTION = 'Weight'
//		          AND r.FROM_DATE >= :birthDate
//		          AND r.PARTY_ID = :partyId
//		    ),
//		    weight_with_age AS (
//		        SELECT
//		            rw.*,
//		            TIMESTAMPDIFF(MONTH, :birthDate, rw.FROM_DATE) AS AGE_MONTHS
//		        FROM raw_weights rw
//		        WHERE TIMESTAMPDIFF(MONTH, :birthDate, rw.FROM_DATE) BETWEEN 0 AND 6
//		    ),
//		    latest_weight_per_month AS (
//		        SELECT w.*
//		        FROM (
//		            SELECT *,
//		              ROW_NUMBER() OVER (PARTITION BY AGE_MONTHS ORDER BY FROM_DATE DESC) AS rn
//		            FROM weight_with_age w
//		        ) w
//		        WHERE w.rn = 1
//		    ),
//		    who_data AS (
//		        SELECT
//		            m.month,
//		            wz.MEDIAN AS who_weight,
//		            wz.L,
//		            wz.M,
//		            wz.S
//		        FROM months m
//		        LEFT JOIN WEIGHT_FOR_AGE_ZSCORE wz
//		          ON wz.MONTH = m.month AND wz.GENDER = :gender
//		    ),
//		    final_result AS (
//		        SELECT
//		            wd.month,
//		            wd.who_weight,
//		            lw.KG_WEIGHT AS patient_weight_kg,
//		            lw.ORIGINAL_WEIGHT AS original_weight,
//		            lw.RESULT_UNIT,
//		            lw.KG_WEIGHT AS weight_kg,
//		            CASE 
//		                WHEN lw.KG_WEIGHT IS NULL THEN NULL
//		                WHEN wd.L = 0 THEN ROUND(LOG(lw.KG_WEIGHT / wd.M) / wd.S, 2)
//		                ELSE ROUND(((POWER((lw.KG_WEIGHT / wd.M), wd.L)) - 1) / (wd.L * wd.S), 2)
//		            END AS WAZ_SCORE
//		        FROM who_data wd
//		        LEFT JOIN latest_weight_per_month lw
//		          ON wd.month = lw.AGE_MONTHS
//		    )
//		    SELECT 
//		        month,
//		        ROUND(who_weight, 2) AS who_weight,
//		        original_weight,
//		        RESULT_UNIT,
//		        ROUND(patient_weight_kg, 8) AS patient_weight_kg,
//		        WAZ_SCORE AS weightForAgeZScore
//		    FROM final_result
//		    ORDER BY month
//		    """, nativeQuery = true)
//		List<WeightForAgeZScoreProjection> getWeightForAgeZScoreByPartyId(
//		    @Param("partyId") String partyId,
//		    @Param("birthDate") Date birthDate,
//		    @Param("gender") String gender);
//	
//	
//	@Query(value = """
//		    WITH months AS (
//		        SELECT 0 AS month UNION ALL 
//		        SELECT 1 UNION ALL 
//		        SELECT 2 UNION ALL 
//		        SELECT 3 UNION ALL 
//		        SELECT 4 UNION ALL 
//		        SELECT 5 UNION ALL 
//		        SELECT 6
//		    ),
//		    raw_heights AS (
//		        SELECT
//		            r.PARTY_ID,
//		            r.RESULT_UNIT,
//		            CAST(r.RESULT AS DECIMAL(5,2)) AS ORIGINAL_HEIGHT,
//		            CASE 
//		                WHEN LOWER(r.RESULT_UNIT) = 'inches' THEN CAST(r.RESULT AS DECIMAL(5,2)) * 2.54
//		                ELSE CAST(r.RESULT AS DECIMAL(5,2))
//		            END AS CM_HEIGHT,
//		            r.FROM_DATE
//		        FROM HEALTH_CARE_RESULTS r
//		        WHERE r.DESCRIPTION = 'Height'
//		          AND r.FROM_DATE >= :birthDate
//		          AND r.PARTY_ID = :partyId
//		    ),
//		    height_with_age AS (
//		        SELECT
//		            rh.*,
//		            TIMESTAMPDIFF(MONTH, :birthDate, rh.FROM_DATE) AS AGE_MONTHS
//		        FROM raw_heights rh
//		        WHERE TIMESTAMPDIFF(MONTH, :birthDate, rh.FROM_DATE) BETWEEN 0 AND 6
//		    ),
//		    latest_height_per_month AS (
//		        SELECT h.*
//		        FROM (
//		            SELECT *,
//		                ROW_NUMBER() OVER (PARTITION BY AGE_MONTHS ORDER BY FROM_DATE DESC) AS rn
//		            FROM height_with_age h
//		        ) h
//		        WHERE h.rn = 1
//		    ),
//		    who_data AS (
//		        SELECT
//		            m.month,
//		            hz.MEDIAN AS who_height,
//		            hz.L,
//		            hz.M,
//		            hz.S
//		        FROM months m
//		        LEFT JOIN HEIGHT_FOR_AGE_ZSCORE hz
//		            ON hz.MONTH = m.month AND hz.GENDER = :gender
//		    ),
//		    final_result AS (
//		        SELECT
//		            hd.month,
//		            hd.who_height,
//		            lh.CM_HEIGHT AS patient_height_cm,
//		            lh.ORIGINAL_HEIGHT AS original_height,
//		            lh.RESULT_UNIT,
//		            lh.CM_HEIGHT AS height_cm,
//		            CASE 
//		                WHEN lh.CM_HEIGHT IS NULL THEN NULL
//		                WHEN hd.L = 0 THEN ROUND(LOG(lh.CM_HEIGHT / hd.M) / hd.S, 2)
//		                ELSE ROUND(((POWER((lh.CM_HEIGHT / hd.M), hd.L)) - 1) / (hd.L * hd.S), 2)
//		            END AS heightForAgeZScore
//		        FROM who_data hd
//		        LEFT JOIN latest_height_per_month lh
//		            ON hd.month = lh.AGE_MONTHS
//		    )
//		    SELECT 
//		        month,
//		        ROUND(who_height, 2) AS who_height,
//		        original_height,
//		        RESULT_UNIT,
//		        ROUND(patient_height_cm, 2) AS patient_height_cm,
//		        heightForAgeZScore
//		    FROM final_result
//		    ORDER BY month
//		    """, nativeQuery = true)
//		List<HeightForAgeZScoreProjection> getHeightForAgeZScoreByPartyId(
//		    @Param("partyId") String partyId,
//		    @Param("birthDate") Date birthDate,
//		    @Param("gender") String gender);
//	
//	@Query(value = """
//		    WITH months AS (
//		        SELECT 0 AS month UNION ALL SELECT 1 UNION ALL SELECT 2 
//		        UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6
//		    ),
//		    raw_bmi AS (
//		        SELECT
//		            r.PARTY_ID,
//		            r.RESULT_UNIT,
//		            CAST(r.RESULT AS DECIMAL(5,2)) AS ORIGINAL_BMI,
//		            CAST(r.RESULT AS DECIMAL(5,2)) AS BMI_VALUE,
//		            r.FROM_DATE
//		        FROM HEALTH_CARE_RESULTS r
//		        WHERE r.DESCRIPTION = 'BMI'
//		          AND r.FROM_DATE >= :birthDate
//		          AND r.PARTY_ID = :partyId
//		    ),
//		    bmi_with_age AS (
//		        SELECT
//		            rb.*,
//		            TIMESTAMPDIFF(MONTH, :birthDate, rb.FROM_DATE) AS AGE_MONTHS
//		        FROM raw_bmi rb
//		        WHERE TIMESTAMPDIFF(MONTH, :birthDate, rb.FROM_DATE) BETWEEN 0 AND 6
//		    ),
//		    latest_bmi_per_month AS (
//		        SELECT b.*
//		        FROM (
//		            SELECT *,
//		                ROW_NUMBER() OVER (PARTITION BY AGE_MONTHS ORDER BY FROM_DATE DESC) AS rn
//		            FROM bmi_with_age
//		        ) b
//		        WHERE b.rn = 1
//		    ),
//		    who_bmi AS (
//		        SELECT
//		            m.month,
//		            wz.MEDIAN AS who_bmi,
//		            wz.L,
//		            wz.M,
//		            wz.S
//		        FROM months m
//		        LEFT JOIN BMI_FOR_AGE_ZSCORE wz
//		            ON wz.MONTH = m.month AND wz.GENDER = :gender
//		    ),
//		    final_result AS (
//		        SELECT
//		            wb.month,
//		            wb.who_bmi,
//		            lb.BMI_VALUE AS patient_bmi,
//		            lb.ORIGINAL_BMI,
//		            lb.RESULT_UNIT,
//		            CASE 
//		                WHEN lb.BMI_VALUE IS NULL THEN NULL
//		                WHEN wb.L = 0 THEN ROUND(LOG(lb.BMI_VALUE / wb.M) / wb.S, 2)
//		                ELSE ROUND(((POWER((lb.BMI_VALUE / wb.M), wb.L)) - 1) / (wb.L * wb.S), 2)
//		            END AS bmiForAgeZScore
//		        FROM who_bmi wb
//		        LEFT JOIN latest_bmi_per_month lb
//		            ON wb.month = lb.AGE_MONTHS
//		    )
//		    SELECT 
//		        month,
//		        ROUND(who_bmi, 2) AS who_bmi,
//		        ORIGINAL_BMI,
//		        RESULT_UNIT,
//		        ROUND(patient_bmi, 2) AS patient_bmi,
//		        bmiForAgeZScore
//		    FROM final_result
//		    ORDER BY month
//		    """, nativeQuery = true)
//		List<BmiForAgeZScoreProjection> getBmiForAgeZScoreByPartyId(
//		    @Param("partyId") String partyId,
//		    @Param("birthDate") Date birthDate,
//		    @Param("gender") String gender);
//	
//	
//	@Query(value = """
//		    WITH months AS (
//		        SELECT 0 AS month UNION ALL 
//		        SELECT 1 UNION ALL 
//		        SELECT 2 UNION ALL 
//		        SELECT 3 UNION ALL 
//		        SELECT 4 UNION ALL 
//		        SELECT 5 UNION ALL 
//		        SELECT 6
//		    ),
//		    raw_head_circumference AS (
//		        SELECT
//		            r.PARTY_ID,
//		            r.RESULT_UNIT,
//		            CAST(r.RESULT AS DECIMAL(5,2)) AS ORIGINAL_HEAD,
//		            CASE
//		                WHEN LOWER(r.RESULT_UNIT) = 'inches' THEN ROUND(CAST(r.RESULT AS DECIMAL(5,2)) * 2.54, 2)
//		                ELSE ROUND(CAST(r.RESULT AS DECIMAL(5,2)), 2)
//		            END AS HEAD_VALUE_CM,
//		            r.FROM_DATE
//		        FROM HEALTH_CARE_RESULTS r
//		        WHERE r.DESCRIPTION = 'Head Circumference'
//		          AND r.FROM_DATE >= :birthDate
//		          AND r.PARTY_ID = :partyId
//		          AND r.RESULT IS NOT NULL
//		    ),
//		    head_with_age AS (
//		        SELECT
//		            rh.*,
//		            TIMESTAMPDIFF(MONTH, :birthDate, rh.FROM_DATE) AS AGE_MONTHS
//		        FROM raw_head_circumference rh
//		        WHERE TIMESTAMPDIFF(MONTH, :birthDate, rh.FROM_DATE) BETWEEN 0 AND 6
//		    ),
//		    latest_head_per_month AS (
//		        SELECT h.*
//		        FROM (
//		            SELECT *,
//		                ROW_NUMBER() OVER (PARTITION BY AGE_MONTHS ORDER BY FROM_DATE DESC) AS rn
//		            FROM head_with_age
//		        ) h
//		        WHERE h.rn = 1
//		    ),
//		    who_head AS (
//		        SELECT
//		            m.month,
//		            z.MEDIAN AS who_head_cm,
//		            z.L,
//		            z.M,
//		            z.S
//		        FROM months m
//		        LEFT JOIN HEAD_CIRCUMFERENCE_FOR_AGE_ZSCORE z
//		            ON z.MONTH = m.month AND z.GENDER = :gender
//		    ),
//		    final_result AS (
//		        SELECT
//		            wh.month,
//		            wh.who_head_cm,
//		            lh.HEAD_VALUE_CM AS patient_head_cm,
//		            lh.ORIGINAL_HEAD,
//		            lh.RESULT_UNIT,
//		            CASE
//		                WHEN lh.HEAD_VALUE_CM IS NULL THEN NULL
//		                WHEN wh.L = 0 THEN ROUND(LOG(lh.HEAD_VALUE_CM / wh.M) / wh.S, 2)
//		                ELSE ROUND(((POWER((lh.HEAD_VALUE_CM / wh.M), wh.L)) - 1) / (wh.L * wh.S), 2)
//		            END AS headCircumferenceForAgeZScore
//		        FROM who_head wh
//		        LEFT JOIN latest_head_per_month lh
//		            ON wh.month = lh.AGE_MONTHS
//		    )
//		    SELECT
//		        month,
//		        ROUND(who_head_cm, 2) AS who_head_cm,
//		        ORIGINAL_HEAD,
//		        RESULT_UNIT,
//		        ROUND(patient_head_cm, 2) AS patient_head_cm,
//		        headCircumferenceForAgeZScore
//		    FROM final_result
//		    ORDER BY month
//		    """, nativeQuery = true)
//		List<HeadCircumferenceForAgeZScoreProjection> getHeadCircumferenceForAgeZScoreFirstSixMonths(
//		    @Param("partyId") String partyId,
//		    @Param("birthDate") Date birthDate,
//		    @Param("gender") String gender);
	
	@Query(value = """
		    WITH MONTHLY_WEIGHTS AS (
		        SELECT 
		            HCR.*,
		            DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') AS YM,
		            ROW_NUMBER() OVER (PARTITION BY DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') ORDER BY HCR.FROM_DATE DESC) AS RN
		        FROM HEALTH_CARE_RESULTS HCR
		        WHERE HCR.DESCRIPTION = 'Weight'
		          AND HCR.PARTY_ID = :partyId
		    )
		    SELECT 
		        TIMESTAMPDIFF(MONTH, :birthDate, MW.FROM_DATE) AS month,
		        COALESCE(
		            CASE 
		                WHEN MW.RESULT_UNIT = 'pounds' THEN ROUND(CAST(MW.RESULT AS DECIMAL(5,2)) * 0.453592, 2)
		                ELSE CAST(MW.RESULT AS DECIMAL(5,2))
		            END,
		            0
		        ) AS weightValue,
		        COALESCE(Z.MEDIAN, 0) AS whoWeight
		    FROM MONTHLY_WEIGHTS MW
		    LEFT JOIN WEIGHT_FOR_AGE_ZSCORE Z
		        ON Z.MONTH = TIMESTAMPDIFF(MONTH, :birthDate, MW.FROM_DATE)
		       AND Z.GENDER = :gender
		    WHERE MW.RN = 1  
		    ORDER BY MW.FROM_DATE
		    """, nativeQuery = true)
	
			List<WeightComparisonProjection> getWeightComparisonData(
		        @Param("partyId") String partyId,
		        @Param("birthDate") Date birthDate,
		        @Param("gender") String gender
			);
	
	
	// HEIGHT FOR AGE 
	@Query(value = """
	        WITH MONTHLY_HEIGHTS AS (
	            SELECT 
	                HCR.*,
	                DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') AS YM,
	                ROW_NUMBER() OVER (
	                    PARTITION BY DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') 
	                    ORDER BY HCR.FROM_DATE DESC
	                ) AS RN
	            FROM HEALTH_CARE_RESULTS HCR
	            WHERE HCR.DESCRIPTION = 'Height'
	              AND HCR.PARTY_ID = :partyId
	        )
	        SELECT 
	            TIMESTAMPDIFF(MONTH, :birthDate, MH.FROM_DATE) AS month,
	            COALESCE(
	                CASE 
	                    WHEN LOWER(MH.RESULT_UNIT) = 'inches' THEN ROUND(CAST(MH.RESULT AS DECIMAL(5,2)) * 2.54, 2)
	                    WHEN LOWER(MH.RESULT_UNIT) = 'ft-in' THEN ROUND(
	                        (CAST(SUBSTRING_INDEX(MH.RESULT, '''', 1) AS DECIMAL(5,2)) * 30.48) +  
	                        (CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(MH.RESULT, '''', -1), '\"', 1) AS DECIMAL(5,2)) * 2.54), 2)
	                    WHEN LOWER(MH.RESULT_UNIT) = 'cm' THEN ROUND(CAST(MH.RESULT AS DECIMAL(5,2)), 2)
	                    ELSE NULL
	                END,
	                0
	            ) AS heightCm,
	            COALESCE(HZ.MEDIAN, 0) AS whoHeight
	        FROM MONTHLY_HEIGHTS MH
	        LEFT JOIN HEIGHT_FOR_AGE_ZSCORE HZ
	            ON HZ.MONTH = TIMESTAMPDIFF(MONTH, :birthDate, MH.FROM_DATE)
	           AND HZ.GENDER = :gender
	        WHERE MH.RN = 1
	        ORDER BY MH.FROM_DATE
	        """, nativeQuery = true)
	List<HeightMonthlyProjection> getHeightComparisonData(
	    @Param("partyId") String partyId,
	    @Param("birthDate") Date birthDate,
	    @Param("gender") String gender  
	);




	@Query(value = """
		    WITH MONTHLY_BMI AS (
		        SELECT 
		            HCR.*,
		            DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') AS YM,
		            ROW_NUMBER() OVER (
		                PARTITION BY DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') 
		                ORDER BY HCR.FROM_DATE DESC
		            ) AS RN
		        FROM HEALTH_CARE_RESULTS HCR
		        WHERE HCR.DESCRIPTION = 'BMI'
		          AND HCR.PARTY_ID = :partyId
		    )
		    SELECT 
		        TIMESTAMPDIFF(MONTH, :birthDate, MB.FROM_DATE) AS month,
		        COALESCE(CAST(MB.RESULT AS DECIMAL(5,2)), 0) AS bmiValue,
		        COALESCE(WZ.MEDIAN, 0) AS whoBmi
		    FROM MONTHLY_BMI MB
		    LEFT JOIN BMI_FOR_AGE_ZSCORE WZ
		        ON WZ.MONTH = TIMESTAMPDIFF(MONTH, :birthDate, MB.FROM_DATE)
		       AND WZ.GENDER = :gender
		    WHERE MB.RN = 1
		    ORDER BY MB.FROM_DATE
		    """, nativeQuery = true)
		List<BmiComparisonProjection> getBMIComparisonData(
		        @Param("partyId") String partyId,
		        @Param("birthDate") Date birthDate,
		        @Param("gender") String gender
		);
	
	//BMI
	@Query(value = """
		    WITH MONTHLY_HEAD AS (
		        SELECT 
		            HCR.*,
		            DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') AS YM,
		            ROW_NUMBER() OVER (
		                PARTITION BY DATE_FORMAT(HCR.FROM_DATE, '%Y-%m') 
		                ORDER BY HCR.FROM_DATE DESC
		            ) AS RN
		        FROM HEALTH_CARE_RESULTS HCR
		        WHERE HCR.DESCRIPTION = 'Head Circumference'
		          AND HCR.PARTY_ID = :partyId
		          AND HCR.RESULT IS NOT NULL
		    )
		    SELECT 
		        TIMESTAMPDIFF(MONTH, :birthDate, MH.FROM_DATE) AS month,

		        COALESCE(
		            CASE 
		                WHEN LOWER(MH.RESULT_UNIT) = 'inches' THEN ROUND(CAST(MH.RESULT AS DECIMAL(5,2)) * 2.54, 2)
		                ELSE ROUND(CAST(MH.RESULT AS DECIMAL(5,2)), 2)
		            END,
		            0
		        ) AS headValueCm,

		        COALESCE(HZ.MEDIAN, 0) AS whoHeadCm
		    FROM MONTHLY_HEAD MH
		    LEFT JOIN HEAD_CIRCUMFERENCE_FOR_AGE_ZSCORE HZ
		        ON HZ.MONTH = TIMESTAMPDIFF(MONTH, :birthDate, MH.FROM_DATE)
		       AND HZ.GENDER = :gender
		    WHERE MH.RN = 1
		    ORDER BY MH.FROM_DATE
		    """, nativeQuery = true)
		List<HeadCircumferenceComparisonProjection> getHeadCircumferenceComparisonData(
		        @Param("partyId") String partyId,
		        @Param("birthDate") Date birthDate,
		        @Param("gender") String gender
		);
	

    @Query(value = """
        WITH HEIGHT_WEIGHT_DATA AS (
            SELECT 
                PARTY_ID,
                DESCRIPTION,
                CAST(RESULT AS DECIMAL(5,2)) AS VALUE,
                FROM_DATE,
                DATE_FORMAT(FROM_DATE, '%Y-%m-%d') AS YM,
                ROW_NUMBER() OVER (
                    PARTITION BY DESCRIPTION, DATE_FORMAT(FROM_DATE, '%Y-%m-%d')
                    ORDER BY FROM_DATE DESC
                ) AS RN
            FROM HEALTH_CARE_RESULTS
            WHERE PARTY_ID = :partyId
              AND DESCRIPTION IN ('Weight', 'Height')
        ),
        LATEST_DATA AS (
            SELECT 
                MAX(CASE WHEN DESCRIPTION = 'Weight' THEN VALUE END) AS WEIGHT,
                MAX(CASE WHEN DESCRIPTION = 'Height' THEN VALUE END) AS HEIGHT,
                FROM_DATE
            FROM HEIGHT_WEIGHT_DATA
            WHERE RN = 1
            GROUP BY DATE_FORMAT(FROM_DATE, '%Y-%m-%d'), FROM_DATE
        ),
        CHILD_DATA AS (
            SELECT 
                LD.FROM_DATE,
                LD.WEIGHT,
                LD.HEIGHT,
                ROUND(LD.HEIGHT, 1) AS HEIGHT_ROUNDED,
                TIMESTAMPDIFF(MONTH, :birthDate, LD.FROM_DATE) / 12.0 AS AGE_IN_YEARS
            FROM LATEST_DATA LD
            WHERE LD.WEIGHT IS NOT NULL AND LD.HEIGHT IS NOT NULL
        ),
        WHO_MATCHED AS (
            SELECT 
                CD.*,
                CASE 
                    WHEN CD.AGE_IN_YEARS < 2 THEN (
                        SELECT COALESCE(
                            MAX(HEIGHT),
                            (SELECT MIN(HEIGHT) FROM WEIGHT_FOR_HEIGHT_0_TO_2_ZSCORE WHERE GENDER = :gender)
                        )
                        FROM WEIGHT_FOR_HEIGHT_0_TO_2_ZSCORE
                        WHERE HEIGHT <= CD.HEIGHT_ROUNDED AND GENDER = :gender
                    )
                    ELSE (
                        SELECT COALESCE(
                            MAX(HEIGHT),
                            (SELECT MIN(HEIGHT) FROM WEIGHT_FOR_HEIGHT_2_TO_5_ZSCORE WHERE GENDER = :gender)
                        )
                        FROM WEIGHT_FOR_HEIGHT_2_TO_5_ZSCORE
                        WHERE HEIGHT <= CD.HEIGHT_ROUNDED AND GENDER = :gender
                    )
                END AS WHO_MATCHED_HEIGHT
            FROM CHILD_DATA CD
        )
        SELECT 
            WM.HEIGHT_ROUNDED AS heightCm,
            WM.WEIGHT AS patientWeightKg,
            COALESCE(WZ0.MEDIAN, WZ2.MEDIAN) AS whoMedianWeightKg
        FROM WHO_MATCHED WM
        LEFT JOIN WEIGHT_FOR_HEIGHT_0_TO_2_ZSCORE WZ0
            ON WM.AGE_IN_YEARS < 2
            AND WZ0.HEIGHT = WM.WHO_MATCHED_HEIGHT
            AND WZ0.GENDER = :gender
        LEFT JOIN WEIGHT_FOR_HEIGHT_2_TO_5_ZSCORE WZ2
            ON WM.AGE_IN_YEARS >= 2
            AND WZ2.HEIGHT = WM.WHO_MATCHED_HEIGHT
            AND WZ2.GENDER = :gender
        ORDER BY WM.HEIGHT_ROUNDED
        """, nativeQuery = true)
    List<WhoGrowthForHeightAndWeight> findGrowthByPartyIdAndBirthDateAndGender(
        @Param("partyId") String partyId,
        @Param("birthDate") Date birthDate,
        @Param("gender") String gender
    );
	
		
	@Query(value = """
		    SELECT (POWER((:weight / WZ.M), WZ.L) - 1) / (WZ.L * WZ.S) AS zScore FROM WEIGHT_FOR_AGE_ZSCORE WZ WHERE WZ.MONTH = :ageInMonths AND WZ.GENDER = :gender
		    """, nativeQuery = true)
	Double getWeightForAgeZScore(@Param("ageInMonths") int ageInMonths, @Param("gender") String gender, @Param("weight") double weight);

	
	@Query(value = """
	        SELECT (POWER((:height / HZ.M), HZ.L) - 1) / (HZ.L * HZ.S) AS zScore FROM HEIGHT_FOR_AGE_ZSCORE HZ WHERE HZ.MONTH = :ageInMonths AND HZ.GENDER = :gender
	        """, nativeQuery = true)
	Double getHeightForAgeZScore(@Param("ageInMonths") int ageInMonths, @Param("gender") String gender, @Param("height") double height);
	
	
	@Query(value = """
		    SELECT (POWER((:bmi / BZ.M), BZ.L) - 1) / (BZ.L * BZ.S) AS zScore FROM BMI_FOR_AGE_ZSCORE BZ WHERE BZ.MONTH = :ageInMonths AND BZ.GENDER = :gender
		    """, nativeQuery = true)
	Double getBmiForAgeZScore(@Param("ageInMonths") int ageInMonths,@Param("gender") String gender, @Param("bmi") double bmi);
	
	@Query(value = """
		    SELECT (POWER((:headCircumference / HZ.M), HZ.L) - 1) / (HZ.L * HZ.S) AS zScore FROM HEAD_CIRCUMFERENCE_FOR_AGE_ZSCORE HZ WHERE HZ.MONTH = :ageInMonths AND HZ.GENDER = :gender
		    """, nativeQuery = true)
	Double getHeadCircumferenceZScore(@Param("ageInMonths") int ageInMonths,@Param("gender") String gender, @Param("headCircumference") double headCircumference);
	
	@Query(value = """
		    SELECT ROUND(
		      (
		        POW(:weight / LMS.M, LMS.L) - 1
		      ) / (LMS.L * LMS.S),
		      2
		    ) AS zScore
		    FROM (
		        SELECT TIMESTAMPDIFF(YEAR, :birthDate, CURDATE()) AS AGE_YEARS
		    ) AGE_INFO
		    CROSS JOIN (
		        SELECT *
		        FROM (
		            SELECT *, '0_TO_2' AS AGE_GROUP FROM WEIGHT_FOR_HEIGHT_0_TO_2_ZSCORE WHERE GENDER = :gender
		            UNION ALL
		            SELECT *, '2_TO_5' AS AGE_GROUP FROM WEIGHT_FOR_HEIGHT_2_TO_5_ZSCORE WHERE GENDER = :gender
		        ) ALL_DATA
		    ) LMS
		    WHERE LMS.AGE_GROUP = CASE
		        WHEN AGE_INFO.AGE_YEARS < 2 THEN '0_TO_2'
		        WHEN AGE_INFO.AGE_YEARS >= 2 AND AGE_INFO.AGE_YEARS <= 5 THEN '2_TO_5'
		        ELSE NULL
		    END
		    ORDER BY ABS(LMS.HEIGHT - :height)
		    LIMIT 1
		    """, nativeQuery = true)
		Double getWeightForHeightZScore(
		    @Param("birthDate") LocalDate birthDate,
		    @Param("gender") String gender,
		    @Param("height") double height,
		    @Param("weight") double weight
		);


	
	@Query(value = """
	        SELECT ROUND(
	            (
	              POW(W.RESULT / LMS.M, LMS.L) - 1
	            ) / (LMS.L * LMS.S),
	            2
	        ) AS Z_SCORE
	        FROM (
	            SELECT * FROM HEALTH_CARE_RESULTS
	            WHERE DESCRIPTION = 'WEIGHT' AND PARTY_ID = :partyId
	            ORDER BY UPDATED_TIMESTAMP DESC
	            LIMIT 1
	        ) W
	        JOIN (
	            SELECT * FROM HEALTH_CARE_RESULTS
	            WHERE DESCRIPTION = 'HEIGHT' AND PARTY_ID = :partyId
	            ORDER BY UPDATED_TIMESTAMP DESC
	            LIMIT 1
	        ) H ON W.PARTY_ID = H.PARTY_ID
	        JOIN (
	            SELECT :birthDate AS BIRTH_DATE,
	                   TIMESTAMPDIFF(YEAR, :birthDate, CURDATE()) AS AGE_YEARS
	        ) AGE_INFO
	        JOIN (
	            SELECT * FROM WEIGHT_FOR_HEIGHT_0_TO_2_ZSCORE
	            WHERE GENDER = :gender
	              AND HEIGHT = (
	                  SELECT HEIGHT
	                  FROM WEIGHT_FOR_HEIGHT_0_TO_2_ZSCORE
	                  WHERE GENDER = :gender
	                  ORDER BY ABS(HEIGHT - (
	                      SELECT RESULT FROM HEALTH_CARE_RESULTS
	                      WHERE DESCRIPTION = 'HEIGHT' AND PARTY_ID = :partyId
	                      ORDER BY UPDATED_TIMESTAMP DESC
	                      LIMIT 1
	                  ))
	                  LIMIT 1
	              )
	            UNION ALL
	            SELECT * FROM WEIGHT_FOR_HEIGHT_2_TO_5_ZSCORE
	            WHERE GENDER = :gender
	              AND HEIGHT = (
	                  SELECT HEIGHT
	                  FROM WEIGHT_FOR_HEIGHT_2_TO_5_ZSCORE
	                  WHERE GENDER = :gender
	                  ORDER BY ABS(HEIGHT - (
	                      SELECT RESULT FROM HEALTH_CARE_RESULTS
	                      WHERE DESCRIPTION = 'HEIGHT' AND PARTY_ID = :partyId
	                      ORDER BY UPDATED_TIMESTAMP DESC
	                      LIMIT 1
	                  ))
	                  LIMIT 1
	              )
	        ) LMS
	        WHERE
	          (AGE_INFO.AGE_YEARS < 2 AND LMS.HEIGHT IN (
	              SELECT HEIGHT FROM WEIGHT_FOR_HEIGHT_0_TO_2_ZSCORE
	          ))
	          OR
	          (AGE_INFO.AGE_YEARS >= 2 AND AGE_INFO.AGE_YEARS <= 5 AND LMS.HEIGHT IN (
	              SELECT HEIGHT FROM WEIGHT_FOR_HEIGHT_2_TO_5_ZSCORE
	          ))
	        """, nativeQuery = true)
	    Double getLatestWeightForHeightZScore(
	        @Param("partyId") String partyId,
	        @Param("birthDate") Date birthDate,
	        @Param("gender") String gender
	    );

	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCarePediatrics h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);

}
