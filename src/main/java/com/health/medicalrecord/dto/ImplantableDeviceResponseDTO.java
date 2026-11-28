package com.health.medicalrecord.dto;

import java.util.Map;

import lombok.Data;

@Data
public class ImplantableDeviceResponseDTO {

	private String healthCareDeviceId;
    private String healthCareVisitId;
    private String patientPartyId;
    private String uidNumber;
    private String uidJson;
    private String notes;
    private String diJson;
    private String status;
    private String expirationDate;
    private String manufactureDate;
    private Map<String, Object> fromDate;
    private Map<String, Object> thruDate;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
}
