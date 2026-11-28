package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Entity class representing the "USER_LOGIN" table in the database.
 * Maps each column to a corresponding field in the class.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USER_LOGIN")
@Data
@EqualsAndHashCode(callSuper = true) 
public class UserLogin extends 	Auditable{

    @Id
    @Column(name = "USER_LOGIN_ID", nullable = false, length = 250)
    private String userLoginId; // Primary key

    @Column(name = "CURRENT_PASSWORD", length = 60)
    private String currentPassword; // Current password of the user

    @Column(name = "PASSWORD_HINT", length = 255)
    private String passwordHint; // Password hint for the user

    @Column(name = "IS_SYSTEM", length = 1)
    private String isSystem; // Indicates if the user is a system user

    @Column(name = "ENABLED", length = 1)
    private String enabled; // Indicates if the user is enabled

    @Column(name = "HAS_LOGGED_OUT", length = 1)
    private String hasLoggedOut; // Indicates if the user has logged out

    @Column(name = "REQUIRE_PASSWORD_CHANGE", length = 1)
    private String requirePasswordChange; // Indicates if password change is required

    @Column(name = "LAST_CURRENCY_UOM", length = 20)
    private String lastCurrencyUom; // Last currency used by the user

    @Column(name = "LAST_LOCALE", length = 10)
    private String lastLocale; // Last locale used by the user

    @Column(name = "LAST_TIME_ZONE", length = 60)
    private String lastTimeZone; // Last time zone used by the user

    @Column(name = "DISABLED_DATE_TIME")
    private Date disabledDateTime; // Date and time when the user was disabled

    @Column(name = "SUCCESSIVE_FAILED_LOGINS", precision = 20, scale = 0)
    private BigDecimal successiveFailedLogins; // Number of successive failed login attempts

    @Column(name = "EXTERNAL_AUTH_ID", length = 250)
    private String externalAuthId; // External authentication ID

    @Column(name = "USER_LDAP_DN", length = 250)
    private String userLdapDn; // LDAP distinguished name for the user

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Party party; // Correct - Use the actual Entity class
    
    // Add getPartyId() to return the partyId as a String
    public String getPartyId() {
        return (party != null) ? party.getPartyId() : null;
    }

    @Column(name = "PRIMARY_PHONE", length = 20)
    private String primaryPhone; // Primary phone number of the user

    @Column(name = "MOBILE_COUNTRY_CODE", length = 20)
    private String mobileCountryCode; // Mobile country code

    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode; // Country code

    @Column(name = "MOBILE_NUMBER", length = 20)
    private String mobileNumber; // Mobile number of the user

    @Column(name = "TMP_PRIMARY_PHONE", length = 20)
    private String tmpPrimaryPhone; // Temporary primary phone number

    @Column(name = "PASSWORD_EXPIRED_TIME", length = 255)
    private String passwordExpiredTime; // Password expiration time

    @Column(name = "PASSWORD_SETTED", length = 255)
    private String passwordSetted; // Indicates if the password is set

    @Column(name = "COUNTRY_BY_IP", length = 5)
    private String countryByIp; // Country detected by IP address
    
    @Column(name = "OTP_CODE", length = 10)
    private String otpCode; // The generated OTP code

    @Column(name = "OTP_EXPIRES_AT")
    private LocalDateTime otpExpiresAt; // When the OTP becomes invalid

    @Column(name = "OTP_VERIFIED", length = 1)
    private String otpVerified; // 'Y' if OTP verified, 'N' otherwise

    @Column(name = "OTP_CREATED_AT")
    private LocalDateTime otpCreatedAt; // When the OTP was created (used for daily reset & tracking)

    @Column(name = "DAILY_SMS_ATTEMPT_COUNT", columnDefinition = "int default 0")
    private Integer dailySmsAttemptCount = 0;

    @Column(name = "TOTAL_SMS_ATTEMPT_COUNT", columnDefinition = "int default 0")
    private Integer totalSmsAttemptCount = 0;

    @Column(name = "FORCE_LOGOUT_AT")
    private LocalDateTime forceLogoutAt; // Set by admin "Close All Active Sessions" - main app JWT filter should reject tokens issued before this timestamp
}