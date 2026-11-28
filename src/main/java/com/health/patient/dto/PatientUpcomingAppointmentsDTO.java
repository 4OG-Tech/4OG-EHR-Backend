package com.health.patient.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for Patient's Upcoming Appointments.
 */
@Data
public class PatientUpcomingAppointmentsDTO {
    private String partyId;
    private String calendarId;
    private String partyIdTo;
    private String firstName;
    private String lastName;
    private String userLoginId;
    private String healthCareVisitId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String title;
}
