package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_SMS_COUNT")
public class HealthCareSmsCount extends Auditable  {

    @Id
    @Column(name = "PARTY_ID_FROM", length = 20, nullable = false)
    private String partyIdFrom;

    @OneToOne  // Since PARTY_ID_FROM is both PK and FK
    @JoinColumn(name = "PARTY_ID_FROM", referencedColumnName = "PARTY_ID")
    private Party party;

    @Column(name = "SUBSCRIPTION_PLAN", length = 20)
    private String subscriptionPlan;

    @Column(name = "SMS_COUNT", length = 20)
    private String smsCount;

    @Column(name = "SMS_LIMIT", length = 20)
    private String smsLimit;
}

