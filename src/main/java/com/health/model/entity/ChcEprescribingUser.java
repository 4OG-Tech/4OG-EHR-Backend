package com.health.model.entity;

import jakarta.persistence.*;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CHC_E_PRESCRIBING_USER")
public class ChcEprescribingUser extends Auditable{

    @Id
    @Column(name = "E_PRESCRIBING_USER_ID", nullable = false, length = 20)
    private String ePrescribingUserId;

    @Column(name = "USER_LOGIN_ID", nullable = false, length = 250)
    private String userLoginId;

    @ManyToOne   
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", nullable = false)    
    private Party party;

    @Column(name = "USER_NAME", nullable = false, length = 250)
    private String userName;
    
    @Column(name = "PW", nullable = false, length = 250)
    private String pw;
    
    @Column(name = "OBJECT_ID", nullable = false, length = 250)
    private String objectId;

    @Column(name = "E_PRESCRIBING_STATUS", length = 15)
    private String ePrescribingStatus;

    @Column(name = "VENDOR", length = 10)
    private String vendor;
    
    @Column(name = "EPCS_PIN", nullable = false, length = 250)
    private String epcsPin;

    // Getters and Setters
}

