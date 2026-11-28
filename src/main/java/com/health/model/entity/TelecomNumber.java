package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the TelecomNumber entity, mapping to the "telecom_number" table.
 * Stores details related to telecommunication numbers such as contact numbers, mobile numbers, and related metadata.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "TELECOM_NUMBER")
@EqualsAndHashCode(callSuper = true)
public class TelecomNumber extends Auditable {

    /**
     * Unique identifier for the contact mechanism.
     */
    @Id
    @Column(name = "CONTACT_MECH_ID", length = 20, nullable = false)
    private String contactMechId;

    /**
     * Country code for the telephone number (e.g., +1 for the US).
     */
    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode;

    /**
     * Mobile number associated with the contact.
     */
    @Column(name = "MOBILE_NUMBER", length = 20)
    private String mobileNumber;

    /**
     * Area code for the contact number (e.g., 415 for San Francisco).
     */
    @Column(name = "AREA_CODE", length = 10)
    private String areaCode;

    /**
     * Complete contact number, including extensions if applicable.
     */
    @Column(name = "CONTACT_NUMBER", length = 60)
    private String contactNumber;

    /**
     * Name of the person to ask for when calling this number.
     */
    @Column(name = "ASK_FOR_NAME", length = 100)
    private String askForName;
}