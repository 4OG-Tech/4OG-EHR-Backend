package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminPatientDTO {
    private String partyId;
    private String name;
    private String orgName;
    private String email;
    private String mobileNo;
    private String gender;
    private String status;
    private String country;
    private String createdDate;
}
