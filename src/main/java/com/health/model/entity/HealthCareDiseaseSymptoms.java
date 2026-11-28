package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the HEALTH_CARE_DISEASE_SYMPTOMS table.
 */
@Entity
@Table(name = "HEALTH_CARE_DISEASE_SYMPTOMS")
@Data // Lombok annotation to generate getters, setters, equals, hashCode, and toString
public class HealthCareDiseaseSymptoms {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment primary key
    @Column(name = "SYMPTOMS_ID", nullable = false)
    private Integer symptomsId; // Primary key (Auto-generated)

    @Column(name = "SYMPTOMS_TYPE", length = 50)
    private String symptomsType; // Type of symptom (e.g., Respiratory, Neurological)

    @Column(name = "SYMPTOMS_DESCRIPTION", length = 300)
    private String symptomsDescription; // Detailed description of the symptom
}
