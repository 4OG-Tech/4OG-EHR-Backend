package com.health.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.health.model.entity.Visit;

@Repository
public interface VisitRepository extends JpaRepository<Visit, String> {
	@Query(value = "SELECT COUNT(*) FROM VISIT WHERE PARTY_ID = ?1", nativeQuery = true)
    int countFirstLoginByPartyId(String partyId);
}
