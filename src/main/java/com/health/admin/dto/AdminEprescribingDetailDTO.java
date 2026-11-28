package com.health.admin.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminEprescribingDetailDTO {
    private String ePrescribingFormId;
    private String partyId;
    private String firstName;
    private String lastName;
    private String clientName;
    private String userLoginId;
    private String mobileNumber;
    private LocalDate birthDate;
    private String licenseNo;
    private String dea;
    private String npi;
    private String epcsStatus;
    private String ePrescribingStatus;
    private Integer progressStage;
    private String idMe;
    private String rawEprescribingStatus;
    private String partyRole;
    private String userName;
    private String objectId;
    private String createdOn;
    private String submittedDate;
}
