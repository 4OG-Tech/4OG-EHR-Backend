package com.health.calendar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.CalendarEvent;

@Repository
public interface CalendarEventRepository extends JpaRepository<CalendarEvent, String>{
   
	@Query("SELECT ce.hangoutLink FROM CalendarEvent ce WHERE ce.healthCareCalendar.calendarId = :calendarId")
    String findHangoutLinkByCalendarId(@Param("calendarId") String calendarId);

	@Query("SELECT ce FROM CalendarEvent ce WHERE ce.healthCareCalendar.calendarId = :calendarId")
    List<CalendarEvent> findByCalendarId(@Param("calendarId") String calendarId);
}
