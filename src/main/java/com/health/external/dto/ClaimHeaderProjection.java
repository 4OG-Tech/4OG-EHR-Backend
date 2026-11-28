package com.health.external.dto;

public interface ClaimHeaderProjection {
    String getClaimId();
    String getPatientId();
    String getPatientName();
    String getPatientControlNumber();
    String getProviderId();
    String getProviderName();
    String getClaimStatus();
    String getPayerId();
    String getPayerName();
}
