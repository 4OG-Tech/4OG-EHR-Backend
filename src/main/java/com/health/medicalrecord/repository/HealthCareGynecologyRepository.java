package com.health.medicalrecord.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareGynecology;

import jakarta.transaction.Transactional;

@Repository
public interface HealthCareGynecologyRepository extends JpaRepository<HealthCareGynecology, String> {

	Optional<HealthCareGynecology> findByHealthCareVisitId(String visitId);
    // Add custom query methods if needed

	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCareGynecology h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);
	
	boolean existsByHealthCareVisitId(String visitId);

}