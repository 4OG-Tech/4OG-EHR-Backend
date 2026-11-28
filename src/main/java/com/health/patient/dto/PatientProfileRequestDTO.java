package com.health.patient.dto;

import java.util.List;

import lombok.Data;

@Data
public class PatientProfileRequestDTO {
    private String partyIdForm;
    private String partyIdTo;
    private List<String> modifiedSections;
    private GeneralInformation generalInformation;
    private ContactInformation contactInformation;
    private AlternateContactInformation alternateContactInformation;
    private CareTeamMembers careTeamMembers;
    private SecondaryMobiles secondaryMobiles;  // Fixed field name to camel case
    private UserLoginIdInformation  userLoginIdInformation;
    private MobileNumberInformation mobileNumberInformation;

    @Data
    public static class GeneralInformation {
        private String firstName;
        private String lastName;
        //private String userLoginId;
        //private String countryCode;
        //private String mobileNumber;
        private String bloodGroup;
        private String gender;
        private String birthdate;
        private String title;
        private String race;
        private String subRace;
        private String ethnicity;
        private String governmentId;
        private String insurance;
        private String maritalStatus;
        private String occupation;
        private String preferredLanguage;
        private String sexualOrientation;
        //later added
        private String middleName;
        private String previousName;
        private String deathDate;
        private List<String> labels;
    }
    
    @Data
    public static class UserLoginIdInformation{
    	private String userLoginId;
    }
    
    @Data
    public static class MobileNumberInformation{
    	private String mobileCountryCode;
    	private String countryCode;
        private String mobileNumber;
    }
    
    @Data
    public static class CareTeamMembers {
        private List<String> careTeamAdd;  // No changes needed here
        private List<String> careTeamDelete;
    }

    @Data
    public static class ContactInformation {
        private String address1;
        private String address2;
        private String city;
        private String country;
        private String state;
        private String pinCode;
        private String notes;
    }
    
    @Data
    public static class SecondaryMobiles {
        private String countryCode;
        private String secondaryMobile;
    }

    @Data
    public static class AlternateContactInformation {
        private String name;
        private String relationship;
        private String alterCountryCode;
        private String alterMobileNumber;
    }
}
