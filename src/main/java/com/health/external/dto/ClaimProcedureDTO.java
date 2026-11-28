package com.health.external.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;


@Data
public class ClaimProcedureDTO {

    private String healthCareVisitId;
    private String procedureCode;
    private String procedureDescription;
    private String measurementUnit;
    private String serviceUnitCount;
    private BigDecimal charges;
    private List<String> diagnosisPointers;
    private String placeOfServiceCode;
    private String serviceStartDate;
    private String serviceEndDate;
    private String visitStartDate;
    private String visitEndDate;

}
