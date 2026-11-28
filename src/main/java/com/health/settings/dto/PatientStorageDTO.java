package com.health.settings.dto;

import lombok.Data;

@Data
public class PatientStorageDTO {
    private String patientId;
    private String patientName;
    private String email;
    private String lastVisitDate;
    private String storageUsed;
}

