package com.health.medicalrecord.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareNeurology;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface HealthCareNeurologyRepository extends JpaRepository<HealthCareNeurology, String> {

	Optional<HealthCareNeurology> findByHealthCareVisitId(String visitId);

	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCareNeurology h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);
	
	boolean existsByHealthCareVisitId(String visitId);

}
