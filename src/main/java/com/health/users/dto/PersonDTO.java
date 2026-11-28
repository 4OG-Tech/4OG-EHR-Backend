package com.health.users.dto;

import lombok.Data;

import java.util.Date;

@Data
public class PersonDTO {
    private String partyId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String personalTitle;
    private String memberId;
    private String gender;
    private String genderIdentity;
    private String sexualOrientation;
    private Date birthDate;
    private String maritalStatus;
    private String occupation;
    private Date lastUpdatedStamp;
    private Date lastUpdatedTxStamp;
    private Date createdStamp;
    private Date createdTxStamp;
    private Date deathDate;
    private String race;
    private String subRace;
    private String ethnicity;
    private String preferLanguage;
    private String textNotifications;
    private String emailNotifications;
    private String reminderSmsInterval;
    private String reminderEmailInterval;
    private String messNotifications;
    private String chcLabel;
    private String hipaaConsent;
    private Date hipaaSignedDate;
}