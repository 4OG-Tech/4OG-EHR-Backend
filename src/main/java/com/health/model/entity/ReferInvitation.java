package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the ReferInvitation entity, which maps to the "REFER_INVITATION" table in the database.
 * This entity stores information about the referral invitations, including party details, email, and referral status.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "REFER_INVITATION") // Maps this class to the "REFER_INVITATION" table in the database
@EqualsAndHashCode(callSuper = true)
public class ReferInvitation extends Auditable {

    /**
     * Unique identifier for the referral invitation.
     * This is the primary key for the "REFER_INVITATION" table.
     */
    @Id
    @Column(name = "INVITATION_ID", nullable = false, length = 20)
    private String invitationId;

    /**
     * The party ID associated with the referral invitation.
     * This is a foreign key that links to the "party" table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party party;

    /**
     * The email address where the invitation is sent.
     * Stores the recipient's email address for the referral invitation.
     */
    @Column(name = "EMAIL_ID_TO", length = 255)
    private String emailIdTo;

    /**
     * Description or subject of the referral invitation.
     * Stores a brief description related to the referral invitation.
     */
    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    /**
     * The ID of the party who referred this invitation.
     * Stores the ID of the individual who sent the referral invitation.
     */
    @Column(name = "REFERRED_BY", length = 10)
    private String referredBy;

    /**
     * The amount of credit earned through the referral invitation.
     * Tracks the earned credit as a result of the referral.
     */
    @Column(name = "CREDIT_EARNED")
    private Integer creditEarned;

    /**
     * The user status of the referral invitation.
     * Tracks the current status of the user associated with the invitation.
     */
    @Column(name = "USER_STATUS", length = 50)
    private String userStatus;

    /**
     * The product associated with the referral invitation.
     * Stores the name of the product linked to the referral invitation.
     */
    @Column(name = "PRODUCT", length = 255)
    private String product;

    
}
