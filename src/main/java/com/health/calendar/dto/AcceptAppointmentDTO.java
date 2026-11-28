package com.health.calendar.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcceptAppointmentDTO {
    
    private String calendarId;
    private String partyId;
    private String partyIdTo;
    private String isRequest;
    private String appointmentType;
    private String appointmentDesc;
    private String visitType;
    private String description;
    public static Object builder() {
        return null;
    }
    private String timeZone;
    private String meetLink;
    
}
