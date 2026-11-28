package com.health.external.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class MailDetailsDTO {
	private String applicationId;
    private String partyIdFrom;
    private String partyIdTo;
    private String doctorName;
    private String patientName;
    private String patientEmail;
    private String toEmail;
    private String reply;
    private String type;
    
    private String appointmentDate;
    private String apppintmentTime;
    private String address1;
    private String address2;
    private String city;
    
    private String refferName;
    private String description;
    
}

