package com.health.external.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class ClaimDiagnosisGetDTO {

    private String healthCareVisitId;
    private String diagnosisCode;
    private String diagnosisTypeCode;
    private String diagnosisDescription;
    private String position;
    private String codeWithDescription;
    private LocalDate visitStartDate;
    private LocalDate visitEndDate;

    public ClaimDiagnosisGetDTO(String healthCareVisitId, String diagnosisCode, String diagnosisTypeCode, String diagnosisDescription, String position, String codeWithDescription, LocalDate visitStartDate, LocalDate visitEndDate) {
        this.healthCareVisitId = healthCareVisitId;
        this.diagnosisCode = diagnosisCode;
        this.diagnosisTypeCode = diagnosisTypeCode;
        this.diagnosisDescription = diagnosisDescription;
        this.position = position;
        this.codeWithDescription = codeWithDescription;
        this.visitStartDate = visitStartDate;
        this.visitEndDate = visitEndDate;
    }
}
