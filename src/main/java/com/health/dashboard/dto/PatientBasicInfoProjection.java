package com.health.dashboard.dto;

import java.time.LocalDate;

public interface PatientBasicInfoProjection {
	String getFirstName();
	String getLastName();
	String getPersonalTitle();
    LocalDate getBirthDate();
    String getBloodGroupId();
}