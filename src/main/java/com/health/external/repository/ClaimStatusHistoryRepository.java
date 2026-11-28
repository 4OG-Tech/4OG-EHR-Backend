package com.health.external.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimStatusHistory;

@Repository
public interface ClaimStatusHistoryRepository extends JpaRepository<ClaimStatusHistory, String> {

    /**
     * Checks for exact duplicate entries to prevent duplicate inserts
     */
    @Query("SELECT c FROM ClaimStatusHistory c WHERE c.controlNumber = :controlNumber " +
           "AND c.tradingPartnerClaimNumber = :tradingPartnerClaimNumber " +
           "AND c.statusCategoryCode = :statusCategoryCode " +
           "AND c.statusCode = :statusCode " +
           "AND c.effectiveDate = :effectiveDate")
    Optional<ClaimStatusHistory> findExactMatch(
            @Param("controlNumber") String controlNumber,
            @Param("tradingPartnerClaimNumber") String tradingPartnerClaimNumber,
            @Param("statusCategoryCode") String statusCategoryCode,
            @Param("statusCode") String statusCode,
            @Param("effectiveDate") LocalDate effectiveDate
    );

    /**
     * Get all statuses for a control number, ordered by effective date (newest first)
     */
    List<ClaimStatusHistory> findByControlNumberOrderByEffectiveDateDesc(String controlNumber);

    /**
     * Get all statuses for a specific claim, ordered by effective date (newest first)
     */
    List<ClaimStatusHistory> findByTradingPartnerClaimNumberOrderByEffectiveDateDesc(String tradingPartnerClaimNumber);

    /**
     * Get all statuses for a patient and claim, ordered by effective date (newest first)
     */
    @Query("SELECT c FROM ClaimStatusHistory c WHERE c.patientPartyId = :patientPartyId AND c.controlNumber = :claimId ORDER BY c.effectiveDate DESC")
    List<ClaimStatusHistory> findByPatientPartyIdOrderByEffectiveDateDesc(
            @Param("patientPartyId") String patientPartyId,
            @Param("claimId") String claimId
    );

    /**
     * Get all statuses linked to a specific ClaimHeader record
     */
    List<ClaimStatusHistory> findByClaimIdOrderByEffectiveDateDesc(String claimId);
}
