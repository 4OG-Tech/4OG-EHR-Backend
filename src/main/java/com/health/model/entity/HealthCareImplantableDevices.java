package com.health.model.entity;

import java.sql.Timestamp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the HealthCareImplantableDevices entity which maps to the "health_care_implantable_devices" table in the database.
 * This entity stores information about implantable medical devices associated with healthcare visits and patients.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_IMPLANTABLE_DEVICES") // Maps this class to the database table
@EqualsAndHashCode(callSuper = true)
public class HealthCareImplantableDevices extends Auditable {

    /**
     * Primary key for the health_care_implantable_devices table.
     * Represents the unique identifier for a healthcare device.
     */
    @Id
    @Column(name = "HEALTH_CARE_DEVICE_ID", nullable = false, length = 20)
    private String healthCareDeviceId;

    /**
     * Foreign key referencing the healthcare visit associated with this device.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    /**
     * Foreign key referencing the patient associated with this device.
     */
    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    /**
     * The date from which the device is in use.
     */
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    /**
     * The date until which the device is in use.
     */
    @Column(name = "THRU_DATE")
    private Timestamp thruDate;

    /**
     * Unique Device Identifier (UDI) for the implantable device.
     */
    @Column(name = "UDI", length = 255)
    private String udi;

    /**
     * Description of the UDI.
     */
    @Column(name = "UDI_DESC", length = 5120)
    private String udiDesc;

    /**
     * JSON data representing UDI details.
     */
    @Column(name = "UDI_JSON", columnDefinition = "MEDIUMTEXT")
    private String udiJson;

    /**
     * Additional notes related to the implantable device.
     */
    @Column(name = "DEVICE_NOTES", length = 3000)
    private String deviceNotes;

    /**
     * Current status of the implantable device.
     */
    @Column(name = "STATUS", length = 20)
    private String status;

    /**
     * Expiration date of the implantable device.
     */
    @Column(name = "EXPIRATION_DATE", length = 20)
    private String expirationDate;

    /**
     * Manufacture date of the implantable device.
     */
    @Column(name = "MANUFACTURE_DATE", length = 20)
    private String manufactureDate;
    
    /**
     * Timestamp indicating when the device record was last updated.
     */
    @Column(name = "UPDATED_TIMESTAMP")
    private Timestamp updatedTimestamp;

    /**
     * User type associated with this device entry.
     */
    @Column(name = "USER_TYPE", length = 1)
    private String userType;

    /**
     * Full name of the user associated with this device entry.
     */
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;

    /**
     * JSON data representing DI (Device Identifier) details.
     */
    @Column(name = "DI_JSON", columnDefinition = "MEDIUMTEXT")
    private String diJson;
}