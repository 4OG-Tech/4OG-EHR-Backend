package com.health.external.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimProcedure;

@Repository
public interface ClaimProcedureRepository extends JpaRepository<ClaimProcedure, String> {
    
    @Modifying
    @Query("DELETE FROM ClaimProcedure cp WHERE cp.claimHeader.claimId = :claimId")
    void deleteByClaimId(@Param("claimId") String claimId);


    @Query(value = "SELECT procedure_code, procedure_description, measurement_unit, service_unit_count, charges, " +
            "diagnosis_pointers, place_of_service_code, service_start_date, service_end_date, health_care_visit_id, " +
            "visit_start_date, visit_end_date " +
            "FROM CLAIM_PROCEDURES WHERE claim_id = :claimId", nativeQuery = true)
    List<Object[]> findRawByClaimId(@Param("claimId") String claimId);

    @Query("SELECT MIN(cp.serviceStartDate) FROM ClaimProcedure cp WHERE cp.claimHeader.claimId = :claimId")
    LocalDate findEarliestServiceStartDateByClaimId(@Param("claimId") String claimId);

    @Query("SELECT MAX(cp.serviceStartDate) FROM ClaimProcedure cp WHERE cp.claimHeader.claimId = :claimId")
    LocalDate findLatestServiceStartDateByClaimId(@Param("claimId") String claimId);

    @Query("SELECT MAX(cp.serviceEndDate) FROM ClaimProcedure cp WHERE cp.claimHeader.claimId = :claimId")
    LocalDate findLatestServiceEndDateByClaimId(@Param("claimId") String claimId);

    @Query(value = "SELECT PROCEDURE_CODE FROM CLAIM_PROCEDURES WHERE CLAIM_ID = :claimId AND HEALTH_CARE_VISIT_ID = :visitId", nativeQuery = true)
    List<String> findProcedureCodesByClaimIdAndVisitId(@Param("claimId") String claimId, @Param("visitId") String visitId);

}

