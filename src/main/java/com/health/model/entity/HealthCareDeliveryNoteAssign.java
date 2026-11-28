package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entity class representing the health_care_delivery_note_assign table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DELIVERY_NOTE_ASSIGN")
@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class HealthCareDeliveryNoteAssign extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_DELIVERY_NOTE_ASSIGN_ID", length = 20, nullable = false)
    private String healthCareDeliveryNoteAssignId; // Primary key for delivery note assignment

    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID")
    private Party doctor;
    
    @Lob
    @Column(name = "DELIVERY_NOTES")
    private String deliveryNotes; // Notes related to health care delivery
}