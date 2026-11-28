package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;

/**
 * Entity representing the HealthCareAlert table.
 * This entity stores alerts related to health care visits and patients.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_ALERT")
@Data
@EqualsAndHashCode(callSuper = true)
public class HealthCareAlert extends Auditable implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the health care alert.
     */
    @Id
    @Column(name = "HEALTH_CARE_ALERT_ID", length = 20, nullable = false)
    private String healthCareAlertId;

    /**
     * Foreign key reference to the health care visit.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    /**
     * Foreign key reference to the patient.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARTY_ID")
    private Patient patient;

    /**
     * Alert message.
     */
    @Column(name = "ALERT", length = 3500)
    private String alert;

    /**
     * Visibility flag.
     */
    @Column(name = "VISIBILITY", length = 1)
    private String visibility;

    /**
     * Foreign key reference to visibility party.
     */
    @Column(name = "VISIBILITY_PARTY_ID", length = 20)
    private String visibilityPartyId;

    /**
     * Start date of the alert.
     */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FROM_DATE")
    private Date fromDate;

    /**
     * End date of the alert.
     */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "THRU_DATE")
    private Date thruDate;
}