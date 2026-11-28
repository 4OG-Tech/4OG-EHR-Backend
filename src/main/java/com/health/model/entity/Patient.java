package com.health.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entity class representing a Patient.
 * This entity maps to the PATIENT table.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PATIENT")
@AllArgsConstructor
@NoArgsConstructor
public class Patient extends Auditable {

    @Id
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party party;

    @Column(name = "PARTY_ID_FROM", length = 10)
    private String partyIdFrom;
    
    @Column(name = "PATIENT_TYPE", length = 10)
    private String patientType;

    @Column(name = "EIR_PID", length = 5)
    private String eirPid;
    
    @Column(name = "PATIENT_CONTROL_NUMBER", length = 50)
    private String patientControlNumber;

    @Column(name = "BLOOD_GROUP_ID", length = 20)
    private String bloodGroupId; 
    
    @Column(name = "IMPORT_OTP", length = 6)
    private String otp;
    
    @Column(name = "IMPORT_OTP_EXPIRY", length = 50)
    private String otpExpiry;
    
    @Column(name = "OTP_COUNT")
    private String otpCount;
    
    @Column(name = "IMPORTED_BY", length = 3000)
    private String importedBy;
}
