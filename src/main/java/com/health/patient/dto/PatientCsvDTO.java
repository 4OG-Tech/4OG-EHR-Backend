package com.health.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PatientCsvDTO {
    private String uhid;
	private String name;
    private String dob;
    private String gender;
    private String phone;
    private String email;
    private String address1;
    private String address2;
    private String city;
    private String postalCode;
    private String state;
    private String country;
}
