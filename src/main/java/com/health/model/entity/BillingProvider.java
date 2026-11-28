package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Table(name = "BILLING_PROVIDER", uniqueConstraints = {
    @UniqueConstraint(columnNames = "PARTY_ID")
})
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class BillingProvider extends Auditable {

    @Id
    @Column(name = "BILLING_PROVIDER_ID", nullable = false, length = 20)
    private String billingProviderId;

    @Column(name = "PARTY_ID_FROM", nullable = false, length = 20)
    private String partyIdFrom;

    @Column(name = "PARTY_ID", nullable = false, length = 20, unique = true)
    private String partyId;

    @Column(name = "PROVIDER_FIRST_NAME", length = 100)
    private String providerFirstName;

    @Column(name = "PROVIDER_LAST_NAME", length = 100)
    private String providerLastName;

    @Column(name = "ORG_NAME", length = 100)
    private String orgName;

    @Column(name = "DBA_NAME", length = 100)
    private String dbaName;

    @Column(name = "MOBILE_COUNTRY_CODE", nullable = false, length = 10)
    private String mobileCountryCode;

    @Column(name = "MOBILE_NUMBER", nullable = false, length = 20)
    private String mobileNumber;

    @Column(name = "NPI_TYPE", length = 20)
    private String npiType;

    @Column(name = "NPI_NUMBER", nullable = false, length = 20)
    private String npiNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "TAX_ID_TYPE", nullable = false, length = 3)
    private TaxIdType taxIdType = TaxIdType.SSN;

    @Column(name = "TAX_ID_NUMBER", nullable = false, length = 30)
    private String taxIdNumber;
    
    @Column(name = "TAXONOMY_CODE", length = 50)
    private String taxonomyCode;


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

    @Column(name = "SUBMITTER_FIRST_NAME", length = 50)
    private String submitterFirstName;

    @Column(name = "SUBMITTER_LAST_NAME", length = 50)
    private String submitterLastName;

    @Column(name = "SUBMITTER_ORGANIZATION_NAME", length = 100)
    private String submitterOrganizationName;

    @Column(name = "SUBMITTER_MOBILE_COUNTRY_CODE", length = 20)
    private String submitterMobileCountryCode;

    @Column(name = "SUBMITTER_MOBILE_NUMBER", length = 30)
    private String submitterMobileNumber;
    
    @Column(name = "SERVICE_CODE", length = 50)
    private String serviceCode;

    @Column(name = "CURRENCY", length = 20)
    private String currency;
    
    @Column(name = "STATUS", length = 20)
    private String status;

    public enum TaxIdType {
        SSN,
        EIN
    }
}
