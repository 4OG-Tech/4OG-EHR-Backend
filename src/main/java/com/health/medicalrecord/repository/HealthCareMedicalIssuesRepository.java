package com.health.medicalrecord.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.health.model.entity.HealthCareMedicalIssues;

public interface HealthCareMedicalIssuesRepository extends JpaRepository<HealthCareMedicalIssues, String> {

    @Query("SELECT h.healthCareVisitId FROM HealthCareMedicalIssues h WHERE h.medicalIssueId = :medicalIssueId")
    String findHealthCareVisitIdByMedicalIssueId(@Param("medicalIssueId") String medicalIssueId);
    
    List<HealthCareMedicalIssues> findByHealthCareVisitId(String healthCareVisitId);
    
    @Query("SELECT h.healthCareVisitId, h.patientPartyId FROM HealthCareMedicalIssues h WHERE h.medicalIssueId = :medicalIssueId")
    List<Object[]> findVisitIdAndPatientPartyIdByMedicalIssueId(@Param("medicalIssueId") String medicalIssueId);
    
    boolean existsByHealthCareVisitId(String healthCareVisitId);


}
