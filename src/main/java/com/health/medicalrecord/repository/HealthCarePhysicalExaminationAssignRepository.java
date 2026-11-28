package com.health.medicalrecord.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.health.medicalrecord.dto.ListFavPhysicalExaminationDTO;
import com.health.model.entity.HealthCarePhysicalExaminationAssign;

public interface HealthCarePhysicalExaminationAssignRepository extends JpaRepository<HealthCarePhysicalExaminationAssign, String>{

	@Query("SELECT hcpea.healthCarePhysicalExaminationAssignId AS assignId, " +
		       "hcpea.dataResourceId AS dataResourceId, " +
		       "hcpea.fileName AS fileName, " +
		       "hcpea.bodyPart AS bodyPart, " +
		       "hcpea.physicalFinding AS physicalFinding, " +
		       "hcpea.physicalNotes AS physicalNotes " +
		       "FROM HealthCarePhysicalExaminationAssign hcpea " +
		       "WHERE hcpea.doctorPartyId = :partyId " +
		       "AND LOWER(hcpea.bodyPart) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       "ORDER BY hcpea.healthCarePhysicalExaminationAssignId")
		List<ListFavPhysicalExaminationDTO> findAllFavouritePhysicalExaminationByPartyId(
		        @Param("partyId") String partyId,
		        @Param("search") String search);

}
