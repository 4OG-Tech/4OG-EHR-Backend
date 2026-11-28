package com.health.dashboard.dto;

import java.time.LocalDate;

public interface PatientAppointmentDashboardProjection {
	String getProviderName();
	String getAppointmentTime();
	LocalDate getFromDate();
}
