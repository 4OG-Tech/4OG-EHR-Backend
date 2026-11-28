package com.health.medicalrecord.dto;

import java.util.Date;
import java.util.List;
import lombok.Data;
import java.util.Set;

@Data
public class HealthCareReferDTO {

	private String referId;
    private String patientPartyId; 
    private String referredToPartyId; 
    private String referedFromPartyId;
    private String healthCareVisitId; 
    private String patientEmail;
    private String name; 
    private String email; 
    private String mobileCountryCode;
    private String countryCode;
    private String phone; 
    private String notes; 
    private String addFavourites;
    private Date fromTime;
    private Date thruTime;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
    private Set<String> labels;
    private List<String> referralLabels;
}
