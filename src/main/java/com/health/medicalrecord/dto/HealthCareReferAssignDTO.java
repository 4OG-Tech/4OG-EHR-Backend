package com.health.medicalrecord.dto;

import java.util.List;
import lombok.Data;

@Data
public class HealthCareReferAssignDTO {

	private List<String> referAssignIds;
    private String referAssignId;
    private String doctorPartyId;
    private String referredToPartyId;
    private String name;
    private String email;
    private String mobileCountryCode;
    private String countryCode;
    private String phone;
    private String notes;
    private String dataFrom;
}
