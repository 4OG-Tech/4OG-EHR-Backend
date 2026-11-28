package com.health.medicalrecord.repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.Loinc;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LoincRepository extends JpaRepository<Loinc, String> {
	@Query(value = "SELECT " +
	        "CASE " +
	        "   WHEN LOINC_NUM IS NOT NULL THEN 'LOINC-NUM' " +
	        "   WHEN TEST_CODE IS NOT NULL THEN 'TEST-CODE' " +
	        "   ELSE 'FREE-TEXT' " +
	        "END AS codeType, " +
	        "IFNULL(LOINC_NUM, '') AS codeId, " +
	        "SHORT_DESCRIPTION AS description, " +
	        "PRICE AS price, " +
	        "HEALTH_CARE_LABORATORY_ID AS procedureCodeId " +
	        "FROM HEALTH_CARE_LABORATORY " +
	        "WHERE TEST_ORDER IS NULL " +
	        "AND HEALTH_CARE_VISIT_ID IN ( " +
	        "   SELECT HEALTH_CARE_VISIT_ID " +
	        "   FROM HEALTH_CARE_VISIT " +
	        "   WHERE DOCTOR_PARTY_ID = :doctorPartyId) " +
	        "AND MATCH (SHORT_DESCRIPTION) AGAINST (:search IN BOOLEAN MODE) " +
	        "AND (SHORT_DESCRIPTION != '' OR SHORT_DESCRIPTION IS NOT NULL) " +
	        "GROUP BY SHORT_DESCRIPTION, HEALTH_CARE_LABORATORY_ID " +
	        "LIMIT 2", 
	        nativeQuery = true)
	List<MedicalCodeDTO> searchFreeText(@Param("search") String search, @Param("doctorPartyId") String doctorPartyId);
	 
	 
//	 @Query(value = "SELECT 'LOINC-NUM' AS codeType,LONG_COMMON_NAME AS description, " +
//             "LOINC_NUM AS codeId,'0.00' AS price, " +
//             "EXAMPLE_UNITS AS units, " +  // Assuming you're temporarily using this as price
//             "CAST(IF(COMMON_TEST_RANK IS NOT NULL AND COMMON_TEST_RANK <> 0, COMMON_TEST_RANK, 999999) AS DECIMAL(10)) AS ctr " +
//             "FROM LOINC " +
//             "WHERE MATCH (LOINC_NUM) AGAINST (:search IN BOOLEAN MODE) " +
//             "   OR MATCH (LONG_COMMON_NAME) AGAINST (:search IN BOOLEAN MODE) " +
//             "ORDER BY ctr " +
//             "LIMIT 10", 
//     nativeQuery = true)
//    List<MedicalCodeDTO> searchLoinc(@Param("search") String search);
	 
	 @Query(value = """
			    SELECT 'LOINC-NUM' AS codeType, LONG_COMMON_NAME AS description,
			           LOINC_NUM AS codeId, '0.00' AS price ,
			           EXAMPLE_UNITS AS units,
			           CAST(IF(COMMON_TEST_RANK <> '0', COMMON_TEST_RANK, 999999) AS DECIMAL(10)) AS ctr
			    FROM LOINC
			    WHERE MATCH (LOINC_NUM) AGAINST (:search IN BOOLEAN MODE)
			       OR MATCH (LONG_COMMON_NAME) AGAINST (:fullText IN BOOLEAN MODE)
			       OR UPPER(LONG_COMMON_NAME) LIKE CONCAT('%', UPPER(:search), '%')
			    ORDER BY ctr
			    LIMIT 10
			""", nativeQuery = true)
			List<MedicalCodeDTO> searchLoinc(@Param("search") String search,@Param("fullText") String fullText);

	 
	  @Query(value = "SELECT DISTINCT 'TEST-CODE' AS codeType, p.DESCRIPTION AS description, TEST_CODE AS codeId, p.FIXED_AMOUNT AS price, TEST_CODE_ID AS procedureCodeId " +
              "FROM  HOSPITAL_TEST_CODE	 htc JOIN PRODUCT p ON p.PRODUCT_ID = htc.PRODUCT_ID " +
              "WHERE HOSPITAL_PARTY_ID = :hospitalPartyId " +
              "AND ( " +
              "  p.DESCRIPTION LIKE CONCAT('%', :search, '%') " +
              "  OR htc.TEST_CODE LIKE CONCAT('%', :search, '%') " +
              "  OR MATCH(p.DESCRIPTION) AGAINST(:fullText IN BOOLEAN MODE) " +
              "  OR MATCH(htc.TEST_CODE) AGAINST(:fullText IN BOOLEAN MODE) " +
              ") " +
              "LIMIT 3", nativeQuery = true)
	  List<MedicalCodeDTO> searchTestCode(@Param("search") String search,@Param("fullText") String fullText, @Param("hospitalPartyId") String hospitalPartyId);
	  
	   @Query(value = "SELECT MAX(codeType) AS codeType, " +
               "SHORT_DESCRIPTION AS description, " +
               "MAX(codeId) AS codeId, " +
               "MAX(price) AS price, " +
               "CAST(IF(MAX(codePointId) IS NOT NULL AND MAX(codePointId) <> 0, MAX(codePointId), 0) AS DECIMAL(10)) AS procedureCodeId " +
               //"CAST(IF(MAX(codePointId) IS NOT NULL AND codePointId <> 0,MAX(codePointId), 999999)AS DECIMAL(10)) AS procedureCodeId" +
               "FROM (" +
               "    SELECT " +
               "        CASE " +
               "            WHEN loinc.LOINC_NUM IS NOT NULL THEN 'LOINC-NUM' " +
               "            WHEN htc.TEST_CODE IS NOT NULL THEN 'TEST-CODE' " +
               "            ELSE 'FREE-TEXT' " +
               "        END AS codeType, " +
               "        COALESCE(loinc.LONG_COMMON_NAME, p.DESCRIPTION, hcl.SHORT_DESCRIPTION) AS SHORT_DESCRIPTION, " +
               "        COALESCE(loinc.LOINC_NUM, htc.TEST_CODE, hcl.HEALTH_CARE_LABORATORY_ID) AS codeId, " +
               "        COALESCE(htc.TEST_CODE_ID,loinc.COMMON_TEST_RANK, '') AS codePointId, " +
               "        COALESCE(p.FIXED_AMOUNT, '0.00') AS price, " +
               "        hcl.HEALTH_CARE_LABORATORY_ID " +  
               "    FROM HEALTH_CARE_LABORATORY hcl " +
               "    LEFT JOIN LOINC loinc ON hcl.LOINC_NUM = loinc.LOINC_NUM " +
               "    LEFT JOIN HOSPITAL_TEST_CODE htc ON htc.TEST_CODE = hcl.TEST_CODE " +
               "    LEFT JOIN PRODUCT p ON htc.PRODUCT_ID = p.PRODUCT_ID " +
               "    WHERE hcl.TEST_ORDER IS NULL " +
               "    AND hcl.HEALTH_CARE_VISIT_ID IN (" +
               "        SELECT HEALTH_CARE_VISIT_ID " +
               "        FROM HEALTH_CARE_VISIT " +
               "        WHERE DOCTOR_PARTY_ID = :doctorPartyId " +
               "    ) " +
               "    AND (hcl.TEST_ORDER != 'VITAL' OR hcl.TEST_ORDER IS NULL OR hcl.TEST_ORDER = '') " +
               ") AS result " +
               "GROUP BY SHORT_DESCRIPTION, HEALTH_CARE_LABORATORY_ID " +
               "ORDER BY HEALTH_CARE_LABORATORY_ID DESC " +
               "LIMIT 10", nativeQuery = true)
	   	List<MedicalCodeDTO> getRecentLabOrder(@Param("doctorPartyId") String doctorPartyId);
	  
	   @Query(value = "SELECT DISTINCT 'FREE-TEXT' AS codeType, hr.SHORT_DESCRIPTION AS description, 'NULL' AS codeId, 'NULL' AS price, 'NULL' AS procedureCode " +
	             "FROM HEALTH_CARE_RESULTS hr " +
	             "WHERE hr.HEALTH_CARE_VISIT_ID IN (" +
	             "    SELECT hv.HEALTH_CARE_VISIT_ID FROM HEALTH_CARE_VISIT hv WHERE hv.DOCTOR_PARTY_ID = :doctorPartyId) " +
	             "AND hr.SHORT_DESCRIPTION LIKE CONCAT('%', :search, '%') " +
	             "AND (hr.SHORT_DESCRIPTION != '' OR hr.SHORT_DESCRIPTION IS NOT NULL) " +
	             "GROUP BY hr.SHORT_DESCRIPTION " +
	             "LIMIT 2", nativeQuery = true)
	    List<MedicalCodeDTO> searchHealthCareResults(@Param("search") String search, @Param("doctorPartyId") String doctorPartyId);
	   
	  


//	   @Query(value = "SELECT " +
//               "'LOINC-NUM' AS codeType, " +
//               "LONG_COMMON_NAME AS SHORT_DESCRIPTION, " +
//               "LOINC_NUM AS codeId, " +
//               "EXAMPLE_UNITS, " +
//               "CAST(IF(COMMON_TEST_RANK <> '0', COMMON_TEST_RANK, 999999) AS DECIMAL(10)) AS CTR " +
//               "FROM LOINC " +
//               "WHERE (MATCH (LOINC_NUM) AGAINST (:search IN BOOLEAN MODE)) " +
//               "OR (MATCH (LONG_COMMON_NAME) AGAINST (:search IN BOOLEAN MODE)) " +
//               "ORDER BY CTR " +
//               "LIMIT 0, 10", nativeQuery = true)
//	   List<YourDTO> searchLoincForResult(@Param("search") String search);

	   
	   
	 
}