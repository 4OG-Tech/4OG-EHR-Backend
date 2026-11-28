package com.health.external.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthAccountTrack;

@Repository
public interface HealthAccountTrackRepository extends JpaRepository<HealthAccountTrack, String> {

    Optional<HealthAccountTrack> findFirstByPartyIdOrderByCreatedStampDesc(String partyId);

}