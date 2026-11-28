package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "patient_alternate_contact" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PATIENT_ALTERNATE_CONTACT")
public class PatientAlternateContact extends Auditable{

    /** Primary key representing the contact ID */
    @Id
    @Column(name = "CONTACT_ID", length = 20, nullable = false)
    private String contactId;

    /** Party ID referencing the patient */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Patient patient;

    /** Full name of the alternate contact */
    @Column(name = "FULL_NAME", length = 255)
    private String fullName;

    /** Phone number of the alternate contact */
    @Column(name = "PHONE", length = 20)
    private String phone;

    /** Relationship with the patient */
    @Column(name = "RELATIONSHIP", length = 20)
    private String relationship;

}
