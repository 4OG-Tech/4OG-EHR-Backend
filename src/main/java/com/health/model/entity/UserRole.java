package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the UserRole entity, which maps to the "USER_ROLE" table in the database.
 * This entity stores information about user roles, their permissions, and associated party details.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USER_ROLE") // Maps this class to the "USER_ROLE" table in the database
@EqualsAndHashCode(callSuper = true)
public class UserRole extends Auditable {

    /**
     * The unique ID of the user role.
     * This is the primary key for the user role and represents a specific role assignment.
     */
    @Id
    @Column(name = "USER_ROLE_ID", length = 10, nullable = false)
    private String userRoleId;

    /**
     * The party ID associated with the user.
     * This field stores the ID of the user party associated with the role.
     */
    @Column(name = "USER_PARTY_ID", length = 10, nullable = false)
    private String userPartyId;

    /**
     * The parent party ID associated with the user.
     * This field stores the ID of the parent party associated with the role.
     */
    @Column(name = "PARENT_PARTY_ID", length = 10, nullable = false)
    private String parentPartyId;

    /**
     * The name of the role.
     * This field stores the name of the user's role (e.g., "Admin", "Doctor").
     */
    @Column(name = "ROLE_NAME", length = 50, nullable = false)
    private String roleName;

    /**
     * The description of the role.
     * This field stores additional details or description of the user's role.
     */
    @Column(name = "DESCRIPTION", length = 150)
    private String description;

    /**
     * The patient profile associated with the role.
     * This field stores the profile related to the patient's role if applicable.
     */
    @Column(name = "PATIENT_PROFILE", length = 50)
    private String patientProfile;

    /**
     * The health record associated with the role.
     * This field stores the health record access for the user's role if applicable.
     */
    @Column(name = "HEALTH_RECORD", length = 50)
    private String healthRecord;

    /**
     * The calendar access associated with the role.
     * This field stores the calendar-related permissions for the user’s role.
     */
    @Column(name = "CALENDAR", length = 50)
    private String calendar;

    /**
     * The billing access associated with the role.
     * This field stores the billing-related permissions for the user’s role.
     */
    @Column(name = "BILLING", length = 50)
    private String billing;

    /**
     * The telemedicine access associated with the role.
     * This field stores the tele-doctor permissions for the user’s role.
     */
    @Column(name = "TELE_DOCTOR", length = 50)
    private String teleDoctor;

    /**
     * The messages access associated with the role.
     * This field stores the permissions related to messaging for the user’s role.
     */
    @Column(name = "MESSAGES", length = 50)
    private String messages;

    /**
     * The organization settings access associated with the role.
     * This field stores the organization settings permissions for the user’s role.
     */
    @Column(name = "ORG_SETTINGS", length = 50)
    private String orgSettings;

    /**
     * The application settings access associated with the role.
     * This field stores the application settings permissions for the user’s role.
     */
    @Column(name = "APP_SETTINGS", length = 50)
    private String appSettings;

    /**
     * The SMS notifications settings associated with the role.
     * This field stores the SMS notification settings for the user’s role.
     */
    @Column(name = "SMS_NOTIFICATIONS", length = 50)
    private String smsNotifications;

    /**
     * The email notifications settings associated with the role.
     * This field stores the email notification settings for the user’s role.
     */
    @Column(name = "EMAIL_NOTIFICATIONS", length = 50)
    private String emailNotifications;

    /**
     * The e-prescribing access associated with the role.
     * This field stores the e-prescribing permissions for the user’s role.
     */
    @Column(name = "E_PRESCRIBING", length = 20)
    private String ePrescribing;

    /**
     * Indicates if the role is complimentary.
     * This field stores whether the role is complimentary (0 or 1).
     */
    @Column(name = "COMPLIMENTARY_ROLE")
    private Boolean complimentaryRole;

  
}
