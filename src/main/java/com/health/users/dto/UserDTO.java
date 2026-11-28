package com.health.users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {
	private String partyId;
	
	@NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;
    
    private String title;
    
    @NotBlank(message = "Role is required")
    private String role;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Mobile number is required")
    private String phone;

    private String countryCode;
    private String mobileCountryCode;
    private String specialityId;
    private String specialityName;
    private String isCustomSpeciality;
    private String labName;
    private String pharmacyName;
}