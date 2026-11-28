package com.health.external.repository;

import com.health.model.entity.BillingProvider;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillingProviderRepository extends JpaRepository<BillingProvider, String> {

	Optional<BillingProvider> findByPartyIdFrom(String grandParentId);

	Optional<BillingProvider> findByPartyId(String partyId);
}