package com.health.model.entity;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing a Party.
 * This entity maps to the PARTY table.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY")
public class Party extends Auditable {

    @Id
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @ManyToOne
    @JoinColumn(name = "PARTY_TYPE_ID", referencedColumnName = "PARTY_TYPE_ID")
    private PartyType partyType;

    @Column(name = "EXTERNAL_ID", length = 20)
    private String externalId;

    @Column(name = "PREFERRED_CURRENCY_UOM_ID", length = 20)
    private String preferredCurrencyUomId;

    @Column(name = "DESCRIPTION", columnDefinition = "longtext")
    private String description;

    @ManyToOne
    @JoinColumn(name = "STATUS_ID", referencedColumnName = "STATUS_ID")
    private StatusItem status;

    @Column(name = "REASON_FOR_SUSPENDED", length = 200)
    private String reasonForSuspended;

    @Column(name = "SUBS_CANCELLED_CYCLE_END", length = 20)
    private String subsCancelledCycleEnd;

    @Column(name = "SUBSCRIPTION_PLANS", length = 20)
    private String subscriptionPlans;

    @Column(name = "SUBSCRIPTION_ID", length = 255)
    private String subscriptionId;

    @Column(name = "CREATED_DATE")
    private Timestamp createdDate;

    @ManyToOne
    @JoinColumn(name = "CREATED_BY_USER_LOGIN", referencedColumnName = "USER_LOGIN_ID")
    private UserLogin createdBy;

    @Column(name = "LAST_MODIFIED_DATE")
    private LocalDateTime lastModifiedDate;

    @ManyToOne
    @JoinColumn(name = "LAST_MODIFIED_BY_USER_LOGIN", referencedColumnName = "USER_LOGIN_ID")
    private UserLogin lastModifiedBy;

    @Column(name = "DATA_SOURCE_ID", length = 20)
    private String dataSource;

    @Column(name = "IS_UNREAD", length = 1)
    private String isUnread;

    @Column(name = "IS_REMINDER_MAIL_SEND", length = 10)
    private String isReminderMailSend;

    @Column(name = "REMINDER_EMAIL_STATUS", length = 10, columnDefinition = "varchar(10) default 'Y'")
    private String reminderEmailStatus;

    @Column(name = "CALL_STATUS", length = 20)
    private String callStatus;

    @Column(name = "REACTIVATED_USER", length = 5)
    private String reactivatedUser;
}
