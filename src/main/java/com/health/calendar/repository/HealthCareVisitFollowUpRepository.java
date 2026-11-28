package com.health.calendar.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareVisitFollowUp;

public interface HealthCareVisitFollowUpRepository extends JpaRepository<HealthCareVisitFollowUp, String> {
	
	 	@Transactional
	    @Modifying
	    @Query("DELETE FROM HealthCareVisitFollowUp h WHERE h.healthCareVisitId = :visitId")
	    void deleteByVisitId(@Param("visitId") String visitId);
	
}
