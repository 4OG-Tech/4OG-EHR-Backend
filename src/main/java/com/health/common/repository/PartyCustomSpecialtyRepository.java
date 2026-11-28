package com.health.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.health.model.entity.PartyCustomSpecialty;
import com.health.model.entity.PartyCustomSpecialtyIdCK;

@Repository
public interface PartyCustomSpecialtyRepository extends JpaRepository<PartyCustomSpecialty, PartyCustomSpecialtyIdCK> {
	boolean existsBySpecialtyName(String specialtyName);
	
	void deleteByIdPartyId(String partyId);
}
