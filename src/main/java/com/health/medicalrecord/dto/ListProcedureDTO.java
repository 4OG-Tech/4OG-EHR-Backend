package com.health.medicalrecord.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Set;
public interface ListProcedureDTO {

	String getProcedureId();
    String getIcd();
    String getCpt();
    String getHcpcs();
    String getSnomed();
    String getProcedureCodeId();
    String getProcedureCode();
    String getProcedureNotes();
    String getStatus();
    String getShortDescription();
    Timestamp getFromDate();
    BigDecimal getPrice();
    String getCreatedStamp();
    String getLastUpdatedStamp();
    String getUserFullname();
    Set<String> labels();
}
