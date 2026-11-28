package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordInfoDTO {
    private String partyId;
    private Map<String, Object> relation;
    private Map<String, Object> details;
}