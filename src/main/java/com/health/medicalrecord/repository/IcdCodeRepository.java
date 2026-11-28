package com.health.medicalrecord.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.Icd10Cm;

import java.util.List;

@Repository
public interface IcdCodeRepository extends JpaRepository<Icd10Cm, String> {
	
	//ICD10
	@Query(value = "SELECT " +
			"'ICD-10-CM' AS codeType, " +
	        "ICD10_CM_ID AS codeId, " +
	        "SHORT_DESCRIPTION AS description, " +
	        "'0.00' AS price " +
	        "FROM ICD10_CM " +
	        "WHERE (" +
	        "MATCH(ICD10_CM_ID, SHORT_DESCRIPTION, LONG_DESCRIPTION) AGAINST (:fullText IN BOOLEAN MODE) " +
	        "OR (:subType = 'symptoms' AND UPPER(ICD10_CM_ID) LIKE UPPER(CONCAT(:search, '%'))) "+
	        ") " +
	        "AND (:subType != 'symptoms' OR SUBSTR(ICD10_CM_ID, 1, 1) = 'R') " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchIcd10Common(@Param("fullText") String fullText,@Param("search") String search, @Param("subType") String subType);
	
	
	@Query(value = "SELECT 'DRUG_ALLERGY' AS codeType, " +
	        "STR AS description, " +
	        "CODE AS codeId, " +
	        "'0.00' AS price " +
	        "FROM RXNCONSO " +
	        "WHERE ( " +
	        "  MATCH (CODE, STR) AGAINST (:search IN BOOLEAN MODE) " +
	        "  OR UPPER(CODE) LIKE CONCAT('%', UPPER(:search), '%') " +
	        "  OR UPPER(STR) LIKE CONCAT('%', UPPER(:search), '%') " +
	        ") " +
	        "AND TTY IN ('IN','PIN','SCD','MIN') " +
	        "AND SAB = 'RXNORM' " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchDrugAllergy(@Param("search") String search);
}