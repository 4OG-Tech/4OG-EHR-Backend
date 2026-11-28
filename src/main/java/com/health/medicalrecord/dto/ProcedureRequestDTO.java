package com.health.medicalrecord.dto;

import java.math.BigDecimal;
import lombok.Data;
import java.util.List;

@Data
public class ProcedureRequestDTO implements ProcedureDTO {
	private String healthCareProcedureId;
	private String healthCareVisitId;
    private String patientId;
    private String codeType;
    private String codeId;
    private String procedureCode;
    private String shortDescription;
    private BigDecimal price;
    private String procedureNotes;
    private String status;
    private String addFavourites;
    private List<String> labels;
}