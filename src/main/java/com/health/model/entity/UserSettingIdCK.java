package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

/**
 * Composite primary key class for UserSetting entity.
 */
@Embeddable
@Data // Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Default constructor
@AllArgsConstructor // Constructor with all fields
public class UserSettingIdCK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "USER_LOGIN_ID", length = 250, nullable = false)
    private String userLoginId; // Primary key - Foreign key reference to USER_LOGIN

    @Column(name = "SETTING_TYPE_ID", length = 50, nullable = false)
    private String settingTypeId; // Primary key - Type of setting
}
