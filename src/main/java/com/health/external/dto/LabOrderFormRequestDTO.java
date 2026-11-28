package com.health.external.dto;

import lombok.Data;

@Data
public class LabOrderFormRequestDTO {
    private String partyId;
    private String firstName;
    private String lastName;
    private String emailId;
    private String npi;
}
