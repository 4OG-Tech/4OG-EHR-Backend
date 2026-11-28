package com.health.model.entity;

import java.util.Date;
import jakarta.persistence.*;
import lombok.Data;

/**
 * Entity class representing a hospital room.
 */
@Data
@Entity
@Table(name = "HOSPITAL_ROOM")
public class HospitalRoom {

    /**
     * Unique identifier for the room.
     */
    @Id
    @Column(name = "ROOM_ID", length = 10, nullable = false)
    private String roomId;

    /**
     * Room number.
     */
    @Column(name = "ROOM_NO", length = 10, nullable = false)
    private String roomNo;

    /**
     * Type of the room (e.g., PRIVATE_ROOM, ICU, etc.).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "ROOM_TYPE")
    private RoomType roomType;

    /**
     * The ward where the room is located.
     */
    @Column(name = "HOSPITAL_WARD", length = 20, nullable = false)
    private String hospitalWard;

    /**
     * Floor number where the room is located.
     */
    @Column(name = "FLOOR_NO", length = 5, nullable = false)
    private String floorNo;

    /**
     * Current status of the room (AVAILABLE, UNDER_MAINTENANCE, etc.).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "ROOM_STATUS")
    private RoomStatus roomStatus;

    /**
     * Total number of beds available in the room.
     */
    @Column(name = "TOTAL_BEDS", length = 10, nullable = false)
    private String totalBeds;

    /**
     * Price of the room.
     */
    @Column(name = "ROOM_PRICE", length = 10, nullable = false)
    private String roomPrice;

    /**
     * Associated party (e.g., hospital or entity that owns the room).
     */
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", nullable = false)
    private Party party;

    /**
     * Timestamp when the room entry was created.
     */
    @Column(name = "CREATED_TIMESTAMP", nullable = true, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdTimestamp;

    /**
     * Timestamp when the room entry was last updated.
     */
    @Column(name = "UPDATED_TIMESTAMP", nullable = true)
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedTimestamp;

    /**
     * Enum representing the room type.
     */
    public enum RoomType {
        PRIVATE_ROOM, GENERAL_WARD, SHARED_ROOM, ICU, NICU, MATERNITY_ROOM, ISOLATION_ROOM
    }

    /**
     * Enum representing the room status.
     */
    public enum RoomStatus {
        AVAILABLE, UNDER_MAINTENANCE
    }
}

