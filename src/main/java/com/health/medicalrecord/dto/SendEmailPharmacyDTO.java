package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class SendEmailPharmacyDTO {
    private String healthCareVisitId;
    private String doctorPartyId;
    private String doctorName;
    private String doctorMobile;
    //private String labOrderId;
    //private List<String> labOrderList;
    private String pharmacyId;  
    //private String labPartyId;
    private String pharmacyName;
    private String pharmacyPhone;
    private String pharmacyEmail;
    //private String labNote;
    private String subject;
    private String patientPartyId;
    private String formattedPatientPartyId;
    private String patientFirstName;
    private String patientLastName;
    private String patientAge;
    private String patientGender;
    private String patientEmail;
}
