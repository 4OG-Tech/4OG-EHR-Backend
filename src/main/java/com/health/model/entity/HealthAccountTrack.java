package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthAccountTrack entity, mapping to the "health_account_track" table.
 * Tracks account-related activities, including geolocation, user agent, and source details.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_ACCOUNT_TRACK")
@EqualsAndHashCode(callSuper = true)
public class HealthAccountTrack extends Auditable {

    /**
     * Unique identifier for the health account track record.
     */
    @Id
    @Column(name = "TRACK_ID", length = 20, nullable = false)
    private String trackId;

    /**
     * Reference to the associated Party entity.
     */
    @Column(name = "PARTY_ID")
    private String partyId;
    
    /**
     * Geolocation data associated with the account activity.
     */
    @Lob
    @Column(name = "GEO_LOCATION")
    private String geoLocation;

    /**
     * Reference details related to the account activity.
     */
    @Lob
    @Column(name = "REFERENCE")
    private String reference;

    /**
     * Host information for the account activity.
     */
    @Column(name = "HOST", length = 255)
    private String host;

    /**
     * User agent string capturing browser or device details.
     */
    @Lob
    @Column(name = "USER_AGENT")
    private String userAgent;

    /**
     * Referer URL or source information for the account activity.
     */
    @Lob
    @Column(name = "REFERED")
    private String refered;

    /**
     * City associated with the account activity.
     */
    @Column(name = "CITY", length = 50)
    private String city;

    /**
     * Country associated with the account activity.
     */
    @Column(name = "COUNTRY", length = 50)
    private String country;

    /**
     * Timezone of the account activity.
     */
    @Column(name = "TIMEZONE", length = 50)
    private String timezone;

    /**
     * Zipcode of the account activity location.
     */
    @Column(name = "ZIPCODE", length = 50)
    private String zipcode;

    /**
     * Source from which the account activity originated.
     */
    @Column(name = "ACCOUNT_SOURCE", length = 50)
    private String accountSource;
    
    @Column(name = "TERMS_LINK", length = 2000)
    private String termsLink;

    @Column(name = "TERMS_VERSION", length = 25)
    private String termsVersion;

    @Column(name = "TERMS_ACCEPTED")
    private boolean termsAccepted;
}