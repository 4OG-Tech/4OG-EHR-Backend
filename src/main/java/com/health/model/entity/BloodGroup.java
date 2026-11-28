package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "blood_group" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "BLOOD_GROUP")
public class BloodGroup extends Auditable {

    /** Primary key for the entity */
    @Id
    @Column(name = "BLOOD_GROUP_ID", length = 20, nullable = false)
    private String bloodGroupId;

    /** Description of the blood group */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

}
