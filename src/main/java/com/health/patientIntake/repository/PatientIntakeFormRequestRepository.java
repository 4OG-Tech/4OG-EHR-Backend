package com.health.patientIntake.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCarePatientIntakeRequest;

import jakarta.transaction.Transactional;

@Repository
public interface PatientIntakeFormRequestRepository extends JpaRepository<HealthCarePatientIntakeRequest, String> {
	
	boolean existsByHealthCareVisit_HealthCareVisitId(String visitId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM HealthCarePatientIntakeRequest r WHERE r.healthCareVisit.healthCareVisitId = :visitId")
    void deleteByHealthCareVisitId(@Param("visitId") String visitId);

}
