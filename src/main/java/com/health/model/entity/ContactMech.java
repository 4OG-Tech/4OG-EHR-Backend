package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the ContactMech entity, which maps to the "contact_mech" table in the database.
 * This entity stores information related to a contact mechanism, such as an email address, phone number, or other contact details.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CONTACT_MECH")
@EqualsAndHashCode(callSuper = true)
public class ContactMech extends Auditable {

    /**
     * Primary key for the ContactMech table.
     * Represents a unique identifier for each contact mechanism.
     */
    @Id
    @Column(name = "CONTACT_MECH_ID", length = 20, nullable = false)
    private String contactMechId;

    /**
     * Many-to-one relationship with the ContactMechType entity.
     * Represents the type of contact mechanism (e.g., email, phone, address).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CONTACT_MECH_TYPE_ID", referencedColumnName = "CONTACT_MECH_TYPE_ID")
    private ContactMechType contactMechType;

    /**
     * A string that holds additional information about the contact mechanism.
     * For example, this could be an email address, phone number, or mailing address.
     */
    @Column(name = "INFO_STRING", length = 255)
    private String infoString;
}