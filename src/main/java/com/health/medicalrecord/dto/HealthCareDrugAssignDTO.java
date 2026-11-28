package com.health.medicalrecord.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HealthCareDrugAssignDTO {
    
    private String healthCareDrugAssignId;
    private String doctorPartyId;
    private String shortDescription;
    private String rxNorm;
    private String strength;
    private BigDecimal quantity;
    private BigDecimal refills;
    private String drugCode;
    private String dataFrom;
    private String companyName;

}
