package com.health.external.dto;

import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EprescribingUserResponseDTO {
    private String eprescribingFormId;
    private String partyId;
    private String firstName;
    private String lastName;
    private String groupName;
    private String userLoginId;
    private String mobileNumber;
    private LocalDate birthDate;
    private String ssn;
    private String dea;
    private String npi;
    private String epcsStatus;
    private String eprescribingStatus;
    private Integer progressStage;

    private String partyRole;
    
    // Explicit constructor used in JPQL query
    public EprescribingUserResponseDTO(String eprescribingFormId, String partyId, String firstName, String lastName, String groupName,
                                       String userLoginId, String mobileNumber, LocalDate birthDate, String licenseNo, String dea, String npi,
                                       String epcsStatus, String eprescribingStatus, Integer progressStage) {
        this.eprescribingFormId = eprescribingFormId;
        this.partyId = partyId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.groupName = groupName;
        this.userLoginId = userLoginId;
        this.mobileNumber = mobileNumber;
        this.birthDate = birthDate;
        this.ssn = licenseNo;
        this.dea = dea;
        this.npi = npi;
        this.epcsStatus = epcsStatus;
        this.eprescribingStatus = eprescribingStatus;
        this.progressStage = progressStage;
    }
    
    public void setPartyRole(String partyRole) {
        this.partyRole = partyRole;
    }
}
