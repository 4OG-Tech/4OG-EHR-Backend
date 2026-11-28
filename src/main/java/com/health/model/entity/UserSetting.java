package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the USER_SETTING table.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USER_SETTING")
@EqualsAndHashCode(callSuper = true)
public class UserSetting extends Auditable {

    @EmbeddedId
    private UserSettingIdCK id; // Composite key reference

    @Column(name = "VALUE1", columnDefinition = "MEDIUMTEXT")
    private String value1; // Setting value 1 (medium text)

    @Column(name = "VALUE2", length = 20)
    private String value2; // Setting value 2

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; // Foreign key reference to PARTY
}
