package com.health.admin.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PartySubscriptionPlan;

@Repository
public interface AdminPartySubscriptionPlanRepository extends JpaRepository<PartySubscriptionPlan, String> {

    Optional<PartySubscriptionPlan> findByPartyId(String partyId);

    @Query("SELECT psp.subscriptionStatus, psp.currentCycleEnd FROM PartySubscriptionPlan psp WHERE psp.partyId = :partyId")
    List<Object[]> findSubStatusAndCycleEndByPartyId(@Param("partyId") String partyId);
}
