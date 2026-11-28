package com.health.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentVisitDTO {
    
    private String visitId; // Changed from int to String
    private String doctor;
    private String UHid;
    private String patient;
    private String status;
    private String visitReason;
    private String visitDate;
    private String visitTime;

}