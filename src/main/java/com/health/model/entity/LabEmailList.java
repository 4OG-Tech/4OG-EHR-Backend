package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing the lab email list.
 * This entity maps to the LAB_EMAIL_LIST table.
 */
@Data
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "LAB_EMAIL_LIST")
public class LabEmailList extends Auditable {

    @Id
    @Column(name = "LAB_ID", length = 20, nullable = false)
    private String labId;

    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    @Column(name = "USER_LOGIN_ID", length = 250)
    private String userLoginId;

    @Column(name = "LAB_NAME", length = 100)
    private String labName;

    @Column(name = "CONTACT_NUMBER", length = 20)
    private String contactNumber;

    @Column(name = "COUNTRY_CODE", length = 20)
    private String countryCode;
    
    @Column(name = "MOBILE_COUNTRY_CODE")
    private String mobileCountryCode;

    @Column(name = "ADDRESS1", length = 255)
    private String address1;

    @Column(name = "ADDRESS2", length = 255)
    private String address2;

    @Column(name = "CITY", length = 100)
    private String city;

    @Column(name = "POSTAL_CODE", length = 60)
    private String postalCode;

    @Column(name = "COUNTRY_GEO_ID", length = 20)
    private String countryGeoId;

    @Column(name = "STATE_PROVINCE_GEO_ID", length = 20)
    private String stateProvinceGeoId;
}
