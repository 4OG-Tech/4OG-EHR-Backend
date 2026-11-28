package com.health.settings.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HospitalTaxListDTO {

    private String taxCodeId;
    private BigDecimal fixedAmount;
    private String description;
    private boolean setAsDefault; 
    
    public HospitalTaxListDTO(String taxCodeId, BigDecimal fixedAmount, String description, String setAsDefault) {
        this.taxCodeId = taxCodeId;
        this.fixedAmount = fixedAmount;
        this.description = description;
        this.setAsDefault = "Y".equalsIgnoreCase(setAsDefault);
    }
}
