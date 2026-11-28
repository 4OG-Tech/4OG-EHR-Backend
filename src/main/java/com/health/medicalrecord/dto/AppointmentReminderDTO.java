package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AppointmentReminderDTO {
    private String calendarId;
    private String partyId;
    private String partyIdTo;
    private LocalDateTime fromDate;
    private Boolean reminderSent6;
    private Boolean reminderSent12;
    private Boolean reminderSent24;
    private String firstName;
    private String lastName;
    private String reminderSmsInterval;
    private String personalTitle;
    private String timeZone;
    private LocalDateTime fromDateUtcTimestamp;
}
