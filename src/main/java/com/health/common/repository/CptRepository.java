package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.Cpt;

@Repository
public interface CptRepository extends JpaRepository<Cpt, String> {
	
	boolean existsByCptId(String cptCode);

	@Query(value = "SELECT 'CPT' as codeType, SHORT_DESCRIPTION AS description, CPT_ID as codeId, '0.00' AS price " +
	        "FROM CPT " +
	        "WHERE (UPPER(SHORT_DESCRIPTION) LIKE CONCAT('%', UPPER(:search), '%') " +
	        "   OR UPPER(CPT_ID) LIKE CONCAT('%', UPPER(:search), '%')) " +
	        "LIMIT 15", nativeQuery = true)
	List<MedicalCodeDTO> searchProcedureCpt(@Param("search") String search);

	@Query(value = "SELECT SHORT_DESCRIPTION FROM CPT WHERE CPT_ID = :cptId LIMIT 1", nativeQuery = true)
	String findShortDesByCptId(@Param("cptId") String cptId);
	
}