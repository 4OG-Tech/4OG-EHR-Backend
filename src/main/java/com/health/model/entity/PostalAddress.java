package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the PostalAddress entity, mapping to the "postal_address" table.
 * Stores detailed postal address information, including geographical and postal metadata.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "POSTAL_ADDRESS")
@EqualsAndHashCode(callSuper = true)
public class PostalAddress extends Auditable {

    /**
     * Unique identifier for the contact mechanism.
     */
    @Id
    @Column(name = "CONTACT_MECH_ID", length = 20, nullable = false)
    private String contactMechId;

    /**
     * Name of the recipient.
     */
    @Column(name = "TO_NAME", length = 100)
    private String toName;

    /**
     * Attention name, often used for c/o or special instructions.
     */
    @Column(name = "ATTN_NAME", length = 100)
    private String attnName;

    /**
     * Primary address line.
     */
    @Column(name = "ADDRESS1", length = 255)
    private String address1;

    /**
     * Secondary address line (e.g., suite or apartment).
     */
    @Column(name = "ADDRESS2", length = 255)
    private String address2;

    /**
     * Additional directions or notes related to the address.
     */
    @Column(name = "DIRECTIONS", length = 255)
    private String directions;

    /**
     * Name of the city.
     */
    @Column(name = "CITY", length = 100)
    private String city;

    /**
     * Primary postal code or ZIP code.
     */
    @Column(name = "POSTAL_CODE", length = 60)
    private String postalCode;

    /**
     * Extended postal code (e.g., ZIP+4).
     */
    @Column(name = "POSTAL_CODE_EXT", length = 60)
    private String postalCodeExt;

    /**
     * Country identifier (linked to a geo table if applicable).
     */
    @Column(name = "COUNTRY_GEO_ID", length = 20)
    private String countryGeoId;

    /**
     * State or province identifier (linked to a geo table if applicable).
     */
    @Column(name = "STATE_PROVINCE_GEO_ID", length = 20)
    private String stateProvinceGeoId;

    /**
     * County identifier (linked to a geo table if applicable).
     */
    @Column(name = "COUNTY_GEO_ID", length = 20)
    private String countyGeoId;

    /**
     * Geo identifier for the postal code (if applicable).
     */
    @Column(name = "POSTAL_CODE_GEO_ID", length = 20)
    private String postalCodeGeoId;

    /**
     * Geo point identifier for precise geographical location.
     */
    @Column(name = "GEO_POINT_ID", length = 20)
    private String geoPointId;

    /**
     * Additional notes or comments related to the address.
     */
    @Column(name = "NOTES", length = 5000)
    private String notes;

    /**
     * Name of the continent (optional metadata).
     */
    @Column(name = "CONTINENT_NAME", length = 50)
    private String continentName;
}