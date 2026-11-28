package com.health.external.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Eprescribing;

@Repository
public interface EprescribingRepository extends JpaRepository<Eprescribing, String> {
	
	Optional<Eprescribing> findByPartyId(String partyId);
	
	@Query("SELECT e.partyRole FROM Eprescribing e WHERE e.partyId = :partyId")
	String findPartyRoleByEprescribingId(@Param("partyId") String partyId);

}
