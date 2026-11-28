package com.health.patientIntake.dto;

import lombok.Data;

@Data
public class PatientIntakeFormSearchHospitalDTO {
	private String partyIdFrom;
    private String partyIdTo;
    private String firstName;
    private String lastName;
    private String roleTypeIdTo;
}
