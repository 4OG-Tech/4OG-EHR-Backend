package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimHeaderGetDTO {

    private String paymentResponsibilityLevelCode;
    private String claimFilingCode;
    private String benefitsAssignmentCertificationIndicator;
    private String planParticipationCode;
    private String releaseInformationCode;
    private String patientControlNumber;
}
