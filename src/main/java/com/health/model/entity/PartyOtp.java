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
 * Represents the PartyOtp entity which maps to the "PARTY_OTP" table in the database.
 * This entity stores the OTP (One-Time Password) and its associated data for a party.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_OTP") // Maps this class to the database table "PARTY_OTP"
@EqualsAndHashCode(callSuper = true)
public class PartyOtp extends Auditable {

    /**
     * Party identifier associated with the OTP record.
     * This is the primary key for the "PARTY_OTP" table.
     */
    @Id
    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;

    /**
     * OTP (One-Time Password) generated for the party.
     * This is used for verifying the party's identity during the authentication process.
     */
    @Column(name = "OTP", length = 10)
    private String otp;

    /**
     * OTP count that represents the number of attempts made to enter the OTP.
     * Defaults to '3' to indicate the allowed attempts before locking.
     */
    @Column(name = "OTP_COUNT", length = 1)
    private String otpCount = "3";

    /**
     * Flag to indicate whether the OTP has been verified.
     * Defaults to 0 (false) to indicate that the OTP has not been verified.
     */
    @Column(name = "VERIFIED", nullable = false)
    private boolean verified = false;

    /**
     * Foreign key constraint linking the PARTY_ID in this table to the "party" table.
     * Ensures that the OTP record is associated with an existing party in the system.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party party;
}
