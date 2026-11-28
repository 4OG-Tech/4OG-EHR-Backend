package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Represents the MessageParty entity, mapping to the "message_party" table.
 * This entity tracks message recipients, their roles, and interaction metadata.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "MESSAGE_PARTY")
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "message") 
public class MessageParty extends Auditable {

    /**
     * Unique identifier for the message party record.
     */
    @Id
    @Column(name = "MESSAGE_PARTY_ID", nullable = false, length = 20)
    private String messagePartyId;

    /**
     * Many-to-one relationship linking to the associated message.
     */
    @ManyToOne
    @JoinColumn(name = "MESSAGE_ID", referencedColumnName = "MESSAGE_ID")
    private Message message;

    /**
     * Many-to-one relationship linking to the recipient's party.
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID_TO", referencedColumnName = "PARTY_ID")
    private Party partyIdTo;

    /**
     * Role type ID of the recipient.
     */
    @Column(name = "ROLE_TYPE_ID_TO", length = 20)
    private String roleTypeIdTo;

    /**
     * Flag indicating the type of address (e.g., primary, secondary).
     */
    @Column(name = "ADDRESS_FLAG", length = 20)
    private String addressFlag;

    /**
     * Indicates if the message has been read by the recipient.
     * Expected values: "Y" (Yes) or "N" (No).
     */
    @Column(name = "IS_READ", length = 1)
    private String isRead;

    /**
     * Indicates if the recipient is allowed to reply to the message.
     * Expected values: "Y" (Yes) or "N" (No).
     */
    @Column(name = "ALLOW_REPLY", length = 20)
    private String allowReply;

    /**
     * Indicates if the message is deleted by the recipient.
     * Expected values: "Y" (Yes) or "N" (No).
     */
    @Column(name = "IS_DELETED", length = 1)
    private String isDeleted;
}