package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
/**
 * Represents the AuxiliaryUserLogin entity that maps to the "auxiliary_user_login" table.
 * This entity manages auxiliary user information such as associated parties, user details,
 * and role-based flags (e.g., pharmacy user, lab user).
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@Table(
    name = "AUXILIARY_USER_LOGIN",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "COMPOSITE_USER_LOGIN",
            columnNames = {"PARENT_PARTY_ID", "USER_LOGIN_ID"}
        )
    }
)
@EqualsAndHashCode(callSuper = true)
public class AuxiliaryUserLogin extends Auditable {

    /**
     * Primary key for the "auxiliary_user_login" table.
     * Auto-generated ID to uniquely identify each auxiliary user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AUXILIARY_USER_ID", nullable = false)
    private Long auxiliaryUserId;

    /**
     * Many-to-one relationship with the Party entity.
     * Maps the "PARTY_ID" in this table to the "PARTY_ID" column in the Party table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "PARTY_ID",
        referencedColumnName = "PARTY_ID",
        foreignKey = @ForeignKey(name = "AUXILIARY_USER_PARTY")
    )
    private Party party;

    /**
     * Many-to-one relationship with the parent Party entity.
     * Represents the parent party associated with this auxiliary user.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "PARENT_PARTY_ID",
        referencedColumnName = "PARTY_ID",
        foreignKey = @ForeignKey(name = "AUXILIARY_PARENT_PARTY")
    )
    private Party parentParty;

    /**
     * Auxiliary user's name with a maximum length of 50 characters.
     */
    @Column(name = "AUXILIARY_USER_NAME", length = 50)
    private String auxiliaryUserName;

    /**
     * Indicates if the auxiliary user is a pharmacy user.
     * Stored as a string with a maximum length of 2 (Expected values: "Y" or "N").
     */
    @Column(name = "IS_PHARMACY_USER", length = 2)
    private String isPharmacyUser;

    /**
     * Status of the auxiliary user, represented as a string with a maximum length of 10.
     * Common values might include "ACTIVE," "INACTIVE," etc.
     */
    @Column(name = "USER_STATUS", length = 10)
    private String userStatus;

    /**
     * Indicates if the auxiliary user is a lab user.
     * Stored as a string with a maximum length of 2 (Expected values: "Y" or "N").
     */
    @Column(name = "IS_LAB_USER", length = 2)
    private String isLabUser;

    /**
     * Login ID of the auxiliary user.
     * This is a required field with a maximum length of 250 characters.
     */
    @Column(name = "USER_LOGIN_ID", length = 250, nullable = false)
    private String userLoginId;
}
