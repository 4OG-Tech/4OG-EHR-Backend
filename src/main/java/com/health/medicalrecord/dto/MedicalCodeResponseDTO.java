package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * A generic response wrapper for returning medical codes of any type (ICD, SNOMED, CPT, etc.).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalCodeResponseDTO {
    private String codeType;
    private String subType;
    private List<?> data;
}
