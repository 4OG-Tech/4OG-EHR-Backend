package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

/**
 * Entity class representing the HEALTH_CARE_EPISODE table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_EPISODE")
@Data // Lombok annotation to generate getters, setters, equals, hashCode, and toString
public class HealthCareEpisode extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_EPISODE_ID", length = 20, nullable = false)
    private String healthCareEpisodeId; // Primary key

    @Column(name = "HEADER", length = 20)
    private String header; // Episode header

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    @Column(name = "DESCRIPTION", length = 255)
    private String description; // Description of the healthcare episode

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "FROM_DATE")
    private Date fromDate; // Start date of the episode

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "THRU_DATE")
    private Date thruDate; // End date of the episode
}

