package com.health.external.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.external.dto.ClaimDiagnosisGetDTO;
import com.health.model.entity.ClaimDiagnosis;

@Repository
public interface ClaimDiagnosisRepository extends JpaRepository<ClaimDiagnosis, String> {
    
    @Modifying
    @Query("DELETE FROM ClaimDiagnosis cd WHERE cd.claimHeader.claimId = :claimId")
    void deleteByClaimId(@Param("claimId") String claimId);
    
    @Query("SELECT new com.health.external.dto.ClaimDiagnosisGetDTO(" +
            "cd.healthCareVisitId, cd.diagnosisCode, cd.diagnosisTypeCode, cd.diagnosisDescription, cd.position, " +
            "CONCAT(cd.diagnosisCode, ' ', cd.diagnosisDescription), cd.visitStartDate, cd.visitEndDate) " +
            "FROM ClaimDiagnosis cd " +
            "WHERE cd.claimHeader.claimId = :claimId")
     List<ClaimDiagnosisGetDTO> getDiagnosesByClaimId(@Param("claimId") String claimId);

    @Query(value = "SELECT DIAGNOSIS_CODE FROM CLAIM_DIAGNOSIS WHERE CLAIM_ID = :claimId AND HEALTH_CARE_VISIT_ID = :visitId", nativeQuery = true)
    List<String> findDiagnosisCodesByClaimIdAndVisitId(@Param("claimId") String claimId, @Param("visitId") String visitId);



}

