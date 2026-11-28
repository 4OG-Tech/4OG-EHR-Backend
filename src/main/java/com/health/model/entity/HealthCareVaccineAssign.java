package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Entity class representing the "health_care_vaccine_assign" table in the database.
 * This table stores vaccine assignments by doctors.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_VACCINE_ASSIGN")
@Data
public class HealthCareVaccineAssign extends Auditable{

    /** Unique identifier for the vaccine assignment */
    @Id
    @Column(name = "HEALTH_CARE_VACCINE_ASSIGN_ID", length = 20, nullable = false)
    private String healthCareVaccineAssignId;

    /** Doctor's party ID who assigned the vaccine */
    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;

    /** CVX Code associated with the vaccine */
    @Column(name = "CVX_CODE", length = 20)
    private String cvxCode;

    /** Name of the assigned vaccine */
    @Column(name = "VACCINE_NAME", length = 3000)
    private String vaccineName;

    /** Recommended age for the vaccine */
    @Column(name = "AGE", precision = 20, scale = 0)
    private BigDecimal age;

    /** Description or notes about the vaccine assignment */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    /** Relationship to the doctor who assigned the vaccine */
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party doctor;
}

