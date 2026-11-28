package com.health.external.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.external.dto.ClaimHeaderProjection;
import com.health.model.entity.ClaimHeader;

@Repository
public interface ClaimHeaderRepository extends JpaRepository<ClaimHeader, String> {

	@Query(value = """
		    SELECT
		        ch.CLAIM_ID AS claimId,
		        ch.PATIENT_ID AS patientId,
		        CONCAT(p1.FIRST_NAME, ' ', p1.LAST_NAME) AS patientName,
		        ch.PATIENT_CONTROL_NUMBER AS patientControlNumber,
		        ch.PROVIDER_ID AS providerId,
		        CONCAT(p2.FIRST_NAME, ' ', p2.LAST_NAME) AS providerName,
		        ch.CLAIM_STATUS AS claimStatus,
		        ch.PAYER_ID AS payerId,
		        ch.PAYER_NAME AS payerName
		    FROM CLAIM_HEADER ch
		    LEFT JOIN PERSON p1 ON ch.PATIENT_ID = p1.PARTY_ID
		    LEFT JOIN PERSON p2 ON ch.PROVIDER_ID = p2.PARTY_ID
		    WHERE (:patientPartyId IS NULL OR ch.PATIENT_ID = :patientPartyId)
		      AND (:providerId IS NULL OR ch.PROVIDER_ID = :providerId)
		    ORDER BY ch.CLAIM_ID DESC
		    """,
		    countQuery = """
		    SELECT COUNT(*)
		    FROM CLAIM_HEADER ch
		    WHERE (:patientPartyId IS NULL OR ch.PATIENT_ID = :patientPartyId)
		      AND (:providerId IS NULL OR ch.PROVIDER_ID = :providerId)
		    """,
		    nativeQuery = true)
		Page<ClaimHeaderProjection> findClaimsByPatientOrProvider(
		    @Param("patientPartyId") String patientPartyId,
		    @Param("providerId") String providerId,
		    Pageable pageable
		);


    @Query("SELECT c.patientId FROM ClaimHeader c WHERE c.claimId = :claimId")
    String findPatientIdByClaimId(@Param("claimId") String claimId);

    @Query("SELECT c.patientControlNumber FROM ClaimHeader c WHERE c.claimId = :claimId")
    String findPatientControlNumberByClaimId(@Param("claimId") String claimId);

    @Query(value = "SELECT CREATED_STAMP FROM CLAIM_HEADER WHERE CLAIM_ID = :claimId", nativeQuery = true)
    java.sql.Timestamp findCreatedStampByClaimId(@Param("claimId") String claimId);

    @Query("SELECT c.providerId FROM ClaimHeader c WHERE c.claimId = :claimId")
    String findProviderIdByClaimId(@Param("claimId") String claimId);

    /*
    @Query("SELECT c.physicianSign FROM ClaimHeader c WHERE c.claimId = :claimId")
    String findProviderIdByphysicianSign(@Param("claimId") String claimId);
    */
    @Query("SELECT c FROM ClaimHeader c WHERE c.patientId = :patientId")
    Optional<ClaimHeader> findClaimsByPatientId(@Param("patientId") String patientId);

    @Query("SELECT new com.health.external.dto.ClaimHeaderGetDTO(" +
            "ch.paymentResponsibilityLevelCode, ch.claimFilingCode, " +
            "ch.benefitsAssignmentCertificationIndicator, ch.planParticipationCode, " +
            "ch.releaseInformationCode, ch.patientControlNumber) " +
            "FROM ClaimHeader ch " +
            "WHERE ch.claimId = :claimId")
    com.health.external.dto.ClaimHeaderGetDTO getClaimHeaderByClaimId(@Param("claimId") String claimId);

}


