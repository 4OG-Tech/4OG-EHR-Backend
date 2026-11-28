package com.health.calendar.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.medicalrecord.dto.AppointmentReminderDTO;
import com.health.model.entity.HealthCareCalendar;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Repository
public interface CalendarRepository extends JpaRepository<HealthCareCalendar, String> {
	
	    @Query("SELECT h FROM HealthCareCalendar h WHERE h.partyId = :partyId AND DATE(h.date) = :date")
	    List<HealthCareCalendar> findByPartyIdAndDate(@Param("partyId") String partyId, @Param("date") LocalDate date);
	    
	    @Query("SELECT a FROM HealthCareCalendar a WHERE a.partyId = :partyId AND a.date IN :dates")
	    List<HealthCareCalendar> findByPartyIdAndDates(@Param("partyId") String partyId, @Param("dates") List<LocalDate> dates);

	    @Query("SELECT new map( " +
	    	       "  f.calendarId as calendarId, " +
	    	       "  FUNCTION('DATE_FORMAT', f.followUpDate, '%Y-%m-%d %h:%i %p') as followUpDate, " +
	    	       "  h.description as description) " +
	    	       "FROM HealthCareVisitFollowUp f " +
	    	       "JOIN HealthCareCalendar h ON f.calendarId = h.calendarId " +
	    	       "WHERE f.healthCareVisitId = :visitId")
	    	Map<String, Object> findFollowUpByVisitId(@Param("visitId") String visitId);
		
	    boolean existsByPartyIdAndDateAndFromDate(String partyId, LocalDate date, java.time.LocalDateTime fromDate);

	    @Query("SELECT c FROM HealthCareCalendar c WHERE c.healthCareVisitId = :visitId")
	    Optional<HealthCareCalendar> findByVisitId(@Param("visitId") String visitId);
	    
	    List<HealthCareCalendar> findByPartyIdAndDateAndQueueStatus(String partyId, LocalDate date, String queueStatus);

		List<HealthCareCalendar> findByHealthCareVisitId(String visitId);
		
		boolean existsByHealthCareVisitId(String visitId);

		@Query("SELECT new com.health.medicalrecord.dto.AppointmentReminderDTO(" +
		        "hc.calendarId, hc.partyId, hc.partyIdTo, hc.fromDate, " +
		        "hc.reminderSent6, hc.reminderSent12, hc.reminderSent24, " +
		        "p.firstName, p.lastName, p.reminderSmsInterval, p.personalTitle, hc.appointmentTimezone, hc.fromDateUtcTimestamp) " +
		        "FROM HealthCareCalendar hc JOIN Person p ON hc.partyId = p.partyId " +
		        "WHERE p.textNotifications = 'Y' " +
		        "AND p.reminderSmsInterval IS NOT NULL " +
		        "AND hc.isRequest IS NULL " +
		        "AND hc.partyIdTo IS NOT NULL " +
		        "AND hc.fromDateUtcTimestamp > CURRENT_TIMESTAMP " +
		        "AND ( " +
		        "    (p.reminderSmsInterval = '6' AND (hc.reminderSent6 = false OR hc.reminderSent6 IS NULL)) OR " +
		        "    (p.reminderSmsInterval = '12' AND (hc.reminderSent12 = false OR hc.reminderSent12 IS NULL)) OR " +
		        "    (p.reminderSmsInterval = '24' AND (hc.reminderSent24 = false OR hc.reminderSent24 IS NULL)) " +
		        ")")
		 List<AppointmentReminderDTO> fetchPendingAppointmentReminders();
		
		@Modifying
	    @Transactional
	    @Query(value = "UPDATE HEALTH_CARE_CALENDAR SET REMINDER_SENT_6 = '1' WHERE CALENDAR_ID = :calendarId", nativeQuery = true)
	    void markReminderSent6(@Param("calendarId") String calendarId);

	    @Modifying
	    @Transactional
	    @Query(value = "UPDATE HEALTH_CARE_CALENDAR SET REMINDER_SENT_12 = '1' WHERE CALENDAR_ID = :calendarId", nativeQuery = true)
	    void markReminderSent12(@Param("calendarId") String calendarId);

	    @Modifying
	    @Transactional
	    @Query(value = "UPDATE HEALTH_CARE_CALENDAR SET REMINDER_SENT_24 = '1' WHERE CALENDAR_ID = :calendarId", nativeQuery = true)
	    void markReminderSent24(@Param("calendarId") String calendarId);


}
