package com.health.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an individual validation error from Optum's Professional Claims Validation API.
 * Maps to entries in the "errors" array of the Optum response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptumValidationErrorDTO {

    /**
     * Error code (e.g., "ABK", "XYZ")
     */
    @JsonProperty("code")
    private String code;

    /**
     * Human-readable error message
     */
    @JsonProperty("message")
    private String message;

    /**
     * Field identifier where the error occurred (e.g., "01-2", "serviceLine[0].procedure")
     */
    @JsonProperty("field")
    private String field;

    /**
     * Invalid value that caused the error
     */
    @JsonProperty("value")
    private String value;

    /**
     * Location within the claim structure
     */
    @JsonProperty("location")
    private String location;

    /**
     * Error severity (e.g., "ERROR", "WARNING")
     */
    @JsonProperty("severity")
    private String severity;

    /**
     * Detailed description of the validation error
     */
    @JsonProperty("description")
    private String description;
}
