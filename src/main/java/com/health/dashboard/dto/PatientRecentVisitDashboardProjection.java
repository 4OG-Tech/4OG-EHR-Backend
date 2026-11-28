package com.health.dashboard.dto;

import java.sql.Timestamp;
import java.time.LocalDate;


public interface PatientRecentVisitDashboardProjection {

	String getDescription();
	String getProviderName();
    Long getHealthCareVisitId();
    Timestamp getCreatedStamp();
    String getVisitTime();
    LocalDate getVisitDate();
}

