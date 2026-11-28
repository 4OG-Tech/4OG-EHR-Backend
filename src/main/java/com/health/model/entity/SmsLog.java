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
 * Represents the SmsLog entity, which maps to the "SMS_LOG" table in the database.
 * This entity tracks SMS usage data, including SMS counts, balances, and sent SMS statistics for a specific party (e.g., school).
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "SMS_LOG") // Maps this class to the "SMS_LOG" table in the database
@EqualsAndHashCode(callSuper = true)
public class SmsLog extends Auditable {

    /**
     * The unique ID of the school party.
     * This is the primary key for the SMS log record and represents the school party associated with the log.
     */
    @Id
    @Column(name = "SCHOOL_PARTY_ID", length = 20 , nullable = false)
    private String schoolPartyId;

    /**
     * The total number of SMS messages available.
     * Tracks the total count of SMS messages for the specific school party.
     */
    @Column(name = "SMS_COUNT", length = 10)
    private String smsCount;

    /**
     * The number of SMS messages remaining in the balance.
     * Represents the remaining SMS count available for the specific school party.
     */
    @Column(name = "BALANCE_SMS_COUNT", length = 10)
    private String balanceSmsCount;

    /**
     * The number of SMS messages sent by the school party.
     * Tracks the count of SMS messages already sent by the school party.
     */
    @Column(name = "SEND_SMS_COUNT", length = 10)
    private String sendSmsCount;

    /**
     * Many-to-One relationship with Party entity.
     * Maps SCHOOL_PARTY_ID in this table to PARTY_ID in the Party table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SCHOOL_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party schoolParty;
}
