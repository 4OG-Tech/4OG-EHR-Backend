package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;

/**
 * Represents the AssignMessage entity which maps to the "assign_message" table in the database.
 * This entity stores details about message assignments for doctors, including timestamps and notes.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "ASSIGN_MESSAGE") // Maps this class to the database table "assign_message"
@EqualsAndHashCode(callSuper = true)
public class AssignMessage extends Auditable {

    /**
     * Primary key for the assign_message table.
     * Represents the unique identifier for a message assignment.
     */
    @Id
    @Column(name = "MESSAGE_ASSIGN_ID", nullable = false, length = 20)
    private String messageAssignId;

    /**
     * Many-to-one relationship with the Party entity.
     * Maps the doctorPartyId in this table to the PARTY_ID in the Party table.
     * The relationship is non-insertable and non-updatable from this side.
     */
    @Column(name = "DOCTOR_PARTY_ID")
    private String doctorPartyIdRaw;

    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party doctorParty;


    /**
     * Stores additional notes related to the message assignment.
     * Mapped as a large object (LOB) with text data type.
     */
    @Lob
    @Column(name = "NOTES", columnDefinition = "TEXT")
    private String notes;
}