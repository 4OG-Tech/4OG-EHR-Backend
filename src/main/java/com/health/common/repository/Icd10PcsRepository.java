package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.Icd10Pcs;

@Repository
public interface Icd10PcsRepository extends JpaRepository<Icd10Pcs, String> {
	
	boolean existsByIcd10PcsId(String icdCode);

	//ICD10-PCS
	@Query(value = "SELECT DISTINCT" +
	        "'ICD' AS codeType, " +
	        "ICD10_PCS_ID AS codeId, " +
	        "SHORT_DESCRIPTION AS description, " +
	        "'0.00' AS price " +
	        "FROM ICD10_PCS " +
	        "WHERE ( " +
	        "UPPER(SHORT_DESCRIPTION) LIKE CONCAT('%', UPPER(:search), '%') " +
	        "OR UPPER(ICD10_PCS_ID) LIKE CONCAT('%', UPPER(:search), '%') " +
	        ") " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchICD10PCS(@Param("search") String search);
	
	@Query(value = "SELECT SHORT_DESCRIPTION FROM ICD10_PCS WHERE ICD10_PCS_ID = :id LIMIT 1", nativeQuery = true)
	String findShortDesByIcdId(@Param("id") String id);
		
}