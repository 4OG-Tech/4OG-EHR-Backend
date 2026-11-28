package com.health.medicalrecord.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.HealthCareAlert;

/**
 * Repository for HealthCareAlert entity.
 */
public interface HealthCareAlertRepository extends JpaRepository<HealthCareAlert, String> {
    List<HealthCareAlert> findByPatientPartyId(String partyId);
    List<HealthCareAlert> findByHealthCareVisitId(String visitId);
    boolean existsByHealthCareVisitId(String visitId);
}