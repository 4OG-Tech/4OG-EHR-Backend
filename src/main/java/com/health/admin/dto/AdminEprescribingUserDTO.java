package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminEprescribingUserDTO {
    private String ePrescribingFormId;
    private String partyId;
    private String firstName;
    private String lastName;
    private String name;
    private String clientName;
    private String userLoginId;
    private String mobileNumber;
    private String ePrescribingStatus;
    private String epcsStatus;
    private Integer progressStage;
    private String idMe;
    private String createdOn;

    public AdminEprescribingUserDTO(String ePrescribingFormId, String partyId, String firstName,
            String lastName, String clientName, String userLoginId, String mobileNumber,
            String ePrescribingStatus, String epcsStatus, Integer progressStage) {
        this.ePrescribingFormId = ePrescribingFormId;
        this.partyId = partyId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.clientName = clientName;
        this.userLoginId = userLoginId;
        this.mobileNumber = mobileNumber;
        this.ePrescribingStatus = ePrescribingStatus;
        this.epcsStatus = epcsStatus;
        this.progressStage = progressStage;
    }
}
