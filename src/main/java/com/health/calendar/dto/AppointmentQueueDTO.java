package com.health.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AppointmentQueueDTO {
	 private String calendarId;
	    private String visitId;
	    private String tokenNumber;
	    private String patientId;
	    private String name;
	    private String statusId;
	    private String date;
	    private String appointmentTime;
	    private String status;
	    private String expectedTime;
}
