package com.health.pharmacyorder.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class HealthCareDrugDTO {
    private String rxNorm;
    private String shortDescription;
    private String sigDirections;
    private String strength;
    private String healthCareDeliveryId;
    private String healthCareDrugId;
    private BigDecimal dispQuantity;
    private String daysSupplied;
    private BigDecimal refills;
    private String notes;
    private String drugName;
}
