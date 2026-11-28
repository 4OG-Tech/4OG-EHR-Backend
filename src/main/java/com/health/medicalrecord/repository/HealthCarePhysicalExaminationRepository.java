package com.health.medicalrecord.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.health.medicalrecord.dto.ListPhysicalExaminationDTO;
import com.health.model.entity.HealthCarePhysicalExamination;

public interface HealthCarePhysicalExaminationRepository extends JpaRepository<HealthCarePhysicalExamination, String>{

	@Query("SELECT hcpe.imageId AS imageId, hcpe.dataResourceId AS dataResourceId, " +
	       "hcpe.fileName AS fileName, hcpe.type AS type, hcpe.bodyPart AS bodyPart, " +
	       "hcpe.physicalFinding AS physicalFinding, hcpe.physicalNotes AS physicalNotes, " +
	       "hcpe.hashValue AS hashValue, DATE_FORMAT(hcpe.createdStamp, '%Y-%m-%d %H:%i:%s') AS createdStamp," +
	       "DATE_FORMAT(hcpe.lastUpdatedStamp, '%Y-%m-%d %H:%i:%s') AS lastUpdatedStamp, hcpe.userFullName AS userFullName FROM HealthCarePhysicalExamination hcpe " +
	       "WHERE hcpe.healthCareVisitId = :healthCareVisitId AND hcpe.type = 'Physical Image Attachment' " +
	       "ORDER BY hcpe.imageId")
	List<ListPhysicalExaminationDTO> findAllPhysicalExaminationByVisitId(@Param("healthCareVisitId") String healthCareVisitId);
	
    boolean existsByHealthCareVisitId(String visitId);

    @Query("SELECT hcpe.dataResourceId FROM HealthCarePhysicalExamination hcpe " +
 	       "WHERE hcpe.healthCareVisitId = :healthCareVisitId AND hcpe.type = 'Physical Image Attachment' ORDER BY hcpe.imageId")
 	List<String> findAllResourceIdByVisitId(@Param("healthCareVisitId") String healthCareVisitId);
    
    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCarePhysicalExamination h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);
    
    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCarePhysicalExamination h WHERE h.dataResourceId IN :dataResourceIds")
    void deleteByDataResourceIds(@Param("dataResourceIds") List<String> dataResourceIds);

	List<HealthCarePhysicalExamination> findByDataResourceId(String data);
    
    List<HealthCarePhysicalExamination> findAllByHealthCareVisitId(String visitId);
}
