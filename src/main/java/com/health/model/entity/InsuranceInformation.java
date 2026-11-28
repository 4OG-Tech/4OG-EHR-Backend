package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

@Data
@Entity
@Table(name = "INSURANCE_INFORMATION")
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = false)
public class InsuranceInformation {

    @Id
    @Column(name = "INSURANCE_INFORMATION_ID", nullable = false, length = 20)
    private String insuranceInformationId;

    @Column(name = "PARTY_ID_FROM", nullable = false, length = 20)
    private String partyIdFrom;

    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;
    
    @Column(name = "INSURANCE_TYPE", nullable = false, length = 20)
    private String insuranceType;
    
    @Column(name = "CLAIM_TYPE", nullable = false, length = 50)
    private String clamType;
    
    @Column(name = "PAYER_ID", nullable = false, length = 20)
    private String payerId;
    
    @Column(name = "PAYER_ID_NAME", nullable = false, length = 50)
    private String payerIdName;

    @Column(name = "HEALTH_INSURANCE_PROGRAM", nullable = false, length = 100)
    private String healthInsuranceProgram;

    @Column(name = "INSURANCE_NUMBER", nullable = false, length = 100)
    private String insuranceNumber;
    
    @Column(name = "GROUP_NUMBER", length = 50)
    private String groupNumber;

    @Column(name = "PATIENT_RELATIONSHIP_TO_INSURED", nullable = false, length = 50)
    private String patientRelationshipToInsured;
    
    @Column(name = "START_DATE", length = 20)
    private String startDate;
    
    @Column(name = "END_DATE", length = 20)
    private String endDate;
    
    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode;

    @Column(name = "MOBILE_NUMBER", length = 20)
    private String mobileNumber;

    @Column(name = "FIRST_NAME", nullable = false, length = 100)
    private String firstName;

    @Column(name = "LAST_NAME", nullable = false, length = 100)
    private String lastName;

    @Column(name = "GENDER", nullable = false, length = 1)
    private String gender;

    @Column(name = "BIRTH_DATE", nullable = false)
    private Date birthDate;

    @Column(name = "ADDRESS_LINE1", nullable = false, length = 255)
    private String addressLine1;

    @Column(name = "ADDRESS_LINE2", length = 255)
    private String addressLine2;

    @Column(name = "CITY", nullable = false, length = 100)
    private String city;

    @Column(name = "POSTAL_CODE", nullable = false, length = 20)
    private String postalCode;

    @Column(name = "STATE_PROVINCE_GEO_ID", nullable = false, length = 10)
    private String stateProvinceGeoId;

    @Column(name = "COUNTRY_GEO_ID", nullable = false, length = 10)
    private String countryGeoId;
    
    @Column(name = "DEMOGRAPHICS_STATUS")
    private Boolean demographicsStatus;
}