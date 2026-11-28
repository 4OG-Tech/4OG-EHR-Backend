package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

/**
 * Entity class representing the PARTY_REFER table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "PARTY_REFER")
@Data // Generates getters, setters, equals, hashCode, and toString
public class PartyRefer  extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "REFER_ID", length = 20, nullable = false)
    private String referId; // Primary key
    
    @Column(name = "PARTY_ID")
    private String partyId;

    @Column(name = "REFERRED_BY_PARTY_ID")
    private String referredByPartyId;

    @Column(name = "REFERRED_TO_PARTY_ID")
    private String referredToPartyId;
    
    @Column(name = "HEALTH_CARE_VISIT_ID")
    private String healthCareVisitId;
    
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private transient Party party;

    @ManyToOne
    @JoinColumn(name = "REFERRED_BY_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private transient  Party referredByParty;

    @ManyToOne
    @JoinColumn(name = "REFERRED_TO_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private transient  Party referredToParty;


    @Column(name = "NAME", length = 60)
    private String name; // Name of the referred person

    @Column(name = "EMAIL", length = 60)
    private String email; // Email of the referred person

    @Column(name = "PHONE", length = 60)
    private String phone; // Phone number of the referred person
    
    @Column(name = "MOBILE_COUNTRY_CODE")
    private String mobileCountryCode;
    
    @Column(name = "COUNTRY_CODE")
    private String countryCode;

    @Column(name = "NOTES", length = 3000)
    private String notes; // Notes regarding the referral

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private transient HealthCareVisit healthCareVisit;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FROM_TIME")
    private Date fromTime; // Start time of referral

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "THRU_TIME")
    private Date thruTime; // End time of referral
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}
