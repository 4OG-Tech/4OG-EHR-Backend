package com.health.patient.dto;

import lombok.Data;

@Data
public class PatientCsvImportDTO {
    private String firstName;
    private String lastName;
    private String middleName;
    private String title;
    private String gender;
    private String birthday;
    private String emailAddress;
//    private String mobilePhone;
    private String homeStreet;
    private String homeStreet2;
    private String homeCity;
    private String homeState;
    private String homePostalCode;
    private String homeCountry;
}