package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "E_PRESCRIBING")
@Data
public class Eprescribing extends Auditable{

    @Id
    @Column(name = "E_PRESCRIBING_ID", nullable = false, length = 20)
    private String eprescribingId;

    @Column(name = "E_PRESCRIBING_FORM_ID", length = 20)
    private String  eprescribingFormId;

    @Column(name = "PARTY_ID_FROM", length = 10)
    private String partyIdFrom;

    @Column(name = "USER_LOGIN_ID", nullable = false, length = 250)
    private String userLoginId;

    @Column(name = "FAX_NUMBER", length = 10)
    private String faxNumber;

    @Column(name = "PARTY_ID", length = 10)
    private String partyId;
    
    @ManyToOne   
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", nullable = false)    
    private transient Party party;

    @Column(name = "VENDOR", length = 5)
    private String vendor;

    @Column(name = "PARTY_USER", length = 15)
    private String partyUser;

    @Column(name = "E_PRESCRIBING_STATUS", length = 50)
    private String ePrescribingStatus;

    @Column(name = "EPCS_STATUS", nullable = false, length = 20)
    private String epcsStatus;

    @Column(name = "UPGRADE_TO_EPCS", length = 20)
    private String upgradeToEpcs;

    @Column(name = "PARTY_ROLE", length = 20)
    private String partyRole;

    @Column(name = "GROUP_NAME", length = 50)
    private String groupName;

    @Column(name = "E_PRESCRIBING", nullable = false, length = 1)
    private String isPrescribingEnabled;

    @Column(name = "TAX_ID", nullable = false, length = 10)
    private String taxId;

    // Getters and Setters
}

