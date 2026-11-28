package com.health.external.repository;

import com.health.model.entity.EligibilityAudit;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EligibilityAuditRepository extends JpaRepository<EligibilityAudit, String> {

    List<EligibilityAudit> findByPatientPartyIdOrderByLastUpdatedStampDesc(String patientPartyId);

    
}
