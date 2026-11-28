package com.health.calendar.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.health.common.service.LocalDateTimeSerializer;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDTO {
    
    // Common field for all operations
    private String calendarId;  // Required for Update & Delete, Optional for Create
    
    private String visitId;
    
    // Fields needed for Create & Update
    private String partyId;
    private String partyIdTo;
    private LocalDate date;
    
    private String tokenNumber;
    private String queueStatus;
   
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fromDate;
    
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime thruDate;
    
    private String appointmentType;
    private String appointmentDesc;
    private String visitType;
    private String description;
    
    private String statusId;
    
    private String highlightColor;
    
    private String doctorName;
    private String patientName;
    private String patientUserLoginId;
    private String specialty;
    
	public static Object builder() {
		return null;
	}
	
	private String timeZone;
	private String meetLink;
	private String smsMessage;
	
	private String isConfirmationRequire;
}
