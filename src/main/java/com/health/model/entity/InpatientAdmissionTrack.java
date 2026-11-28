package com.health.model.entity;

import java.util.Date;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entity class representing the tracking of inpatient admissions.
 */
@Data
@Entity
@Table(name = "INPATIENT_ADMISSION_TRACK")
public class InpatientAdmissionTrack {

    /**
     * Unique identifier for the track record.
     */
    @Id
    @Column(name = "TRACK_ID", length = 20, nullable = false)
    private String trackId;

    /**
     * The associated inpatient admission.
     */
    @ManyToOne
    @JoinColumn(name = "ADMISSION_ID", nullable = false)
    private InpatientAdmission inpatientAdmission;	

    /**
     * The associated healthcare visit.
     */
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    /**
     * Room number associated with the admission track.
     */
    @Column(name = "ROOM_NO", length = 10, nullable = false)
    private String roomNo;

    /**
     * Bed number associated with the admission track.
     */
    @Column(name = "BED_NO", length = 10, nullable = false)
    private String bedNo;

    /**
     * Timestamp when the track record was last updated.
     */
    @Column(name = "UPDATED_TIMESTAMP", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedTimestamp;

    /**
     * Timestamp when the track record was created.
     */
    @Column(name = "CREATED_TIMESTAMP", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdTimestamp;
}