package com.health.billing.repository;

import com.health.model.entity.HealthCareVisitBillingAssign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HealthCareVisitBillingAssignRepository extends JpaRepository<HealthCareVisitBillingAssign, String> {

    boolean existsByDescriptionAndDoctorParty_PartyId(String description, String doctorPartyId);

    boolean existsByDescriptionAndDoctorParty_PartyIdAndHealthCareVisitBillingAssignIdNot(String description, String doctorPartyId, String excludeId);

    @Query("SELECT h.healthCareVisitBillingAssignId, h.description, h.quantity, h.amount, h.doctorParty.partyId " +
           "FROM HealthCareVisitBillingAssign h WHERE h.doctorParty.partyId IN (:doctorPartyIds) " +
           "AND (:search IS NULL OR LOWER(h.description) LIKE LOWER(CONCAT('%', :search, '%')))" +
           " ORDER BY healthCareVisitBillingAssignId DESC")
    List<Object[]> findVisitBillingAssigns(   
    		@Param("doctorPartyIds") List<String> doctorPartyIds,
    	    @Param("search") String search);
}
