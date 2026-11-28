package com.health.external.dto;

import java.util.List;

import lombok.Data;

@Data
public class ServiceLineDTO {
    private String procedureIdentifier;
    private String lineItemChargeAmount;
    private String procedureCode;
    private String measurementUnit;
    private String serviceUnitCount;
    private String serviceStartDate;
    private List<String> diagnosisCodePointers;
}
