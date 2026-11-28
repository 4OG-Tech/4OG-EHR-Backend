package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.sql.Timestamp;

/**
 * Entity class representing a Health Care Symptom in the system.
 * This entity extends Auditable to inherit auditing fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_SYMPTOM")
public class HealthCareSymptom extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_SYMPTOM_ID", length = 20, nullable = false)
    private String healthCareSymptomId;
    
    @Column(name = "ICD10_CM_ID", length = 20)
    private String icd10CmId;
    
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;
    
    @Column(name = "HEALTH_CARE_EPISODE_ID", length = 20)
    private String healthCareEpisodeId;
    
    @Column(name = "DESCRIPTION", length = 3000)
    private String description;
    
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;
    
    @Column(name = "THRU_DATE")
    private Timestamp thruDate;
    
    @Column(name = "DURATION_DAYS", length = 10)
    private String durationDays;
    
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_EPISODE_ID", referencedColumnName = "HEALTH_CARE_EPISODE_ID", insertable = false, updatable = false)
    private HealthCareEpisode healthCareEpisode;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID")
    private Patient patient;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
}
