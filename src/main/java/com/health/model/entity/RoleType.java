package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "role_type" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "ROLE_TYPE")
public class RoleType extends Auditable{

    /** Role Type ID */
    @Id
    @Column(name = "ROLE_TYPE_ID", length = 20, nullable = false)
    private String roleTypeId;

    /** Parent Type ID */
    @Column(name = "PARENT_TYPE_ID", length = 20)
    private String parentTypeId;

    /** Indicates if the role has a table */
    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;

    /** Description */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    /** Relationship to parent RoleType entity */
    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "ROLE_TYPE_ID", insertable = false, updatable = false)
    private RoleType parentRoleType;
}
