package com.health.calendar.dto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorScheduleDTO {
    
	private String partyId;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    
    private String isWorking;
    private int defaultTimeSlot;
    private String allowWebAppointment;
    private String confirmationRequire;
    private List<String> selectedDays;
    private List<TimeSlotDTO> times; // Updated to store time slots
}
