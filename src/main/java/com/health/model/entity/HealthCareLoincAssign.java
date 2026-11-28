package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

/**
 * Represents the HealthCareLoincAssign entity, which maps to the "health_care_loinc_assign" table.
 * This entity stores information about LOINC (Logical Observation Identifiers Names and Codes) assignments for doctors.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_LOINC_ASSIGN")
@EqualsAndHashCode(callSuper = true)
public class HealthCareLoincAssign extends Auditable {

    /**
     * Primary key for the health_care_loinc_assign table.
     * Represents the unique identifier for each LOINC assignment.
     */
    @Id
    @Column(name = "HEALTH_CARE_LOINC_ASSIGN_ID", nullable = false, length = 20)
    private String healthCareLoincAssignId;

    @Column(name = "DOCTOR_PARTY_ID")
    private String doctorPartyId; // actual FK column

    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party doctorParty; // mapped relationship


    /**
     * Logical Observation Identifiers Names and Codes (LOINC) number.
     */
    @Column(name = "LOINC_NUM", length = 20)
    private String loincNum;

    /**
     * Description of the assigned LOINC code.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    /**
     * Test result associated with this LOINC assignment.
     */
    @Column(name = "RESULT", length = 255)
    private String result;

    /**
     * Identifier for the test code related to this LOINC assignment.
     */
    @Column(name = "TEST_CODE_ID", length = 20)
    private String testCodeId;

    /**
     * Test code assigned in relation to this LOINC entry.
     */
    @Column(name = "TEST_CODE", length = 20)
    private String testCode;

    /**
     * Short description of the assigned test.
     */
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    /**
     * Price associated with the test.
     */
    @Column(name = "PRICE", precision = 18, scale = 2)
    private BigDecimal price;

    /**
     * The order in which the test was assigned.
     */
    @Column(name = "TEST_ORDER", length = 255)
    private String testOrder;
}
