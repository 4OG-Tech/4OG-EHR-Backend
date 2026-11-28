package com.health.medicalrecord.dto;

import java.math.BigDecimal;

public interface ListFavouriteProcedureDTO {

	String getProcedureAssignId();
    String getIcd();
    String getCpt();
    String getHcpcs();
    String getSnomed();
    String getProcedureCodeId();
    String getProcedureCode();
    String getProcedureNotes();
    String getShortDescription();
    BigDecimal getPrice();
    String getDoctorPartyId();

}
