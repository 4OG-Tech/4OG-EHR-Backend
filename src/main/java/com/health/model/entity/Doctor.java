package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * Entity class representing the "DOCTOR" table in the database.
 * Maps each column to a corresponding field in the class.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "DOCTOR")
@Data
public class Doctor extends Auditable{

    @Id
    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId; // Primary key and foreign key to the PARTY table

    @Column(name = "LICENSE_NUMBER", length = 20)
    private String licenseNumber; // License number of the doctor
}