package com.health.dashboard.dto;

import java.time.LocalDate;

public interface PatientDashboardDiagnosisProjection {

	String getHealthCareDiagnosisId();
    String getIcd10CmId();
    String getSnomedCt();
    String getPartyId();
    String getDescription();
    String getShortDescription();
    LocalDate getFromDate();
}
