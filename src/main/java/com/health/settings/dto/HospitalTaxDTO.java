package com.health.settings.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HospitalTaxDTO {
    private String taxCodeId;
    private String productId;
    private String hospitalPartyId;
    private String description;
    private BigDecimal taxPercentage;
    private Boolean setAsDefault;    
}
