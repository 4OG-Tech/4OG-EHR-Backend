package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.sql.Date;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_DENTAL")
@EqualsAndHashCode(callSuper = true)
public class HealthCareDental extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_DENTAL_ID", length = 20, nullable = false)
    private String healthCareDentalId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "DOCTOR_PARTY_ID", length = 20, nullable = false)
    private String doctorPartyId;

    @Column(name = "MAIN_CONCERN", length = 500, nullable = false)
    private String mainConcern;

    @Column(name = "CONCERN_DURATION", length = 20, nullable = false)
    private String concernDuration;

    @Column(name = "DURATION", length = 20, nullable = false)
    private String duration;

    @Column(name = "DENTAL_EXAM", length = 20, nullable = false)
    private String dentalExam;

    @Column(name = "EXTRAORAL_EXAMINATION_FINDINGS", length = 300, nullable = false)
    private String extraoralExaminationFindings;

    @Column(name = "INTRAORAL_FINDINGS", length = 300, nullable = false)
    private String intraoralFindings;

    @Column(name = "HARD_TISSUE_CHARTING", length = 300, nullable = false)
    private String hardTissueCharting;

    @Column(name = "BLEEDING_ON_PROBING", length = 20, nullable = false)
    private String bleedingOnProbing;

    @Column(name = "TOOTH_DECAY", length = 20, nullable = false)
    private String toothDecay;

    @Column(name = "CALCULUS_STATUS", length = 20, nullable = false)
    private String calculusStatus;

    @Column(name = "IMPLANT_PRESENT", length = 20, nullable = false)
    private String implantPresent;
    
    @Column(name = "IMPLANT_LOCATION", length = 50, nullable = false)
    private String implantLocation;

    @Temporal(TemporalType.DATE)
    @Column(name = "PLACEMENT_DATE")
    private Date placementDate;

    @Column(name = "SYSTEM_USED", length = 20, nullable = false)
    private String systemUsed;

}
