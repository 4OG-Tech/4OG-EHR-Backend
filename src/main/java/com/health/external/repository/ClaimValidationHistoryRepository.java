package com.health.external.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimValidationHistory;

@Repository
public interface ClaimValidationHistoryRepository extends JpaRepository<ClaimValidationHistory, String> {

    /**
     * Get all validation attempts for a control number, ordered by creation date (newest first)
     */
    List<ClaimValidationHistory> findByControlNumberOrderByCreatedStampDesc(String controlNumber);

    /**
     * Get all validation attempts for a patient, ordered by creation date (newest first)
     */
    List<ClaimValidationHistory> findByPatientPartyIdOrderByCreatedStampDesc(String patientPartyId);

    /**
     * Get all validation attempts for a specific claim, ordered by creation date (newest first)
     */
    List<ClaimValidationHistory> findByClaimIdOrderByCreatedStampDesc(String claimId);

    /**
     * Get the most recent validation attempt for a control number
     */
    Optional<ClaimValidationHistory> findFirstByControlNumberOrderByCreatedStampDesc(String controlNumber);

    /**
     * Get all failed validation attempts for a specific claim
     */
    @Query("SELECT c FROM ClaimValidationHistory c WHERE c.claimId = :claimId " +
           "AND c.validationStatus IN ('VALIDATION_ERRORS', 'TECHNICAL_ERROR') " +
           "ORDER BY c.createdStamp DESC")
    List<ClaimValidationHistory> findFailedValidationsByClaimId(@Param("claimId") String claimId);

    /**
     * Get validation attempts by Optum status
     */
    List<ClaimValidationHistory> findByOptumStatusOrderByCreatedStampDesc(String optumStatus);

    /**
     * Get the most recent successful validation for a claim
     */
    @Query("SELECT c FROM ClaimValidationHistory c WHERE c.claimId = :claimId " +
           "AND c.validationStatus = 'SUCCESS' " +
           "ORDER BY c.createdStamp DESC")
    Optional<ClaimValidationHistory> findMostRecentSuccessfulValidation(@Param("claimId") String claimId);
}
