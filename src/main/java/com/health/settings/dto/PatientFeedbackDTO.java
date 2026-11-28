package com.health.settings.dto;

import lombok.Data;

@Data
public class PatientFeedbackDTO {
    private String date;                     // maps to createdTime
    private String patient;                  // concatenation of firstName + lastName
    private String rating;                   // maps to overallExperience
    private String careQuality;              // maps to qualityOfCare
    private String concernsAddressed;        // maps to providerCommunication
    private String communication;            // maps to portalCommunication
    private String scheduling;               // maps to appointmentScheduling
    private String waitTime;                 // maps to waitTimeSatisfaction
    private String improvement;
    private String surveyId;
    private String patientPartyId;
}