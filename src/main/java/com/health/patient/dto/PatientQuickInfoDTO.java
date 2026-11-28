package com.health.patient.dto;

import java.util.Date;

import lombok.Data;

@Data
public class PatientQuickInfoDTO {

	private String dateCreated;
    private String uHiD;
    private Date birthDate;
    private String age;
    private String gender;
    private String bloodGroupId;
}
