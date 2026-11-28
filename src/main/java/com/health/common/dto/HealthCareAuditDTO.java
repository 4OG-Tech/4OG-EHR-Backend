package com.health.common.dto;

import java.sql.Date;

import lombok.Data;

@Data
public class HealthCareAuditDTO {

    private String auditLogId;
    private String parentId;
    private String partyIdFrom;
    private String partyIdTo;
    private String roleTypeIdFrom;
    private String roleTypeIdTo;
    private Date timeStamp;
    private String type;
    private String action;
    private String rowId;
    private String oldValue;
    private String newValue;
    private String description;
    private String rowSum;
    private String masterType;
    private String apiLogs;
    private String geoLocation;
    private String userAgent;
    private String jsessionId;
    private String productId;
}