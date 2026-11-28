package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Date;

@Entity
@Table(name = "SMS_HEALTH")
@Getter
@Setter
public class SmsHealth {

    @Id
    @Column(name = "SMS_ID", length = 20, nullable = false)
    private String smsId;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID_FROM", referencedColumnName = "PARTY_ID")
    private Party partyFrom;  // Assuming Party entity exists

    @ManyToOne
    @JoinColumn(name = "PARTY_ID_TO", referencedColumnName = "PARTY_ID")
    private Party partyTo;  // Assuming Party entity exists

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID")
    private HealthCareVisit healthCareVisit;  // Assuming HealthCareVisit entity exists

    @Column(name = "TYPE", length = 20)
    private String type;

    @Lob
    @Column(name = "MESSAGE", columnDefinition = "MEDIUMTEXT")
    private String message;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_UPDATED_STAMP")
    private Date lastUpdatedStamp;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_UPDATED_TX_STAMP")
    private Date lastUpdatedTxStamp;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_STAMP")
    private Date createdStamp;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_TX_STAMP")
    private Date createdTxStamp;
}

