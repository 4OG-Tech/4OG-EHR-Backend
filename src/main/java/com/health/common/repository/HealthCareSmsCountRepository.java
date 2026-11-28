package com.health.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.health.model.entity.HealthCareSmsCount;

public interface HealthCareSmsCountRepository extends JpaRepository<HealthCareSmsCount, String> {

	 @Query("SELECT CAST(h.smsCount AS integer) FROM HealthCareSmsCount h WHERE h.partyIdFrom = :partyIdFrom")
	 Integer findSmsCountByPartyIdFrom(@Param("partyIdFrom") String partyIdFrom);
	 
    Optional<HealthCareSmsCount> findByPartyIdFrom(String partyIdFrom);
}
