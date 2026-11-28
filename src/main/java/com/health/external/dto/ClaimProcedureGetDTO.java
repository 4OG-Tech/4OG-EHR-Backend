package com.health.external.dto;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import lombok.Data;

@Data
public class ClaimProcedureGetDTO {

    private String procedureCode;
    private String procedureDescription;
    private String measurementUnit;
    private String serviceUnitCount;
    private BigDecimal charges;
    private List<String> diagnosisPointers;
    private String placeOfServiceCode;
    private String serviceCodeDescription;
    private String serviceStartDate;
    private String serviceEndDate;
    private String healthCareVisitId;
    private String visitStartDate;
    private String visitEndDate;

    public ClaimProcedureGetDTO(String procedureCode, String procedureDescription, String measurementUnit, String serviceUnitCount,
            BigDecimal charges, String diagnosisPointers,
            String placeOfServiceCode, String serviceCodeDescription, String serviceStartDate, String serviceEndDate, String healthCareVisitId,
            String visitStartDate, String visitEndDate) {

        this.procedureCode = procedureCode;
        this.procedureDescription = procedureDescription;
        this.measurementUnit = measurementUnit;
        this.serviceUnitCount = serviceUnitCount;
        this.charges = charges;
        this.diagnosisPointers = Arrays.asList(diagnosisPointers.split(","));
        this.placeOfServiceCode = placeOfServiceCode;
        this.serviceCodeDescription = serviceCodeDescription;
        this.serviceStartDate = serviceStartDate;
        this.serviceEndDate = serviceEndDate;
        this.healthCareVisitId = healthCareVisitId;
        this.visitStartDate = visitStartDate;
        this.visitEndDate = visitEndDate;
    }

}
