package com.health.external.dto;

import lombok.*;

@Data
public class RcmEnrollmentDto {

    private String enrollmentFormId;
    private String partyId;
    private String firstName;
    private String lastName;
    private String userLoginId;
    private String npiNumber;
    private String address1;
    private String address2;
    private String city;
    private String state;
    private String zipCode;
    private String country;

}
