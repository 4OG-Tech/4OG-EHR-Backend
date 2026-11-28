package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the SecurityGroup entity, which maps to the "SECURITY_GROUP" table in the database.
 * This entity stores information about security groups, including their unique ID and description.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "SECURITY_GROUP") // Maps this class to the "SECURITY_GROUP" table in the database
@EqualsAndHashCode(callSuper = true)
public class SecurityGroup extends Auditable {

    /**
     * The unique ID of the security group.
     * This is the primary key for the security group table.
     */
    @Id
    @Column(name = "GROUP_ID", length = 20 , nullable = false)
    private String groupId;

    /**
     * The description of the security group.
     * This provides additional details about the security group.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

   
}
