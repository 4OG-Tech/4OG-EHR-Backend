package com.health.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PartyRelationshipType;

@Repository
public interface PartyRelationshipTypeRepository extends JpaRepository<PartyRelationshipType, String>{

	Optional<PartyRelationshipType> findByPartyRelationshipTypeId(String partyRelationshipTypeId);

}
