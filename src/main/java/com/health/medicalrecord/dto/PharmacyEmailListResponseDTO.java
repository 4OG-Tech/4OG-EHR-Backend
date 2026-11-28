package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PharmacyEmailListResponseDTO {
    private String pharmacyId;
    private String pharmacyName;
    private String userLoginId; 
    private String contactNumber;
    private String countryCode;
}
