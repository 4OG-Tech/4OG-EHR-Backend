package com.health.model.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents the IpBlockedAccount entity, mapping to the "ip_blocked_accounts" table.
 * Tracks accounts blocked based on IP addresses.
 */
@Data
@Entity
@Table(name = "IP_BLOCKED_ACCOUNTS")
public class IpBlockedAccount {

    /**
     * Unique identifier for the blocked account record.
     */
    @Id
    @Column(name = "TRACK_ID", nullable = false, length = 20)
    private String trackId;

    /**
     * The user login ID associated with the blocked account.
     */
    @Column(name = "USER_LOGIN_ID", nullable = false, length = 255)
    private String userLoginId;

    /**
     * IP address that is blocked, typically in IPv4 or IPv6 format.
     */
    @Column(name = "IP_ADDRESS", nullable = false, length = 45)
    private String ipAddress;

    /**
     * Geolocation information of the IP address, if available.
     */
    @Lob
    @Column(name = "GEO_LOCATION")
    private String geoLocation;

    /**
     * User agent string of the blocked device or browser.
     */
    @Lob
    @Column(name = "USER_AGENT")
    private String userAgent;

    /**
     * Timestamp indicating when the account was blocked.
     * Defaults to the current timestamp when the record is created.
     */
    @Column(name = "CREATED_STAMP", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdStamp;
}