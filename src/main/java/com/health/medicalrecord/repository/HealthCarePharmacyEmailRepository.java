package com.health.medicalrecord.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.health.model.entity.PharmacyEmailList;

public interface HealthCarePharmacyEmailRepository extends JpaRepository<PharmacyEmailList, String> {

    Optional<PharmacyEmailList> findByPharmacyIdAndPartyIdFrom(String pharmacyId, String partyIdFrom);

}
