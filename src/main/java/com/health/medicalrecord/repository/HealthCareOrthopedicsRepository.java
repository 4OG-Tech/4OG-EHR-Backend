package com.health.medicalrecord.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareOrthopedics;

import jakarta.transaction.Transactional;

@Repository
public interface HealthCareOrthopedicsRepository extends JpaRepository<HealthCareOrthopedics, String> {

	Optional<HealthCareOrthopedics> findByHealthCareVisitId(String visitId);
    // Additional custom methods can be defined here if needed

	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCareOrthopedics h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);
	
	boolean existsByHealthCareVisitId(String visitId);

}