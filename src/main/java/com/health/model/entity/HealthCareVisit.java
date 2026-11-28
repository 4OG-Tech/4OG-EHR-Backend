package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Entity class representing a health care visit in the system.
 * This entity extends Auditable to inherit auditing fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_VISIT")
public class HealthCareVisit extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;
    
    @Column(name = "PARTY_ID", length = 20)
    private String patientId;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;
    
    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId;
    
    @ManyToOne
    @JoinColumn(name = "DOCTOR_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Doctor doctor;
    
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;
    
    @Column(name = "THRU_DATE")
    private Timestamp thruDate;
    
    @Column(name = "DOCTOR_COMMENT", length = 255)
    private String doctorComment;
    
    @Column(name = "CHARGES", precision = 18, scale = 6)
    private BigDecimal charges;
    
    @Column(name = "DESCRIPTION", length = 255)
    private String description;
    
    @Column(name = "CREATED_DOCTOR_PARTY_ID", length = 255)
    private String createdDoctorPartyId;
    
    @Column(name = "OLD_PARTY_ID", length = 10)
    private String oldPartyId;
    
    @Column(name = "OLD_PARENT_ID", length = 10)
    private String oldParentId;
    
    @Column(name = "CCD_IMPORT_REQUEST", length = 20)
    private String ccdImportRequest;
}
