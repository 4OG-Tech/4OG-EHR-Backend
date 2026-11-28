package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class SendEmailLabDTO {
	private String healthCareVisitId;
    private String doctorPartyId;      // sender (doctor)
    private String doctorName;
    private String doctorMobile;
    private String labOrderId;
    private List<String> labOrderList;
    private String labId;  
    private String labPartyId;
    private String labName;
    private String labPhone;
    private String labEmail;
    private String labNote;            // lab content / message
    private String subject;            // subject of the message
    private String technicianEmail;    // technician's email
    private String patientPartyId;
    private String formattedPatientPartyId;
    private String patientName;
    private String patientAge;
    private String patientGender;
    private String patientEmail;
}
