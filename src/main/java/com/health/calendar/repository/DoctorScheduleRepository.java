package com.health.calendar.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;


import com.health.model.entity.DoctorDateSchedule;
import com.health.model.entity.DoctorDateScheduleIdCK;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorDateSchedule, DoctorDateScheduleIdCK> {

    @Transactional
    @Modifying
    @Query("DELETE FROM DoctorDateSchedule d WHERE d.id.partyId = :partyId AND d.id.date = :date")    
    	void deleteByPartyIdAndDate(@Param("partyId") String partyId, @Param("date") LocalDate date);
    
    // New method to fetch doctor schedules
    @Query("SELECT d FROM DoctorDateSchedule d WHERE d.id.partyId = :partyId AND d.id.date = :date")
    List<DoctorDateSchedule> findByPartyIdAndDate(@Param("partyId") String partyId, @Param("date") LocalDate date);
	
    @Query("SELECT d.id.fromTime, d.thruTime, d.allowWebAppointment, d.confirmationRequire, d.defaultTimeSlot " +
            "FROM DoctorDateSchedule d WHERE d.id.partyId = :partyId AND d.id.date = :date")
    List<Object[]> findScheduleDetailsByPartyIdAndDate(@Param("partyId") String partyId, @Param("date") LocalDate date);

}



