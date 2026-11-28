package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.UniqueConstraint;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(
        name = "PHARMACY_EMAIL_LIST",
        uniqueConstraints = @UniqueConstraint(
            name = "pharmacy_email_list_tx",
            columnNames = {"PARTY_ID_FROM", "USER_LOGIN_ID", "PHARMACY_NAME", "CONTACT_NUMBER"}
        )
    )
@Data
@EqualsAndHashCode(callSuper = true)
public class PharmacyEmailList extends Auditable {

    /** Unique identifier for the pharmacy. */
    @Id
    @Column(name = "PHARMACY_ID", length = 20, nullable = false)
    private String pharmacyId;

    /** Party ID of the sender. */
    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    /** User login ID associated with the pharmacy. */
    @Column(name = "USER_LOGIN_ID", length = 250)
    private String userLoginId;

    /** Name of the pharmacy. */
    @Column(name = "PHARMACY_NAME", length = 100)
    private String pharmacyName;

    /** Contact number of the pharmacy. */
    @Column(name = "CONTACT_NUMBER", length = 20)
    private String contactNumber;

    /** Country code of the pharmacy location. */
    @Column(name = "COUNTRY_CODE", length = 20)
    private String countryCode;

    /** Primary address line of the pharmacy. */
    @Column(name = "ADDRESS1", length = 255)
    private String address1;

    /** Secondary address line of the pharmacy. */
    @Column(name = "ADDRESS2", length = 255)
    private String address2;

    /** City where the pharmacy is located. */
    @Column(name = "CITY", length = 100)
    private String city;

    /** Postal code of the pharmacy's location. */
    @Column(name = "POSTAL_CODE", length = 60)
    private String postalCode;

    /** Country geographical identifier. */
    @Column(name = "COUNTRY_GEO_ID", length = 20)
    private String countryGeoId;

    /** State or province geographical identifier. */
    @Column(name = "STATE_PROVINCE_GEO_ID", length = 20)
    private String stateProvinceGeoId;

}

