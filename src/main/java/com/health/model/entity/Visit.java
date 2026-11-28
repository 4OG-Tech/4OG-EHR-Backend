package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;

/**
 * Entity class representing the VISIT table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "VISIT")
@Data // Generates getters, setters, equals, hashCode, and toString
public class Visit extends Auditable {

    @Id
    @Column(name = "VISIT_ID", length = 20, nullable = false)
    private String visitId; // Primary key

    @Column(name = "VISITOR_ID", length = 20)
    private String visitorId; // Foreign key referencing visitor

    @Column(name = "USER_LOGIN_ID", length = 250)
    private String userLoginId; // User login ID

    @Column(name = "USER_CREATED", length = 1)
    private String userCreated; // Indicates if user was created

    @Column(name = "SESSION_ID", length = 250)
    private String sessionId; // Session ID for visit tracking

    @Column(name = "SERVER_IP_ADDRESS", length = 20)
    private String serverIpAddress; // Server IP address

    @Column(name = "SERVER_HOST_NAME", length = 255)
    private String serverHostName; // Server host name

    @Column(name = "WEBAPP_NAME", length = 60)
    private String webAppName; // Name of the web application

    @Column(name = "INITIAL_LOCALE", length = 60)
    private String initialLocale; // Initial locale of the visit

    @Column(name = "INITIAL_REQUEST", length = 255)
    private String initialRequest; // Initial request URL

    @Column(name = "INITIAL_REFERRER", length = 255)
    private String initialReferrer; // Initial referrer URL

    @Column(name = "INITIAL_USER_AGENT", length = 255)
    private String initialUserAgent; // Initial user agent

    @Column(name = "USER_AGENT_ID", length = 20)
    private String userAgentId; // Foreign key referencing user_agent

    @Column(name = "CLIENT_IP_ADDRESS", length = 20)
    private String clientIpAddress; // Client IP address

    @Column(name = "CLIENT_HOST_NAME", length = 255)
    private String clientHostName; // Client host name

    @Column(name = "CLIENT_USER", length = 60)
    private String clientUser; // Client user

    @Column(name = "CLIENT_IP_ISP_NAME", length = 60)
    private String clientIpIspName; // ISP name for client IP

    @Column(name = "CLIENT_IP_POSTAL_CODE", length = 60)
    private String clientIpPostalCode; // Postal code of client IP
    
    @ManyToOne
    @JoinColumn(name = "CLIENT_IP_COUNTRY_GEO_ID", referencedColumnName = "GEO_ID", insertable = false, updatable = false)
    private Geo clientIpCountryGeo;// Foreign key referencing geo (country)
    
    @ManyToOne
    @JoinColumn(name = "CLIENT_IP_STATE_PROV_GEO_ID", referencedColumnName = "GEO_ID", insertable = false, updatable = false)
    private Geo clientIpStateProvGeo; // Foreign key referencing geo (state/province)

    @Column(name = "CLIENT_IP_COUNTRY_GEO_ID", length = 20)
    private String clientIpCountryGeoId; 

    @Column(name = "COOKIE", length = 60)
    private String cookie; // Cookie information

    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    @Column(name = "THRU_DATE")
    private Timestamp thruDate;

    @ManyToOne
    @JoinColumn(name = "CONTACT_MECH_ID", referencedColumnName = "CONTACT_MECH_ID")
    private ContactMech contactMech;

    @ManyToOne
    @JoinColumn(name = "ROLE_TYPE_ID", referencedColumnName = "ROLE_TYPE_ID")
    private RoleType roleType;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Party party; 
}
