package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.persistence.*;

/**
 * Represents the DoctorDate entity, mapping to the "doctor_date" table in the database.
 * This entity tracks the working status of doctors for specific dates.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "DOCTOR_DATE")
@EqualsAndHashCode(callSuper = true)
public class DoctorDate extends Auditable {

	/**
     * Composite primary key for DoctorDate.
     */
    @EmbeddedId
    private DoctorDateIdCK id;

    /**
     * Indicates whether the doctor is working on the specified date.
     * Typically 'Y' for yes and 'N' for no.
     */
    @Column(name = "IS_WORKING", length = 1)
    private String isWorking;

    /**
     * Reference to the Party entity associated with the doctor.
     * Uses PARTY_ID as a foreign key, with insert and update disabled to avoid duplication issues.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", insertable = false, updatable = false)
    private Party party;
}