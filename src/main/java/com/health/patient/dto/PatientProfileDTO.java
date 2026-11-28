package com.health.patient.dto;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PatientProfileDTO {
       private String dateCreated;
        private String uHiD;
        private String patientType;
        private String maritalStatus;
        private String ethnicity;
        private String ethnicityCode;
        private String sexualOrientation;
        private String sexualOrientationCode;
        private Date birthDate;
        private String age;
        private String preferLanguage;
        private String languageCode;
        private String insurance;
        private String governmentId;
        private String lastName;
        private String firstName;
        private String title;
        private String gender;
        private String subRace;
        private String subRaceId;  // Added subRaceId
        private String race;
        private String raceId;  // Added raceId
        private String bloodGroup;
        private String bloodGroupId;
        private String occupation;
        private String mobile;
        private String mobileCountryCode;
        private String primaryPhone;
        private String countryCode;
        private String email;
        private String dataResourceId;
        private String profileImageType;
      //Allery
        private String allergy;
        private String recentEhrID;
        
        private List<InsuranceInfo> insuranceInfo;
        
        
        @Data
        public static class InsuranceInfo {
        	private String insuranceNo;
        	private String insuranceType;
        	
        	public InsuranceInfo(String insuranceNo, String insuranceType) {
                this.insuranceNo = insuranceNo;
                this.insuranceType = insuranceType;
            }
        }
        //later added
        private String middleName;
        private String previousName;
        private String deathDate;
        private String notes;
        private String isArchived;
        private List<String> labels;
}