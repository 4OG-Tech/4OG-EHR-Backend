package com.health.users.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.PartyGroup;

@Repository
public interface PartyGroupRepository extends JpaRepository<PartyGroup, String> {
	
	@Query("SELECT pg.groupName FROM PartyGroup pg WHERE pg.partyId = :partyId")
    String findGroupNameByPartyId(@Param("partyId") String partyId);

	Optional<PartyGroup> findByPartyId(String parentId);

}
