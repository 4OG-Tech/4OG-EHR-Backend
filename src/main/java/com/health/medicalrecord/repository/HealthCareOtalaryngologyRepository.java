package com.health.medicalrecord.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.HealthCareOtolaryngology;

import jakarta.transaction.Transactional;

@Repository
public interface HealthCareOtalaryngologyRepository  extends JpaRepository<HealthCareOtolaryngology, String>{

	Optional<HealthCareOtolaryngology> findByHealthCareVisitId(String healthCareVisitId);

	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCareOtolaryngology h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);
	
	boolean existsByHealthCareVisitId(String visitId);


}
