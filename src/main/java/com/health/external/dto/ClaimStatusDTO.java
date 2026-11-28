package com.health.external.dto;

import lombok.Data;

@Data
public class ClaimStatusDTO {
    private String claimId;
    private String patientPartyId;
    private String providerId;
    private String payerId;
}
