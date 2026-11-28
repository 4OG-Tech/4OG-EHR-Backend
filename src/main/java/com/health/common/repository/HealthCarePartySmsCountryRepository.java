package com.health.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.model.entity.HealthCarePartySmsCountry;
import com.health.model.entity.HealthCarePartySmsCountryIdCK;

public interface HealthCarePartySmsCountryRepository extends JpaRepository<HealthCarePartySmsCountry, HealthCarePartySmsCountryIdCK> {

    @Query("SELECT h.smsLimit FROM HealthCarePartySmsCountry h WHERE h.countryCode = :countryCode AND h.subscriptionPlan = :subscriptionPlan")
    Optional<String> findSmsLimitByCountryCodeAndSubscriptionPlan
    (@Param("countryCode") String countryCode,
    @Param("subscriptionPlan") String subscriptionPlan);
}
