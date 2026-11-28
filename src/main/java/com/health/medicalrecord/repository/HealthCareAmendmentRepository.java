package com.health.medicalrecord.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.health.model.entity.HealthCareAmendment;

@Repository
public interface HealthCareAmendmentRepository extends JpaRepository<HealthCareAmendment, String> {
    List<HealthCareAmendment> findByPartyId(String partyId);
    List<HealthCareAmendment> findByHealthCareVisitId(String visitId);
}
