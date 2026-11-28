package com.health.medicalrecord.dto;

import lombok.Data;

/**
 * DTO representing the search result for medical status (functional/cognitive).
 */
@Data
public class StatusResponseDTO {
    private String codeType;
    private String shortDescription;
    private String codeId;
}
