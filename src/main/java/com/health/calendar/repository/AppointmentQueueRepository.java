package com.health.calendar.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.health.model.entity.HealthCareCalendar;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

@Repository
public interface AppointmentQueueRepository extends JpaRepository<HealthCareCalendar, String>, PagingAndSortingRepository<HealthCareCalendar, String> {

    @Query(value = "SELECT " +
            "HCC.CALENDAR_ID, " +
            "HCC.HEALTH_CARE_VISIT_ID, " +
            "HCC.TOKEN_NUMBER, " +
            "HCC.PARTY_ID_TO AS PATIENT_ID, " +
            "CONCAT(P.FIRST_NAME, ' ', P.LAST_NAME) AS PATIENT_NAME, " +
            "PS.STATUS_ID, " +
            "HCC.DATE, " +
            "TIME(HCC.FROM_DATE) AS APPOINTMENT_TIME, " +
            "HCC.QUEUE_STATUS, " +
            "TIME_FORMAT(HCC.LAST_UPDATED_STAMP, '%H:%i:00') AS STATUS_DATE " +
            "FROM HEALTH_CARE_CALENDAR HCC " +
            "JOIN PARTY_RELATIONSHIP PR ON HCC.PARTY_ID = PR.PARTY_ID_TO " +
            "JOIN PERSON P ON HCC.PARTY_ID_TO = P.PARTY_ID " +
            "JOIN PARTY PS ON PS.PARTY_ID = P.PARTY_ID " +
            "WHERE PR.ROLE_TYPE_ID_TO != 'PATIENT' " +
            "AND HCC.PARTY_ID = :partyId " +
            "AND DATE(HCC.FROM_DATE) = CURDATE() " +
            "AND (HCC.QUEUE_STATUS IN ('InProgress', 'Waiting')OR HCC.QUEUE_STATUS IS NULL) "+
            "ORDER BY HCC.FROM_DATE", nativeQuery = true)
    Page<Object[]> findAppointmentQueue(@Param("partyId") String partyId, Pageable pageable);

    @Query(value = "SELECT DEFAULT_TIME_SLOT FROM DOCTOR_DATE_SCHEDULE " +
            "WHERE PARTY_ID = :partyId " +
            "AND DATE(DATE) = CURDATE() " +
            "LIMIT 1", nativeQuery = true)
    String findDefaultTimeSlot(@Param("partyId") String partyId);
    
    @Modifying
    @Transactional
    @Query("UPDATE HealthCareCalendar h SET h.tokenNumber = :token WHERE h.calendarId = :calendarId")
    void updateTokenNumberByCalendarId(@Param("calendarId") String calendarId, @Param("token") Integer token);

}
