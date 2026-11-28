package com.health.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents detailed edit information from Optum's Professional Claims Validation API.
 * Maps to entries in the "editResponses" array of the Optum response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptumEditResponseDTO {

    /**
     * Edit code identifier
     */
    @JsonProperty("editCode")
    private String editCode;

    /**
     * Description of the edit
     */
    @JsonProperty("editDescription")
    private String editDescription;

    /**
     * Severity level of the edit (e.g., "ERROR", "WARNING", "INFO")
     */
    @JsonProperty("editSeverity")
    private String editSeverity;

    /**
     * Field name associated with this edit
     */
    @JsonProperty("fieldName")
    private String fieldName;

    /**
     * Rejection reason if applicable
     */
    @JsonProperty("rejectionReason")
    private String rejectionReason;

    /**
     * Additional context or notes
     */
    @JsonProperty("notes")
    private String notes;
}
