package com.health.medicalrecord.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.medicalrecord.dto.ListProcedureDTO;
import com.health.model.entity.HealthCareProcedure;

@Repository
public interface HealthCareProcedureRepository extends JpaRepository<HealthCareProcedure, String> {
	
	@Query("SELECT hcp.healthCareProcedureId As procedureId, hcp.icd10PcsId As icd, "
			+ "hcp.cptId As cpt, hcp.hcpcsId As hcpcs, "
			+ "hcp.snomedCt As snomed, hcp.procedureCodeId As procedureCodeId, hcp.procedureCode As procedureCode,"
			+ "hcp.shortDescription As shortDescription, hcp.fromDate As fromDate, "
			+ "hcp.description As procedureNotes, hcp.status As status, hcp.price As price, DATE_FORMAT(hcp.createdStamp, '%Y-%m-%d %r') AS createdStamp,"
			+ "DATE_FORMAT(hcp.lastUpdatedStamp, '%Y-%m-%d %r') AS lastUpdatedStamp, hcp.userFullname As userFullname "
			+ "FROM HealthCareProcedure hcp JOIN HealthCareDelivery hcd ON hcd.id = hcp.healthCareDeliveryId "
			+ "WHERE hcd.healthCareVisitId = :visitId ORDER BY hcp.fromDate")
	List<ListProcedureDTO> findAllProcedureByVisitId(@Param("visitId") String visitId);
	
	@Query("""
	    SELECT 
	        hcp.healthCareProcedureId AS procedureId,
	        hcp.icd10PcsId AS icd,
	        hcp.cptId AS cpt,
	        hcp.hcpcsId AS hcpcs,
	        hcp.snomedCt AS snomed,
	        hcp.procedureCodeId AS procedureCodeId,
	        hcp.procedureCode AS procedureCode,
	        hcp.shortDescription AS shortDescription,
	        hcp.fromDate AS fromDate,
	        hcp.description AS procedureNotes,
	        hcp.status AS status,
	        hcp.price AS price
	    FROM HealthCareProcedure hcp
	    JOIN HealthCareDelivery hcd ON hcd.id = hcp.healthCareDeliveryId
	    WHERE hcd.patient.partyId = :partyId 
	    AND hcd.healthCareVisitId != :healthCareVisitId AND (
	        hcp.shortDescription LIKE CONCAT('%', :search, '%') OR
	        hcp.icd10PcsId LIKE CONCAT('%', :search, '%') OR
	        hcp.cptId LIKE CONCAT('%', :search, '%') OR
	        hcp.hcpcsId LIKE CONCAT('%', :search, '%') OR
	        hcp.snomedCt LIKE CONCAT('%', :search, '%') OR
	        hcp.procedureCodeId LIKE CONCAT('%', :search, '%') OR
	        hcp.procedureCode LIKE CONCAT('%', :search, '%') OR
	        hcp.description LIKE CONCAT('%', :search, '%') OR
	        STR(hcp.price) LIKE CONCAT('%', :search, '%')
	    )
	    ORDER BY hcp.fromDate DESC
	""")
	Page<ListProcedureDTO> findAllProcedureByPartyId(
		@Param("healthCareVisitId") String healthCareVisitId,
	    @Param("partyId") String partyId,
	    @Param("search") String search,
	    Pageable pageable
	);
	
	@Query(value = "SELECT HEALTH_CARE_VISIT_ID FROM HEALTH_CARE_VISIT " +
            "WHERE PARTY_ID = :partyId ORDER BY FROM_DATE DESC LIMIT 1", nativeQuery = true)
	String findLatestVisitIdByPartyId(@Param("partyId") String partyId);
	
	@Query("SELECT hcp FROM HealthCareProcedure hcp JOIN HealthCareDelivery hcd ON hcd.id = hcp.healthCareDeliveryId "
			+ "WHERE hcd.healthCareVisitId = :visitId ORDER BY hcp.fromDate")
	List<HealthCareProcedure> findProceduresByVisitId(@Param("visitId") String visitId);

	void deleteByHealthCareProcedureId(String procedureId);
	
    @Transactional
    @Modifying
    @Query("DELETE FROM HealthCareProcedure h WHERE h.healthCareDeliveryId = :deliveryId")
    void deleteByDeliveryId(@Param("deliveryId") String deliveryId);
    
    @Query("SELECT hcp FROM HealthCareProcedure hcp JOIN HealthCareDelivery hcd ON hcd.id = hcp.healthCareDeliveryId WHERE hcd.healthCareVisitId = :visitId")
    List<HealthCareProcedure> findAllByHealthCareVisitId(@Param("visitId") String visitId);
	
}