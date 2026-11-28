package com.health.model.entity;

import java.sql.Timestamp;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing a cancelled user in the system.
 * This entity extends Auditable to inherit auditing fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CANCELLED_USER")
public class CancelledUser extends Auditable {

    @Id
    @Column(name = "CANCELLATION_ID", length = 20, nullable = false)
    private String cancellationId;
    
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;
    
    @Column(name = "USER_LOGIN_ID", length = 255, nullable = false)
    private String userLoginId;
    
    @Column(name = "NAME", length = 255, nullable = false)
    private String name;
    
    @Column(name = "ORG_NAME", length = 255)
    private String orgName;
    
    @Column(name = "USER_COUNT", length = 10)
    private String userCount;
    
    @Column(name = "CANCELED_TIMESTAMP")
    private Timestamp canceledTimestamp;
    
    @Column(name = "ACCOUNT_CREATION", length = 20)
    private Long accountCreation;
    
    @Column(name = "CURRENT_PLAN", length = 255)
    private String currentPlan;
    
    @Column(name = "PLAN_STATUS", length = 255)
    private String planStatus;
    
    @Column(name = "EXPANSIVE_REPORTS", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String expansiveReports;
    
    @Column(name = "REASON_EXPENSIVE", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String reasonExpensive;
    
    @Column(name = "REASON_PRODUCT_EXPECTATION", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String reasonProductExpectation;
    
    @Column(name = "REASON_LACK_OF_NEW_FEATURES", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String reasonLackOfNewFeatures;
    
    @Column(name = "REASON_SLOW_PERFORMANCE", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String reasonSlowPerformance;
    
    @Column(name = "REASON_POOR_USER_INTERFACE", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String reasonPoorUserInterface;
    
    @Column(name = "REASON_SECURITY_CONCERNS", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String reasonSecurityConcerns;
    
    @Column(name = "REASON_LACK_OF_SUPPORT", length = 10, columnDefinition = "VARCHAR(10) DEFAULT 'FALSE'")
    private String reasonLackOfSupport;
    
    @Column(name = "EXTRA_REASON", length = 320)
    private String extraReason;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party party;
}
