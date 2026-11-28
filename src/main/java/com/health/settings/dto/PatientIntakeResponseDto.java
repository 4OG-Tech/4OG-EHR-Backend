package com.health.settings.dto;

import lombok.Data;

@Data
public class PatientIntakeResponseDto {
    private String doctorName;
    private String patientName;
    private String userLoginId;
    private String countryCode;
    private String mobileNumber;
    private String birthDate;
    private String gender;
    private String emailId;
    private String description;
    private String date;
    private String time;
}

