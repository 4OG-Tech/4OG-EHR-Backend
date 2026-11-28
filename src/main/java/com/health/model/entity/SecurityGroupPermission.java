package com.health.model.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the SecurityGroupPermission entity, which maps to the "SECURITY_GROUP_PERMISSION" table in the database.
 * This entity stores the permissions assigned to security groups.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "SECURITY_GROUP_PERMISSION") // Maps this class to the "SECURITY_GROUP_PERMISSION" table in the database
@EqualsAndHashCode(callSuper = true)
public class SecurityGroupPermission extends Auditable {
	  /**
     * Composite key for SecurityGroupPermission.
     */
    @EmbeddedId
    private SecurityGroupPermissionIdCK id;

    /**
     * Many-to-one relationship with the SecurityGroup entity.
     * Maps the GROUP_ID in this table to the GROUP_ID in SecurityGroup.
     */
    @ManyToOne
    @JoinColumn(name = "GROUP_ID", referencedColumnName = "GROUP_ID", insertable = false, updatable = false)
    private SecurityGroup securityGroup;

    
}
