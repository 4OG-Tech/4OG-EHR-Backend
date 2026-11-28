package com.health.patientIntake.dto;

import java.util.List;

import lombok.Data;

@Data
public class PartyDoctorInfoDTO {
	private String partyIdFrom;
    private String partyIdTo;
    private String firstName;
    private String lastName;
    private String roleTypeIdTo;
    private List<String> speciality;
}
