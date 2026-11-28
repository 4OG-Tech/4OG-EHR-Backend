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
 * Represents the ReferAssign entity, which maps to the "REFER_ASSIGN" table in the database.
 * This entity stores information about doctor referrals, including the referring party, referred party, and related contact details.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "REFER_ASSIGN") // Maps this class to the "REFER_ASSIGN" table in the database
@EqualsAndHashCode(callSuper = true)
public class ReferAssign extends Auditable {

    /**
     * Unique identifier for the referral assignment.
     * This is the primary key for the "REFER_ASSIGN" table.
     */
    @Id
    @Column(name = "REFER_ASSIGN_ID", nullable = false, length = 20)
    private String referAssignId;
    
    
    @Column(name = "DOCTOR_PARTY_ID")
    private String doctorPartyId;

    /**
     * The party ID of the doctor making the referral.
     * This is a foreign key that links to the "party" table (doctor's details).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID",insertable = false, updatable = false)
    private Party doctorParty;

    /**
     * The party ID of the person being referred to.
     * This field holds the ID of the referred party.
     */

    @Column(name = "REFERRED_TO_PARTY_ID", length = 20)
    private String referredToPartyId;
    /**
     * Name of the referral.
     * Contains the name of the referral person or entity.
     */
    @Column(name = "NAME", length = 60)
    private String name;

    /**
     * Email address for the referral contact.
     * Stores the email of the referral contact.
     */
    @Column(name = "EMAIL", length = 60)
    private String email;

    /**
     * Phone number for the referral contact.
     * Stores the phone number of the referral contact.
     */
    @Column(name = "PHONE", length = 60)
    private String phone;
    
    @Column(name = "MOBILE_COUNTRY_CODE")
    private String mobileCountryCode;
    
    @Column(name = "COUNTRY_CODE")
    private String countryCode;

    /**
     * Additional notes for the referral.
     * Contains any extra information or notes about the referral assignment.
     */
    @Column(name = "NOTES", length = 3000)
    private String notes;

}
