package com.health.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO returned to the frontend after claim validation.
 * Provides structured validation results with clear status indicators.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimValidationResultDTO {

    /**
     * Validation history record ID for audit trail
     */
    @JsonProperty("validationHistoryId")
    private String validationHistoryId;

    /**
     * Validation status: SUCCESS, VALIDATION_ERRORS, TECHNICAL_ERROR
     */
    @JsonProperty("status")
    private ValidationStatus status;

    /**
     * Indicates whether the claim can be submitted
     */
    @JsonProperty("canSubmit")
    private boolean canSubmit;

    /**
     * User-friendly message summarizing the validation result
     */
    @JsonProperty("message")
    private String message;

    /**
     * Claim reference identifier
     */
    @JsonProperty("claimReference")
    private String claimReference;

    /**
     * Control number from Optum
     */
    @JsonProperty("controlNumber")
    private String controlNumber;

    /**
     * Total count of errors
     */
    @JsonProperty("errorCount")
    @Builder.Default
    private int errorCount = 0;

    /**
     * Total count of warnings
     */
    @JsonProperty("warningCount")
    @Builder.Default
    private int warningCount = 0;

    /**
     * List of validation errors
     */
    @JsonProperty("errors")
    @Builder.Default
    private List<OptumValidationErrorDTO> errors = new ArrayList<>();

    /**
     * List of warnings (if applicable)
     */
    @JsonProperty("warnings")
    @Builder.Default
    private List<OptumValidationErrorDTO> warnings = new ArrayList<>();

    /**
     * Detailed edit responses from Optum
     */
    @JsonProperty("editResponses")
    @Builder.Default
    private List<OptumEditResponseDTO> editResponses = new ArrayList<>();

    /**
     * Timestamp when validation was performed
     */
    @JsonProperty("validatedAt")
    private LocalDateTime validatedAt;

    /**
     * Validation status enum
     */
    public enum ValidationStatus {
        SUCCESS,
        VALIDATION_ERRORS,
        TECHNICAL_ERROR
    }
}
