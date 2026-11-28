package com.health.external.dto;

import lombok.Data;

@Data
public class ClaimDiagnosisDTO {

    private String diagnosisCode;
    private String healthCareVisitId;
    private String diagnosisDescription;
    private String diagnosisTypeCode;
    private String position;
    private String visitStartDate;
    private String visitEndDate;

}
