package com.health.medicalrecord.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HealthCareLabEmailAssignRequestDTO {
    private String labId;
    private String emailLab;
    private String nameLab;
    private String mobileCountryCode;
    private String countryCode;
    private String mobile;
    private String phoneNumber;
}
