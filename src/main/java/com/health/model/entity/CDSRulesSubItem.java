package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the CDSRulesSubItem entity, which maps to the "cds_rules_sub_items" table in the database.
 * This entity defines sub-items or components of a Clinical Decision Support (CDS) rule,
 * such as problems, drugs, allergies, and laboratory observations.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CDS_RULES_SUB_ITEMS")
@EqualsAndHashCode(callSuper = true)
public class CDSRulesSubItem extends Auditable {

    /**
     * Primary key for the CDSRulesSubItem table.
     * Represents a unique identifier for each sub-item of a CDS rule.
     */
    @Id
    @Column(name = "CDS_RULES_SUB_ITEM_ID", length = 20, nullable = false)
    private String id;

    /**
     * Many-to-one relationship with the CDSRule entity.
     * Represents the parent rule to which this sub-item belongs.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CDS_CODE_ID", nullable = false)
    private CDSRule cdsRule;

    /**
     * Type of the sub-item (e.g., Problem, Allergy, Drug, Observation, etc.).
     */
    @Column(name = "TYPE", length = 20)
    private String type;

    /**
     * A short description or summary of the sub-item.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 1000)
    private String shortDescription;

    // Fields for specific medical terminologies and coding systems
    /**
     * The ICD-10 code associated with the problem.
     * ICD-10 (International Classification of Diseases) is a standardized system for medical diagnoses.
     */
    @Column(name = "PROBLEMS_ICD_10", length = 20)
    private String problemsIcd10;

    /**
     * The SNOMED-CT code for the problem.
     * SNOMED-CT is a comprehensive clinical terminology system.
     */
    @Column(name = "PROBLEMS_SNOMED", length = 20)
    private String problemsSnomed;

    /**
     * The RxNorm code for the drug.
     * RxNorm provides standardized nomenclature for clinical drugs.
     */
    @Column(name = "DRUG_RXNORM", length = 20)
    private String drugRxnorm;

    /**
     * The RxNorm code for the allergy.
     */
    @Column(name = "ALLERGY_RXNORM", length = 20)
    private String allergyRxnorm;

    /**
     * The LOINC code representing a laboratory observation or clinical measurement.
     * LOINC (Logical Observation Identifiers Names and Codes) is a standardized terminology for lab tests and measurements.
     */
    @Column(name = "LOINC_CODE", length = 20)
    private String loincCode;

    /**
     * The condition or criteria associated with the LOINC code.
     * Specifies additional context or conditions under which the observation applies.
     */
    @Column(name = "LOINC_CONDITION", length = 30)
    private String loincCondition;

    /**
     * The result or value related to the LOINC code.
     */
    @Column(name = "LOINC_RESULT", length = 255)
    private String loincResult;
}