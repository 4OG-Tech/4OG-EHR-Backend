package com.health.subscription.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.SubscriptionPlanNew;
import com.health.subscription.dto.SubscriptionPlanResponseDTO;

@Repository
public interface SubscriptionPlanNewRepository extends JpaRepository<SubscriptionPlanNew, String> {
	
	Optional<SubscriptionPlanNew> findByPlanNameAndGeoCountryId(String PlanName,String counrtyCode);
	
	@Query("SELECT s.subscriptionPlanId FROM SubscriptionPlanNew s WHERE s.planName = :planName AND s.subscriptionType = 'STRIPE'")
    String findByPlanName(@Param("planName") String planName);
	
	@Query("SELECT s.subscriptionPlanId AS subscriptionPlanId, " +
	           "s.planName AS planName, " +
	           "s.amount AS amount, " +
	           "s.currency AS currency, " +
	           "s.planInterval AS planInterval " +
	           "FROM SubscriptionPlanNew s WHERE s.geoCountryId = :countryId AND s.subscriptionType = 'STRIPE'")
	    List<SubscriptionPlanResponseDTO> findPlansByGeoCountryId(@Param("countryId") String countryId);
	
	
	
}
