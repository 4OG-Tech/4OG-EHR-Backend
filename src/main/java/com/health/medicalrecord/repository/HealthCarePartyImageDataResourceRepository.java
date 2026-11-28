package com.health.medicalrecord.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.health.medicalrecord.dto.ListAttachFileDTO;
import com.health.model.entity.HealthCarePartyImageDataResource;

public interface HealthCarePartyImageDataResourceRepository extends JpaRepository<HealthCarePartyImageDataResource, String>{

	@Query("SELECT pidr.imageId AS attachFileId, pidr.dataResourceId AS dataResourceId, " +
	       "pidr.fileDesc AS fileDescription, pidr.reportType AS reportType, " +
	       "pidr.source AS source, pidr.hashValue AS hashValue, DATE_FORMAT(pidr.createdStamp, '%Y-%m-%d %r') AS createdStamp," +
	       "DATE_FORMAT(pidr.lastUpdatedStamp, '%Y-%m-%d %r') AS lastUpdatedStamp, pidr.userFullName AS userFullName FROM HealthCarePartyImageDataResource pidr " +
	       "WHERE pidr.healthCareVisitId = :healthCareVisitId " +
	       "ORDER BY pidr.imageId")
	List<ListAttachFileDTO> findAllAttachFileByVisitId(@Param("healthCareVisitId") String healthCareVisitId);
	
	@Query("SELECT pidr.imageId AS attachFileId, pidr.dataResourceId AS dataResourceId, " +
		       "pidr.fileDesc AS fileDescription, pidr.reportType AS reportType, " +
		       "pidr.source AS source, pidr.hashValue AS hashValue FROM HealthCarePartyImageDataResource pidr " +
		       "WHERE pidr.patientId = :patientPartyId " +
		       "ORDER BY pidr.imageId")
		List<ListAttachFileDTO> findAllAttachFileByPatientPartyId(@Param("patientPartyId") String patientPartyId);

	@Query("SELECT pidr.dataResourceId FROM HealthCarePartyImageDataResource pidr " +
		       "WHERE pidr.healthCareVisitId = :healthCareVisitId ORDER BY pidr.imageId")
	List<String> findAllResourceIdByVisitId(@Param("healthCareVisitId") String healthCareVisitId);
	
    @Modifying
    @Transactional
    @Query("DELETE FROM HealthCarePartyImageDataResource h WHERE h.dataResourceId IN :dataResourceIds")
    void deleteByDataResourceIds(@Param("dataResourceIds") List<String> dataResourceIds);
    
    List<HealthCarePartyImageDataResource> findByDataResourceId(String dataResourceId);
	
	List<HealthCarePartyImageDataResource> findAllByHealthCareVisitId(String healthCareVisitId);
}
