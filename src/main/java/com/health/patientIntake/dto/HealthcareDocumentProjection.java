package com.health.patientIntake.dto;

import java.time.LocalDate;

public interface HealthcareDocumentProjection {
    Long getResourceId();
    String getFileName();
    LocalDate getFromDate();
    String getRepositoryCode();
    String getResourceType();
    String getVisitId();
}