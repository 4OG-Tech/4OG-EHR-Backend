package com.health.common.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.common.dto.AuditLogSummaryDTO;
import com.health.model.entity.HealthCareAudit;

public interface HealthCareAuditRepository extends JpaRepository<HealthCareAudit, String>{
	
	@Query("SELECT new com.health.common.dto.AuditLogSummaryDTO(" +
		       "ha.partyIdFrom, ha.partyIdTo, ha.type, ha.action, ha.description, ha.masterType, ha.timeStamp) " +
		       "FROM HealthCareAudit ha WHERE ha.productId = :visitId " +
		       "ORDER BY ha.auditLogId DESC")
		Page<AuditLogSummaryDTO> findByProductId(@Param("visitId") String visitId, Pageable pageable);

	boolean existsByParentIdAndPartyIdToAndTypeAndAction(String parentId, String partyIdTo, String type, String action);
}
