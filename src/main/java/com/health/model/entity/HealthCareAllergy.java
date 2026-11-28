package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Entity representing the HealthCareAllergy table.
 * This entity stores allergy-related data for patients.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_ALLERGY")
@Data
@EqualsAndHashCode(callSuper = true)
public class HealthCareAllergy extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the health care allergy.
     */
    @Id
    @Column(name = "HEALTH_CARE_ALLERGY_ID", length = 20, nullable = false)
    private String healthCareAllergyId;

    /**
     * Foreign key reference to the patient.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Patient patient;

    /**
     * Foreign key reference to the health care visit.
     */
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID")
    private HealthCareVisit healthCareVisit;

    /**
     * Drug identifier.
     */
    @Column(name = "DRUG_ID", length = 20)
    private String drugId;

    /**
     * Type of allergy.
     */
    @Column(name = "ALLERGY_TYPE", length = 50)
    private String allergyType;

    /**
     * Allergen name.
     */
    @Column(name = "ALLERGEN", length = 255)
    private String allergen;

    /**
     * Reaction details.
     */
    @Column(name = "REACTION", length = 255)
    private String reaction;

    /**
     * Reaction code.
     */
    @Column(name = "REACTION_CODE", length = 30)
    private String reactionCode;

    /**
     * Description of the allergy.
     */
    @Column(name = "DESCRIPTION", length = 3000)
    private String description;

    /**
     * Pending status.
     */
    @Column(name = "PENDING", length = 10)
    private String pending;

    /**
     * SNOMED CT code.
     */
    @Column(name = "SNOMED_CT", length = 30)
    private String snomedCt;

    /**
     * RXNORM code.
     */
    @Column(name = "RXNORM", length = 50)
    private String rxnorm;

    /**
     * Short description of the allergy.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 3000)
    private String shortDescription;

    /**
     * First DataBank (FDB) identifier.
     */
    @Column(name = "FDB", length = 20)
    private String fdb;

    /**
     * Status of the allergy.
     */
    @Column(name = "STATUS", length = 10)
    private String status;

    /**
     * Severity level.
     */
    @Column(name = "SEVERITY", length = 20)
    private String severity;

    /**
     * Onset timing.
     */
    @Column(name = "ON_SET", length = 30)
    private String onSet;

    /**
     * Timestamp of last update.
     */
    @Column(name = "UPDATED_TIMESTAMP")
    private Timestamp updatedTimestamp;

    /**
     * User type who updated the record.
     */
    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    /**
     * Full name of the user who updated the record.
     */
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}