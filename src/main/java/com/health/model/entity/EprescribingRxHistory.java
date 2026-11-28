package com.health.model.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "E_PRESCRIBING_RXHISTORY")
public class EprescribingRxHistory extends Auditable{

    @Id
    @Column(name = "RX_HISTORY_ID", nullable = false, length = 20)
    private String rxHistoryId;

    @Column(name = "USER_LOGIN_ID", nullable = false, length = 250)
    private String userLoginId;

    @Column(name = "PRESCRIPTION_ID", nullable = false, length = 250)
    private String prescriptionId;

    @Column(name = "RX_TYPE", length = 20)
    private String rxType;

    @Column(name = "RX_NUMBER", length = 20)
    private String rxNumber;

    @Column(name = "RX_STATUS", length = 50)
    private String rxStatus;

    @Column(name = "CREATED_DATE")
    private Date createdDate;

    // Getters and Setters
}
