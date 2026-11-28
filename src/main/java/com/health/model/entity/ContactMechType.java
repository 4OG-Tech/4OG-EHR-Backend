package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.util.List;

/**
 * Represents the ContactMechType entity, which maps to the "contact_mech_type" table in the database.
 * This entity is used to define the various types of contact mechanisms, such as email, phone, or address,
 * and supports hierarchical relationships between contact types.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CONTACT_MECH_TYPE")
@EqualsAndHashCode(callSuper = true)
public class ContactMechType extends Auditable {

    /**
     * Primary key for the ContactMechType table.
     * Represents a unique identifier for each contact mechanism type.
     */
    @Id
    @Column(name = "CONTACT_MECH_TYPE_ID", length = 20, nullable = false)
    private String contactMechTypeId;

    /**
     * Many-to-one relationship with the parent ContactMechType entity.
     * Represents the hierarchical structure where a contact mechanism type can have a parent type.
     * For example, "Phone" could be a parent type of "Mobile" or "Landline."
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "CONTACT_MECH_TYPE_ID")
    @ToString.Exclude
    private ContactMechType parentType;

    /**
     * One-to-many relationship with child ContactMechType entities.
     * Allows defining child types for a given contact mechanism type, supporting hierarchical data structures.
     */
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<ContactMechType> childTypes;

    /**
     * Indicates whether this contact mechanism type is linked to a separate database table.
     * Expected values:
     * - "Y" (Yes): Indicates the type has an associated table.
     * - "N" (No): Indicates the type does not have an associated table.
     */
    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;

    /**
     * A brief description of the contact mechanism type.
     * Provides a human-readable explanation of the type.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;
}