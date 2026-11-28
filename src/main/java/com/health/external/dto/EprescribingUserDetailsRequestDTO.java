package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EprescribingUserDetailsRequestDTO {

	private String partyId;
    private String firstName;
    private String lastName;
    private String birthDate;
    private String mobileNumber;
    private String userLoginId;
    private String ssn;
    private String dea;
    private String npi;
    private String epcs;
}