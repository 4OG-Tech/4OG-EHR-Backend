package com.health.medicalrecord.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareDermatology;

import jakarta.transaction.Transactional;

@Repository
public interface HealthCareDermatologyRepository extends JpaRepository<HealthCareDermatology, String> {

	Optional<HealthCareDermatology> findByHealthCareVisitId(String visitId);
    // You can add custom queries if needed

	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCareDermatology h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);

	boolean existsByHealthCareVisitId(String visitId);
	
}
