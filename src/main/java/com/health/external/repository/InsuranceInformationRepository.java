package com.health.external.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.InsuranceInformation;

@Repository
public interface InsuranceInformationRepository extends JpaRepository<InsuranceInformation, String> {

    Optional<InsuranceInformation> findByInsuranceNumber(String insuranceNumber);
    
    List<InsuranceInformation> findByPartyId(String partyId);
    
    @Query("SELECT i.insuranceNumber, i.insuranceType FROM InsuranceInformation i WHERE i.partyId = :partyId")
    List<Object[]> findInsuranceNoAndTypeByPartyId(@Param("partyId") String partyId);

    @Query("SELECT i.demographicsStatus FROM InsuranceInformation i WHERE i.partyId = :partyId")
    List<Boolean> findDemographicsStatusByPartyId(@Param("partyId") String partyId);

}