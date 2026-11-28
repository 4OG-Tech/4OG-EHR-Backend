package com.health.patientIntake.dto;


import com.health.calendar.dto.AppointmentDTO;
import com.health.patient.dto.PatientDTO;

import lombok.Data;

@Data
public class PatientIntakeFormRequestDTO {
	private String type;
	private String partyIdFrom;
	private PatientDTO patientDto;
	private AppointmentDTO appointmentDTO;
}