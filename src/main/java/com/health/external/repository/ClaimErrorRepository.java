package com.health.external.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimError;

@Repository
public interface ClaimErrorRepository extends JpaRepository<ClaimError, String> {

    /**
     * Find all errors associated with a validation history record
     */
    List<ClaimError> findByValidationHistoryId(String validationHistoryId);

    /**
     * Count active errors for a specific claim
     */
    @Query("SELECT COUNT(e) FROM ClaimError e WHERE e.claimId = :claimId " +
           "AND e.errorStatus != 'RESOLVED'")
    Long countActiveErrorsByClaimId(@Param("claimId") String claimId);

    /**
     * Find all errors for a specific claim
     */
    List<ClaimError> findByClaimId(String claimId);

    /**
     * Find errors by claim and severity
     */
    @Query("SELECT e FROM ClaimError e WHERE e.claimId = :claimId " +
           "AND e.errorSeverity = :severity " +
           "ORDER BY e.errorId DESC")
    List<ClaimError> findByClaimIdAndSeverity(@Param("claimId") String claimId,
                                                @Param("severity") String severity);

    /**
     * Find all errors for a claim from a specific source
     */
    List<ClaimError> findByClaimIdAndSource(String claimId, String source);

    /**
     * Find validation errors only
     */
    default List<ClaimError> findValidationErrorsByClaimId(String claimId) {
        return findByClaimIdAndSource(claimId, "VALIDATION");
    }

    /**
     * Find submission errors only
     */
    default List<ClaimError> findSubmissionErrorsByClaimId(String claimId) {
        return findByClaimIdAndSource(claimId, "SUBMISSION");
    }

    /**
     * Count errors by source
     */
    Long countByClaimIdAndSource(String claimId, String source);
}
