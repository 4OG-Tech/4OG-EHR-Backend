package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalListDTO {
    private String partyId;
    private String groupName;
    private String firstName;
    private String middleName;
    private String lastName;
    private String userLoginId;
    private String mobileCountryCode;
    private String createdStamp;
    private String statusId;
    private String subscriptionStatus;
    private String featureId;
    private Long totalRows;
    
    // For nested response
    private String country;
    private List<Map<String, Object>> deactivateUser;
    private List<Map<String, Object>> lastVisit;
    private Map<String, Object> details;
}