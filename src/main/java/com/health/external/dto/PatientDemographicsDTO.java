package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientDemographicsDTO {

	private String firstName;
    private String lastName;
    private String gender;
    private String birthDate;
    private String address1;
    private String address2;
    private String city;
    private String postalCode;
    private String country;
    private String state;
}