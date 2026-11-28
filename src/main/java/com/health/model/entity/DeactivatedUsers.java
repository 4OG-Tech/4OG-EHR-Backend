package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Represents the DeactivatedUsers entity, mapping to the "deactivated_users" table in the database.
 * This entity keeps track of users who have been deactivated in the system.
 */
@Data
@Entity
@Table(name = "DEACTIVATED_USERS")
public class DeactivatedUsers {

    /**
     * Primary key for the DeactivatedUsers table.
     * This is the unique identifier for the deactivated user's party.
     */
    @Id
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    /**
     * Reference to the Party entity associated with the deactivated user.
     * Uses the PARTY_ID as the foreign key.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party party;

    /**
     * The login ID of the deactivated user.
     * This is used to identify the user within the system.
     */
    @Column(name = "USER_LOGIN_ID", length = 250, nullable = false)
    private String userLoginId;

    /**
     * Timestamp indicating when the deactivation record was last updated.
     */
    @Column(name = "UPDATED_TX_STAMP")
    private LocalDateTime updatedTxStamp;
}