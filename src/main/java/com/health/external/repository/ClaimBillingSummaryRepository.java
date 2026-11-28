package com.health.external.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimBillingSummary;

@Repository
public interface ClaimBillingSummaryRepository extends JpaRepository<ClaimBillingSummary, String> {
    
    @Modifying
    @Query("DELETE FROM ClaimBillingSummary cb WHERE cb.claimId = :claimId")
    void deleteByClaimId(@Param("claimId") String claimId);

    @Query("SELECT cb FROM ClaimBillingSummary cb WHERE cb.claimId = :claimId")
    ClaimBillingSummary findByClaimId(@Param("claimId") String claimId);

    
}
