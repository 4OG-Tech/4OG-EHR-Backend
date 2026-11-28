package com.health.model.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareAudit entity which maps to the "HEALTH_CARE_AUDIT" table in the database.
 * This entity stores audit logs for tracking various actions within the system.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_AUDIT") // Maps this class to the database table "HEALTH_CARE_AUDIT"
@EqualsAndHashCode(callSuper = true)
public class HealthCareAudit extends Auditable {

    /**
     * Primary key for the "HEALTH_CARE_AUDIT" table.
     * Represents the unique identifier for each audit log record.
     */
    @Id
    @Column(name = "AUDIT_LOG_ID", nullable = false, length = 20)
    private String auditLogId;

    /**
     * Identifier of the parent record associated with the audit log.
     * Used to reference the parent entity of the action being audited.
     */
    @Column(name = "PARENT_ID", nullable = false, length = 20)
    private String parentId;

    /**
     * Party identifier for the actor initiating the action.
     * Refers to the party performing the action that is being logged.
     */
    @Column(name = "PARTY_ID_FROM", nullable = false, length = 20)
    private String partyIdFrom;

    /**
     * Party identifier for the recipient of the action.
     * Refers to the party receiving the action being logged.
     */
    @Column(name = "PARTY_ID_TO", length = 20)
    private String partyIdTo;

    /**
     * Role type identifier for the actor initiating the action.
     * Refers to the role of the party performing the action.
     */
    @Column(name = "ROLE_TYPE_ID_FROM", nullable = false, length = 20)
    private String roleTypeIdFrom;

    /**
     * Role type identifier for the recipient of the action.
     * Refers to the role of the party receiving the action.
     */
    @Column(name = "ROLE_TYPE_ID_TO", length = 20)
    private String roleTypeIdTo;

    /**
     * Timestamp of the action being audited.
     * Represents the exact time when the action was performed.
     */
    @Column(name = "TIME_STAMP")
    private Timestamp timeStamp;

    /**
     * Type of the action being audited.
     * Represents the category or type of the action (e.g., CREATE, UPDATE, DELETE).
     */
    @Column(name = "TYPE", length = 30)
    private String type;

    /**
     * Action taken during the event that is being audited.
     * Represents the specific action (e.g., modify, delete, etc.) performed.
     */
    @Column(name = "ACTION", length = 20)
    private String action;

    /**
     * Identifier of the row being affected by the action.
     * This is often used for tracking the specific record being modified.
     */
    @Column(name = "ROW_ID", length = 20)
    private String rowId;

    /**
     * The previous value of the affected row before the action was performed.
     * Used for tracking changes made to the data.
     */
    @Column(name = "OLD_VALUE", columnDefinition = "TEXT")
    private String oldValue;

    /**
     * The new value of the affected row after the action was performed.
     * Used for tracking changes made to the data.
     */
    @Column(name = "NEW_VALUE", columnDefinition = "TEXT")
    private String newValue;

    /**
     * Description of the action being logged.
     * Provides additional context or details about the action performed.
     */
    @Column(name = "DESCRIPTION", columnDefinition = "MEDIUMTEXT")
    private String description;

    /**
     * Row summary for the affected record.
     * Provides a brief summary or identifier for the specific row that was affected.
     */
    @Column(name = "ROW_SUM", length = 50)
    private String rowSum;

    /**
     * Master type associated with the audit record.
     * Can refer to a specific category or type related to the entity being audited.
     */
    @Column(name = "MASTER_TYPE", length = 255)
    private String masterType;

    /**
     * API logs associated with the audit record.
     * Tracks API calls or actions associated with the recorded action.
     */
    @Column(name = "API_LOGS", length = 3000)
    private String apiLogs;

    /**
     * Geographic location associated with the audit record.
     * Represents the location from which the action was performed, if applicable.
     */
    @Column(name = "GEO_LOCATION", length = 500)
    private String geoLocation;

    /**
     * User agent string associated with the audit record.
     * Tracks the user agent (browser or app) used when the action was performed.
     */
    @Column(name = "USER_AGENT", length = 255)
    private String userAgent;

    /**
     * JSESSION ID associated with the audit record.
     * Tracks the session ID during the time of the action performed.
     */
    @Column(name = "JSESSION_ID", length = 100)
    private String jsessionId;

    /**
     * Product ID related to the audit record.
     * Refers to the specific product or service associated with the action.
     */
    @Column(name = "PRODUCT_ID", length = 50)
    private String productId;
    
    @Column(name = "IP_ADDRESS", length = 250)
    private String ipAddress;
}
