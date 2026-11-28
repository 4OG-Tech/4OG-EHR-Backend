package com.health.medicalrecord.dto;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.health.common.service.TimestampSerializer;

import lombok.Data;

@Data
public class ImplantableDeviceRequestDTO {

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
    
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp fromDate;
    
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp thruDate;
}
