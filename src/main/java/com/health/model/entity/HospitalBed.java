package com.health.model.entity;

import java.util.Date;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entity class representing a hospital bed.
 */
@Data
@Entity
@Table(name = "HOSPITAL_BED")
public class HospitalBed {

    /**
     * Unique identifier for the bed.
     */
    @Id
    @Column(name = "BED_ID", length = 10, nullable = false)
    private String bedId;

    /**
     * Room to which the bed belongs.
     */
    @ManyToOne
    @JoinColumn(name = "ROOM_ID", nullable = false)
    private HospitalRoom hospitalRoom;

    /**
     * Bed number within the room.
     */
    @Column(name = "BED_NO", length = 10, nullable = false)
    private String bedNo;

    /**
     * Current status of the bed (AVAILABLE, OCCUPIED).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "BED_STATUS")
    private BedStatus bedStatus;

    /**
     * The patient occupying the bed, if any.
     */
    @ManyToOne
    @JoinColumn(name = "OCCUPIED_BY")
    private Patient occupiedBy;

    /**
     * Timestamp when the bed entry was created.
     */
    @Column(name = "CREATED_TIMESTAMP", nullable = true, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdTimestamp;

    /**
     * Timestamp when the bed entry was last updated.
     */
    @Column(name = "UPDATED_TIMESTAMP", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedTimestamp;

    /**
     * Enum representing the bed status.
     */
    public enum BedStatus {
        AVAILABLE, OCCUPIED
    }
}