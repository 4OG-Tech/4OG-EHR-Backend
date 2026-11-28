package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "subscription_trial" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@Entity
@Table(name = "SUBSCRIPTION_TRIAL")
public class SubscriptionTrial {

    /** Primary key representing the feature */
    @Id
    @Column(name = "FEATURE", length = 20, nullable = false)
    private String feature;

    /** Trial duration in seconds */
    @Column(name = "TRIAL_IN_SECONDS", length = 20, nullable = false)
    private String trialInSeconds;
}
