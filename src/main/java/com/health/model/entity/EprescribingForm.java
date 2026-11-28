package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "E_PRESCRIBING_FORM")
@Data
public class EprescribingForm extends Auditable {
    
    @Id
    @Column(name = "E_PRESCRIBING_FORM_ID", nullable = false, length = 20)
    private String ePrescribingFormId;
    
    @Column(name = "E_PRESCRIBING_STATUS", length = 50)
    private String ePrescribingStatus;
    
    @Column(name = "PARTY_ID_FROM", length = 10)
    private String partyIdFrom;
    
    @Column(name = "PARTY_USER", length = 15)
    private String partyUser;
    
    @Column(name = "VENDOR", length = 5)
    private String vendor;
    
    @Column(name = "USER_LOGIN_ID", nullable = false, length = 250)
    private String userLoginId;
    
    @Column(name = "PARTY_ID", nullable = false, length = 250)
    private String partyId;
    
    @ManyToOne   
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", nullable = false)    
    private transient Party party;
    
    @Column(name = "CLIENT_NAME", length = 100)
    private String clientName;
    
    @Column(name = "FIRST_NAME", length = 100)
    private String firstName;
    
    @Column(name = "LAST_NAME", length = 100)
    private String lastName;
    
    @Column(name = "LICENSE_NO", length = 50)
    private String licenseNo;
    
    @Column(name = "DEA", length = 50)
    private String dea;
    
    @Column(name = "NPI", length = 50)
    private String npi;
    
    @Column(name = "BIRTH_DATE")
    private LocalDate birthDate;
    
    @Column(name = "MOBILE_NUMBER", length = 20)
    private String mobileNumber;
    
    @Column(name = "ADDRESS1", length = 255)
    private String address1;
    
    @Column(name = "ADDRESS2", length = 255)
    private String address2;
    
    @Column(name = "CITY", length = 100)
    private String city;
    
    @Column(name = "POSTAL_CODE", length = 60)
    private String postalCode;
    
    @Column(name = "COUNTRY_GEO_ID", length = 100)
    private String countryGeoId;
    
    @Column(name = "EPCS_STATUS", nullable = false, length = 45)
    private String epcsStatus;
    
    @Column(name = "STATE_PROVINCE_GEO_ID", length = 100)
    private String stateProvinceGeoId;
    
    @Column(name = "E_PRESCRIBING", nullable = false, length = 1)
    private String ePrescribing;
    
    @Column(name = "PROGRESS_STAGE")
    private Integer progressStage;
    
    @Column(name = "ID_ME", length = 45)
    private String idMe;

    // Getters and Setters
}
