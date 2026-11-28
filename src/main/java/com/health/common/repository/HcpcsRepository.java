package com.health.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.model.entity.Hcpcs;

@Repository
public interface HcpcsRepository extends JpaRepository<Hcpcs, String> {
	
	boolean existsByHcpcsId(String hcpcsCode);
	
	@Query(value = "SELECT 'HCPCS' as codeType, SHORT_DESCRIPTION AS description, HCPCS_ID as codeId, '0.00' AS price " +
			"FROM HCPCS WHERE ((MATCH (SHORT_DESCRIPTION) AGAINST (:search IN BOOLEAN MODE)) " +
			"OR (MATCH (HCPCS_ID) AGAINST (:search IN BOOLEAN MODE)) " +
			"OR (UPPER(SHORT_DESCRIPTION) = UPPER(:search)) " +
			"OR (UPPER(HCPCS_ID) = UPPER(:search)))" +
			"LIMIT 15 " , nativeQuery = true)
	List<MedicalCodeDTO> searchProcedureHcpcs(@Param("search") String search);

	@Query(value = "SELECT SHORT_DESCRIPTION FROM HCPCS WHERE HCPCS_ID = :hcpcsId LIMIT 1", nativeQuery = true)
	String findShortDesByHcpcsId(@Param("hcpcsId") String hcpcsId);
	
}