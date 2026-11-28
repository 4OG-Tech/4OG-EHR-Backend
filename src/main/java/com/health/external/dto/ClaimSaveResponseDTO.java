package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClaimSaveResponseDTO {
    private String claimId;
    private String patientControlNumber;
}
