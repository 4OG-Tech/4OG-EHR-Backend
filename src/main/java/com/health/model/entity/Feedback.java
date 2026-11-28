package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity class representing the "feedback" table in the database.
 * Maps each column to a corresponding field in the class.
 */

@Data
@EqualsAndHashCode(callSuper = true) 
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "FEEDBACK")
public class Feedback extends Auditable {

    /** Primary key for the feedback entity */
    @Id
    @Column(name = "FEEDBACK_ID", length = 20, nullable = false)
    private String feedbackId;

    /** Application name related to the feedback */
    @Column(name = "APPLICATION", length = 60)
    private String application;

    /** Header or subject of the feedback */
    @Column(name = "HEADER", columnDefinition = "LONGTEXT")
    private String header;

    /** Detailed feedback content */
    @Column(name = "FEEDBACK", columnDefinition = "LONGTEXT")
    private String customerFeedback;

    /** Name of the person giving feedback */
    @Column(name = "NAME", length = 100)
    private String name;

    /** Email address of the feedback provider */
    @Column(name = "EMAIL", length = 250)
    private String email;

    /** Country code of the feedback provider */
    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode;

    /** Contact number of the feedback provider */
    @Column(name = "CONTACT_NUMBER", length = 50)
    private String contactNumber;

    /** Type/category of feedback */
    @Column(name = "TYPE", length = 50)
    private String type;

}
