package com.health.patient.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.PartyProfileVisited;
import com.health.model.entity.PartyProfileVisitedIdCK;

@Repository
public interface PartyProfileVisitedRepository extends JpaRepository<PartyProfileVisited, PartyProfileVisitedIdCK> {
	
	@Transactional
	@Modifying
    @Query("DELETE FROM PartyProfileVisited ppv WHERE ppv.id.visitedPartyId IN :patientIds")
    void deleteByVisitedPartyIdIn(@Param("patientIds") List<String> patientIds);
	
}