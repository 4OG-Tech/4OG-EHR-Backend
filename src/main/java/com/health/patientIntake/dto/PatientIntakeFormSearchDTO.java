package com.health.patientIntake.dto;

import java.util.List;

import com.health.common.dto.ProfileImgDTO;

import lombok.Data;

@Data
public class PatientIntakeFormSearchDTO {
 	private String partyIdTo;
    private String partyIdFrom;
    private String groupName;
    private String title;
    private String firstName;
    private String lastName;
    private String primaryPhone;
    private String address1;
    private String address2;
    private String city;
    private String geoName;
    private String postalCode;
    private String roleTypeIdTo;
    private List<String> speciality;
    private ProfileImgDTO profileImgDTO;
    

}
