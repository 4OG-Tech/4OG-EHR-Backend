package com.health.medicalrecord.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class VitalDto {
	private String resultId;
    private String type;//Systolic BP
    private String result;//110
    private String unit;//kilograms
    private String resultUnit;//29463-7
    private String referenceRange;//120-90
    private String abnormal;//N
    private String createDated;
    private String lastUpdated;
    private String createdBy;
}

