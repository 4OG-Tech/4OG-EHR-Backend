package com.health.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses Optum's Professional Claims Validation API response.
 * Handles both successful validations (HTTP 200, status="VALID") and
 * business validation errors (HTTP 400, status="EDITS").
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptumValidationResponseDTO {

    /**
     * Validation status: "VALID", "EDITS", "ERROR"
     */
    @JsonProperty("status")
    private String status;

    /**
     * Control number for this validation request
     */
    @JsonProperty("controlNumber")
    private String controlNumber;

    /**
     * Trading partner service ID
     */
    @JsonProperty("tradingPartnerServiceId")
    private String tradingPartnerServiceId;

    /**
     * Claim reference identifier
     */
    @JsonProperty("claimReference")
    private String claimReference;

    /**
     * List of validation errors
     */
    @JsonProperty("errors")
    @Builder.Default
    private List<OptumValidationErrorDTO> errors = new ArrayList<>();

    /**
     * Detailed edit responses
     */
    @JsonProperty("editResponses")
    @Builder.Default
    private List<OptumEditResponseDTO> editResponses = new ArrayList<>();

    /**
     * Checks if the claim passed validation
     * @return true if status is "VALID" or "SUCCESS"
     */
    public boolean isValid() {
        return "VALID".equalsIgnoreCase(status) || "SUCCESS".equalsIgnoreCase(status);
    }

    /**
     * Checks if the response contains business validation errors (status="EDITS")
     * @return true if status is "EDITS"
     */
    public boolean hasBusinessValidationErrors() {
        return "EDITS".equalsIgnoreCase(status);
    }

    /**
     * Checks if there are any errors in the errors list
     * @return true if errors list is not empty
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }

    /**
     * Gets the count of errors
     * @return number of errors
     */
    public int getErrorCount() {
        return errors != null ? errors.size() : 0;
    }
}
