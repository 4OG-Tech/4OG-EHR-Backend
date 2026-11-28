package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Entity class representing the "PERSON" table in the database.
 * Maps each column to a corresponding field in the class.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PERSON")
@Data
@EqualsAndHashCode(callSuper = true) 
public class Person extends Auditable{

    @Id
    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId; // Primary key

    @Column(name = "SALUTATION", length = 100)
    private String salutation; // Salutation (e.g., Mr., Mrs.)

    @Column(name = "FIRST_NAME", length = 100)
    private String firstName; // First name of the person

    @Column(name = "MIDDLE_NAME", length = 100)
    private String middleName; // Middle name of the person

    @Column(name = "LAST_NAME", length = 100)
    private String lastName; // Last name of the person

    @Column(name = "NID", length = 100)
    private String nid; // National Identification Number

    @Column(name = "INSURANCE", length = 300)
    private String insurance; // Insurance information

    @Column(name = "PERSONAL_TITLE", length = 100)
    private String personalTitle; // Personal title (e.g., Dr., Prof.)

    @Column(name = "SUFFIX", length = 100)
    private String suffix; // Suffix (e.g., Jr., Sr.)

    @Column(name = "PREVIOUS_NAME", length = 100)
    private String previousName; // Previous name of the person

    @Column(name = "NICKNAME", length = 100)
    private String nickname; // Nickname of the person

    @Column(name = "FIRST_NAME_LOCAL", length = 100)
    private String firstNameLocal; // First name in local language

    @Column(name = "MIDDLE_NAME_LOCAL", length = 100)
    private String middleNameLocal; // Middle name in local language

    @Column(name = "LAST_NAME_LOCAL", length = 100)
    private String lastNameLocal; // Last name in local language

    @Column(name = "OTHER_LOCAL", length = 100)
    private String otherLocal; // Other local information

    @Column(name = "MEMBER_ID", length = 20)
    private String memberId; // Member ID

    @Column(name = "GENDER", length = 1)
    private String gender; // Gender (e.g., M, F)

    @Column(name = "GENDER_IDENTITY", length = 40)
    private String genderIdentity; // Gender identity

    @Column(name = "SEXUAL_ORIENTATION", length = 40)
    private String sexualOrientation; // Sexual orientation

    @Column(name = "BIRTH_DATE")
    private Date birthDate; // Date of birth

    @Column(name = "DECEASED_DATE")
    private Date deceasedDate; // Date of death

    @Column(name = "HEIGHT", precision = 18, scale = 6)
    private BigDecimal height; // Height of the person

    @Column(name = "WEIGHT", precision = 18, scale = 6)
    private BigDecimal weight; // Weight of the person

    @Column(name = "MOTHERS_MAIDEN_NAME", length = 255)
    private String mothersMaidenName; // Mother's maiden name

    @Column(name = "MARITAL_STATUS", length = 1)
    private String maritalStatus; // Marital status (e.g., S, M)

    @Column(name = "SOCIAL_SECURITY_NUMBER", length = 255)
    private String socialSecurityNumber; // Social Security Number

    @Column(name = "PASSPORT_NUMBER", length = 255)
    private String passportNumber; // Passport number

    @Column(name = "PASSPORT_EXPIRE_DATE")
    private Date passportExpireDate; // Passport expiration date

    @Column(name = "TOTAL_YEARS_WORK_EXPERIENCE", precision = 18, scale = 6)
    private BigDecimal totalYearsWorkExperience; // Total years of work experience

    @Column(name = "COMMENTS", length = 255)
    private String comments; // Additional comments

    @Column(name = "EMPLOYMENT_STATUS_ENUM_ID", length = 20)
    private String employmentStatusEnumId; // Employment status

    @Column(name = "RESIDENCE_STATUS_ENUM_ID", length = 20)
    private String residenceStatusEnumId; // Residence status

    @Column(name = "OCCUPATION", length = 100)
    private String occupation; // Occupation

    @Column(name = "YEARS_WITH_EMPLOYER", precision = 20, scale = 0)
    private BigDecimal yearsWithEmployer; // Years with employer

    @Column(name = "MONTHS_WITH_EMPLOYER", precision = 20, scale = 0)
    private BigDecimal monthsWithEmployer; // Months with employer

    @Column(name = "EXISTING_CUSTOMER", length = 1)
    private String existingCustomer; // Existing customer flag

    @Column(name = "CARD_ID", length = 60)
    private String cardId; // Card ID

    @Column(name = "DEATH_DATE")
    private Date deathDate; // Date of death

    @Column(name = "RACE", length = 80)
    private String race; // Race

    @Column(name = "SUB_RACE", length = 30)
    private String subRace; // Sub-race

    @Column(name = "ETHNICITY", length = 50)
    private String ethnicity; // Ethnicity

    @Column(name = "PREFER_LANGUAGE", length = 80)
    private String preferLanguage; // Preferred language

    @Column(name = "TEXT_NOTIFICATIONS", length = 2)
    private String textNotifications; // Text notifications preference

    @Column(name = "EMAIL_NOTIFICATIONS", length = 2)
    private String emailNotifications; // Email notifications preference

    @Column(name = "REMINDER_SMS_INTERVAL", length = 10)
    private String reminderSmsInterval; // SMS reminder interval

    @Column(name = "REMINDER_EMAIL_INTERVAL", length = 10)
    private String reminderEmailInterval; // Email reminder interval

    @Column(name = "ARCHIVE_PATIENT", length = 10)
    private String archivePatient; // Archive patient flag

    @Column(name = "MESS_NOTIFICATIONS", length = 255)
    private String messNotifications; // Messaging notifications

    @Column(name = "CHC_LABEL", length = 50)
    private String chcLabel; // CHC label
    
    @Column(name = "CHC_PERSON_ID", length = 20)
    private String chcPersonId; // CHC label
    
    @Column(name = "LIFE_POINT_ID",length = 20)
    private String lifePointId;  // For E-Lab

    @Column(name = "OTHER_RACE", length = 45)
    private String otherRace; // Other race information

    @Column(name = "HIPAA_CONSENT", length = 5)
    private String hipaaConsent; //HIPAA consent

    @Column(name = "HIPAA_SIGNED_DATE")
    private Date hipaaSignedDate; // HIPAA signed date
    
    @Column(name = "NPI_NUMBER", length = 20)
    private String npiNumber;
}