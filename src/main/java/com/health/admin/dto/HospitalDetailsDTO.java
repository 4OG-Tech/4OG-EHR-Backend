package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalDetailsDTO {
    private String partyId;
    private Map<String, Object> details;
    private Map<String, Object> time;
    private String country;
    private Map<String, Object> source;
    private Map<String, Object> subscriptionService;
    private Map<String, Object> deactivateUser;
    private Map<String, Object> hospitalUserCount;
    private Boolean status;
    private String errmsg;
}