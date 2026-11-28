package com.health.medicalrecord.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareCardiology;

@Repository
public interface HealthCareCardiologyRepository  extends JpaRepository<HealthCareCardiology, String>{


	
	Optional<HealthCareCardiology> findByHealthCareVisitId(String healthCareVisitId);
	
	@Transactional
    @Modifying
    @Query("DELETE FROM HealthCareCardiology h WHERE h.healthCareVisitId = :visitId")
    void deleteByVisitId(@Param("visitId") String visitId);
	
	boolean existsByHealthCareVisitId(String visitId);


}
