package com.health.settings.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PatientIntakeRequestDto {

    private String doctorName;
    private String patientName; 
    private String gender; 
    private String mobileNumber;
    private String description; 
    private String age;    
    private String emailId;    	
    private String date;  
    private String userLoginId; 
	
}
