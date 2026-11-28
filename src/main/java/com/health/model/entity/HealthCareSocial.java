package com.health.model.entity;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareSocial entity which maps to the "health_care_social" table in the database.
 * This entity stores information related to a patient's social and behavioral history during healthcare visits.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_SOCIAL") // Maps this class to the "health_care_social" table
@EqualsAndHashCode(callSuper = true)
public class HealthCareSocial extends Auditable {

    /**
     * Primary key for the health_care_social table.
     * Represents the unique identifier for a healthcare social record.
     */
    @Id
    @Column(name = "HEALTH_CARE_SOCIAL_ID", nullable = false, length = 20)
    private String healthCareSocialId;

    /**
     * Many-to-one relationship with the Patient entity.
     * Maps the partyId in this table to the PARTY_ID in the Patient table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    
    @Column(name = "PARTY_ID")
    private String partyId;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patientPartyId;

    /**
     * Many-to-one relationship with the HealthCareVisit entity.
     * Maps the healthCareVisitId in this table to the HEALTH_CARE_VISIT_ID in the HealthCareVisit table.
     * This relationship is non-insertable and non-updatable from this side.
     */
  
    @Column(name = "HEALTH_CARE_VISIT_ID")
    private String healthCareVisitId;
    
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisitedId;

    /**
     * Type of the habit or social behavior being documented.
     * Represents the kind of social behavior being observed (e.g., smoking, alcohol consumption).
     */
    @Column(name = "HABIT_TYPE", length = 20)
    private String habitType;

    /**
     * Detailed description of the patient's social or behavioral history.
     * Provides a comprehensive explanation of the patient's habits or social context.
     */
    @Column(name = "DESCRIPTION", length = 3000)
    private String description;

    /**
     * SNOMED CT code related to the habit or social behavior.
     * Represents the standardized code for the patient's social or behavioral condition.
     */
    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt;

    /**
     * The start date of the social behavior or habit being observed.
     * Represents when the habit or social condition was first recorded or started.
     */
    @Column(name = "FROM_DATE")
    private Date fromDate;

    /**
     * The end date of the social behavior or habit observation.
     * Represents when the habit or social condition ended or was last recorded.
     */
    @Column(name = "THRU_DATE")
    private Date thruDate;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;

}