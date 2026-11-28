package com.health.medicalrecord.repository;

import com.health.medicalrecord.dto.HealthCareStatusDTO;
import com.health.model.entity.HealthCareStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface StatusRepository  extends JpaRepository<HealthCareStatus, String> {
    
   List<HealthCareStatusDTO> findByPartyId(String partyId);
   List<HealthCareStatusDTO> findByModuleType(String moduleType);

   @Query("SELECT s.healthCareStatusId as statusId, s.partyId as partyId, s.healthCareVisitId as visitId, " +
	       "s.moduleType as moduleType, s.snomedCt as codeId, s.description as description, " +
	       "s.barthelScore as barthelScore, s.physicalNotes as physicalNotes, s.mmseScore as mmseScore, " +
	       "s.mentalNotes as mentalNotes, s.fromDate as startDate, DATE_FORMAT(s.createdStamp, '%Y-%m-%d %H:%i:%s') AS createdStamp," +
	       "DATE_FORMAT(s.lastUpdatedStamp, '%Y-%m-%d %H:%i:%s') AS lastUpdatedStamp, s.userFullName as userFullName " +
	       "FROM HealthCareStatus s WHERE s.healthCareVisitId = :visitId")
	List<Object[]> findByHealthCareVisitId(@Param("visitId") String visitId);
	
	boolean existsByHealthCareVisitId(String visitId);

	@Query("SELECT s.partyId, s.healthCareVisitId FROM HealthCareStatus s WHERE s.healthCareStatusId = :statusId")
	List<Object[]> findAuditInfoById(@Param("statusId") String statusId);
	
    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCareStatus h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);

    List<HealthCareStatus> findAllByHealthCareVisitId(String visitId);
}
