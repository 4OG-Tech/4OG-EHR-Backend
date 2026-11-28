package com.health.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListPatientDTO {
    private String uhid;
	private String name;
    private String age;
    private String gender;
    private String phone;
    private String email;
    private String lastVisit;
    private String status;
}
