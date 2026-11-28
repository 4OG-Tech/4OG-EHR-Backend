package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Represents the CalendarEvent entity, mapping to the "calendar_event" table in the database.
 * This entity handles calendar event details such as participants, conference details, timings, and references to a healthcare calendar.
 */
@Entity
@Table(name = "CALENDAR_EVENT")
@Data // Lombok annotation to generate getters, setters, and other utility methods
public class CalendarEvent {

    /**
     * Primary key for the "calendar_event" table.
     * Represents the unique identifier for each event.
     */
    @Id
    @Column(name = "EVENT_ID", length = 50, nullable = false)
    private String eventId;

    /**
     * Identifier of the party initiating the event.
     * Refers to a participant in the event (e.g., organizer).
     */
    @Column(name = "PARTY_ID_FROM", length = 20)
    private String partyIdFrom;

    /**
     * Identifier of the party receiving the event invitation.
     * Refers to a participant in the event (e.g., invitee).
     */
    @Column(name = "PARTY_ID_TO", length = 20)
    private String partyIdTo;

    /**
     * Conference identifier associated with the event.
     * Useful for linking the event to a specific virtual or physical meeting.
     */
    @Column(name = "CONFERENCE_ID", length = 50)
    private String conferenceId;

    /**
     * Request identifier associated with the event.
     * Useful for tracking event-related requests.
     */
    @Column(name = "REQUEST_ID", length = 50)
    private String requestId;

    /**
     * Link for the virtual meeting platform (e.g., Google Hangouts, Zoom).
     * Stored as a large text field to handle long URLs.
     */
    @Column(name = "HANGOUT_LINK", columnDefinition = "TEXT")
    private String hangoutLink;

    /**
     * Start time of the calendar event.
     * Stored as a LocalDateTime object.
     */
    @Column(name = "START_TIME")
    private LocalDateTime startTime;

    /**
     * End time of the calendar event.
     * Stored as a LocalDateTime object.
     */
    @Column(name = "END_TIME")
    private LocalDateTime endTime;

    /**
     * Additional time-related information about the event.
     * Stored as a string with a maximum length of 100 characters.
     */
    @Column(name = "TIME", length = 100)
    private String time;

    /**
     * Many-to-one relationship with the HealthCareCalendar entity.
     * Maps the "CALENDAR_ID" in this table to the "CALENDAR_ID" in the HealthCareCalendar table.
     * This relationship is non-insertable and non-updatable from this side.
     */
    @ManyToOne
    @JoinColumn(
        name = "CALENDAR_ID",
        referencedColumnName = "CALENDAR_ID"
    )
    private HealthCareCalendar healthCareCalendar;
}