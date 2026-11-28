package com.health.common.dto;

import lombok.Data;

@Data
public class AuditReportDTO {
    private String doctorPartyId;
    private String patientPartyId;
    private String doctorName;
    private String patientName;
    private String action;
    private String type;
    private String timestamp;
    private String description;
}