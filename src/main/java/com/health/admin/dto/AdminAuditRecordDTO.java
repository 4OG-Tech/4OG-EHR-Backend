package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAuditRecordDTO {
    private String dateTime;
    private String type;
    private String action;
    private String particulars;
    private String description;
}
