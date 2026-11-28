package com.health.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class PayerResponseDTO {
	
	@JsonProperty("Type")
    private String type;

    @JsonProperty("Name")
    private String name;

    @JsonProperty("ApexPayerId")
    private String apexPayerId;

    @JsonProperty("PayerId")
    private String payerId;

    @JsonProperty("NationalPayerId")
    private String nationalPayerId;

    @JsonProperty("EraAvailability")
    private String eraAvailability;

    @JsonProperty("OffersEligibility")
    private boolean offersEligibility;

    @JsonProperty("ClaimEnrollmentRequired")
    private boolean claimEnrollmentRequired;
    
 // Extra field for combined value
    private String displayName;

    public void setPayerId(String payerId) {
        this.payerId = payerId;
        updateDisplayName();
    }

    public void setName(String name) {
        this.name = name;
        updateDisplayName();
    }

    private void updateDisplayName() {
        if (this.payerId != null && this.name != null) {
            this.displayName = this.payerId + " : " + this.name;
        }
    }
}
