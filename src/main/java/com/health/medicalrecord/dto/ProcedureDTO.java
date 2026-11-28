package com.health.medicalrecord.dto;

import java.math.BigDecimal;

public interface ProcedureDTO {
    String getCodeType();
    String getCodeId();
    String getProcedureCode();
    String getShortDescription();
    BigDecimal getPrice();
    String getProcedureNotes();
    void setProcedureNotes(String notes);
}