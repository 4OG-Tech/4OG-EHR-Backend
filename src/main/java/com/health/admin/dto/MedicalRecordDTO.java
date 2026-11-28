package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Timestamp;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordDTO {
    private String healthCareVisitId;
    private String statusId;
    private Timestamp fromDate;
    private Timestamp thruDate;
    private String userLoginId;
    private String doctorId;
    private String firstName;
    private String lastName;
    private Long totalRows;
    
    // For nested response
    private String partyId;
    private Map<String, Object> relation;
    private Map<String, Object> details;
}