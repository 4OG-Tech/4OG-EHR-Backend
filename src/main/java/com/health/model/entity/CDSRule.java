package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/**
 * Represents the CDSRule entity, mapping to the "cds_rule" table in the database.
 * This entity is used for defining Clinical Decision Support (CDS) rules
 * based on various health metrics, demographics, and research data.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CDS_RULE")
@Data // Lombok annotation for generating getters, setters, equals, hashCode, and toString methods.
@EqualsAndHashCode(callSuper = true)
public class CDSRule extends Auditable {

    /**
     * Primary key for the CDS Rule table.
     * Represents a unique identifier for each CDS rule.
     */
    @Id
    @Column(name = "CDS_CODE_ID", nullable = false, length = 20)
    private String cdsCodeId;

    /**
     * Identifier of the party (e.g., healthcare provider or system) associated with the rule.
     */
    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;

    /**
     * Identifier for visits associated with this rule.
     * Used for linking rules to specific patient visits or cases.
     */
    @Column(name = "VISIT_ID", length = 2000)
    private String visitId;

    /**
     * Status of the CDS rule (e.g., Active, Inactive).
     */
    @Column(name = "STATUS", length = 11)
    private String status;

    /**
     * Description of the CDS rule.
     * Provides details about the rule's purpose or logic.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    // Demographic criteria
    @Column(name = "AGE_RANGE_LOW", length = 20)
    private String ageRangeLow;

    @Column(name = "AGE_RANGE_HIGH", length = 20)
    private String ageRangeHigh;

    @Column(name = "SEX", length = 1)
    private String sex;

    @Column(name = "RACE", length = 10)
    private String race;

    @Column(name = "ETHNICITY", length = 20)
    private String ethnicity;

    @Column(name = "PREFER_LANGUAGE", length = 15)
    private String preferLanguage;

    @Column(name = "SEXUAL_OREINTATION", length = 40)
    private String sexualOrientation;

    @Column(name = "GENDER_IDENTITY", length = 40)
    private String genderIdentity;

    // Health metric criteria
    @Column(name = "UNIT", length = 100)
    private String unit;

    @Column(name = "TEMPRATURE_LOW", length = 10)
    private String temperatureLow;

    @Column(name = "TEMPRATURE_HIGH", length = 10)
    private String temperatureHigh;

    @Column(name = "HEIGHT_RANGE_LOW", length = 10)
    private String heightRangeLow;

    @Column(name = "HEIGHT_RANGE_HIGH", length = 10)
    private String heightRangeHigh;

    @Column(name = "WEIGHT_RANGE_LOW", length = 10)
    private String weightRangeLow;

    @Column(name = "WEIGHT_RANGE_HIGH", length = 10)
    private String weightRangeHigh;

    @Column(name = "PULSE_RANGE_LOW", length = 15)
    private String pulseRangeLow;

    @Column(name = "PULSE_RANGE_HIGH", length = 15)
    private String pulseRangeHigh;

    @Column(name = "BLOOD_PRESSURE_SYSTOLIC_LOW", length = 10)
    private String bloodPressureSystolicLow;

    @Column(name = "BLOOD_PRESSURE_SYSTOLIC_HIGH", length = 10)
    private String bloodPressureSystolicHigh;

    @Column(name = "BLOOD_PRESSURE_DIASTOLIC_LOW", length = 10)
    private String bloodPressureDiastolicLow;

    @Column(name = "BLOOD_PRESSURE_DIASTOLIC_HIGH", length = 10)
    private String bloodPressureDiastolicHigh;

    @Column(name = "OXYGEN_SATURATION_LOW", length = 10)
    private String oxygenSaturationLow;

    @Column(name = "OXYGEN_SATURATION_HIGH", length = 10)
    private String oxygenSaturationHigh;

    @Column(name = "BMI_RANGE_LOW", length = 10)
    private String bmiRangeLow;

    @Column(name = "BMI_RANGE_HIGH", length = 10)
    private String bmiRangeHigh;

    // Research-related fields
    @Column(name = "BIBLIOGRAPY", length = 255)
    private String bibliography;

    @Column(name = "RESEARCH_FUND", length = 50)
    private String researchFund;

    @Column(name = "RELEASE_DATE_OF_RESEARCH")
    private LocalDate releaseDateOfResearch;
}