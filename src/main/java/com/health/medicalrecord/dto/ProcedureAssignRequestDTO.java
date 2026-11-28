package com.health.medicalrecord.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureAssignRequestDTO implements ProcedureDTO {
	private String healthCareProcedureAssignId;
    private String codeType;
    private String codeId;
    private String procedureCode;
    private String shortDescription;
    private BigDecimal price;
    private String procedureNotes;
}