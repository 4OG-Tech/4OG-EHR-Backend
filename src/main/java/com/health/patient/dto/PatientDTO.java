package com.health.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PatientDTO {
	private String partyId;
	
	@NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Gender is required")
    private String gender;

    private String birthdate;
    
    @Email(message = "Invalid email format")
    private String email;

    private String phone;    
    private String countryCode;
    private String mobileCountryCode;
    
    //patient Intakes form 
    
    
}