package com.health.calendar.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.DoctorDate;
import com.health.model.entity.DoctorDateIdCK;


@Repository
public interface DoctorAvailabilityRepository extends JpaRepository<DoctorDate, DoctorDateIdCK> {
    
	@Query("SELECT d.isWorking FROM DoctorDate d WHERE d.id.partyId = :partyId AND d.id.date = :date")
    String findIsWorkingByPartyIdAndDate(@Param("partyId") String partyId, @Param("date") LocalDate date);

	
}