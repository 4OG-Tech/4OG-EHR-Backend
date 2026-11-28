package com.health.common.dto;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
public class AuditLogSummaryDTO {
    private String partyIdFrom;
    private String partyIdTo;
    private String type;
    private String action;
    private String description;
    private String masterType;
    private String doctorName;
    private String patientName;
    private String createdDate;
    
    @JsonIgnore
    private transient java.sql.Timestamp timeStamp;

    public AuditLogSummaryDTO(String partyIdFrom, String partyIdTo, String type, 
                               String action, String description, String masterType, Timestamp timeStamp) {
        this.partyIdFrom = partyIdFrom;
        this.partyIdTo = partyIdTo;
        this.type = type;
        this.action = action;
        this.description = description;
        this.masterType = masterType;
        this.timeStamp = timeStamp;
    }
}
