package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_VISIT_REASON")
@Data
public class HealthCareVisitReason extends Auditable {
    
    // Unique identifier for the health care visit reason
    @Id
    @Column(name = "HEALTH_CARE_VISIT_REASON_ID", length = 20, nullable = false)
    private String id;
    
    // The visit linked to this reason
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID")
    private HealthCareVisit visit;
    
    // The diagnosis linked to this visit reason
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_DIAGNOSIS_ID", referencedColumnName = "HEALTH_CARE_DIAGNOSIS_ID")
    private HealthCareDiagnosis diagnosis;
    
    // The episode linked to this visit reason
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_EPISODE_ID", referencedColumnName = "HEALTH_CARE_EPISODE_ID")
    private HealthCareEpisode episode;
    
    // The symptom associated with the visit reason
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_SYMPTOM_ID", referencedColumnName = "HEALTH_CARE_SYMPTOM_ID")
    private HealthCareSymptom symptom;
    
    // The goal linked to this visit reason
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_GOAL_ID", referencedColumnName = "HEALTH_CARE_GOAL_ID")
    private HealthCareGoals goal;
    
    // The medical device linked to this visit reason
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_DEVICE_ID", referencedColumnName = "HEALTH_CARE_DEVICE_ID")
    private HealthCareImplantableDevices device;
    
    // Detailed description of the visit reason
    @Column(name = "DESCRIPTION", length = 5120)
    private String description;
    
    @Column(name = "HISTORY_OF_PRESENT_ILLNESS", length = 3000)
    private String historyOfPresentIllness;
    
    // Flag indicating if the reason is related to an appointment
    @Column(name = "APPOINTMENT_FLAG", length = 1)
    private String appointmentFlag;
    
    // Triage category
    @Column(name = "TRIAGE", length = 255)
    private String triage;
    
    // Description of the triage category
    @Column(name = "TRIAGE_DESC", length = 255)
    private String triageDesc;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}

