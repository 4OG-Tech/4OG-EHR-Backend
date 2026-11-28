package com.health.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.health.util.UtcTimestampStringConverter;


/**
 * Represents the HealthCareCalendar entity, mapping to the "health_care_calendar" table.
 * It tracks healthcare appointments, visits, and related scheduling information.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_CALENDAR")
@EqualsAndHashCode(callSuper = true)
public class HealthCareCalendar extends Auditable {

    @Id
    @Column(name = "CALENDAR_ID", nullable = false, length = 20)
    private String calendarId;
    
    /**
     * Token number for the appointment.
     */
    @Column(name = "TOKEN_NUMBER", length = 20)
    private String tokenNumber;

    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    @Column(name = "DATE")
    private LocalDate date;

    @Column(name = "FACILITY_ID", length = 20)
    private String facilityId;

    @Column(name = "PARTY_ID_TO", length = 20)
    private String partyIdTo;

    @Column(name = "FROM_DATE")
    private LocalDateTime fromDate;

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;

    @Column(name = "IS_REQUEST", length = 2)
    private String isRequest;

    @Column(name = "DESCRIPTION", length = 3500)
    private String description;
    
    /**
     * Queue status of the appointment.
     */
    @Column(name = "QUEUE_STATUS", length = 50)
    private String queueStatus; // Added missing column

    @Column(name = "HAS_TABLE", length = 2)
    private String hasTable;

    @Column(name = "IS_MAIL", precision = 20, scale = 0)
    private BigDecimal isMail;

    @Column(name = "TRIAGE", length = 255)
    private String appointmentType;

    @Column(name = "TRIAGE_DESC", length = 255)
    private String appointmentDesc;

    @Column(name = "VISIT_TYPE", length = 50)
    private String visitType;

    @Column(name = "REMINDER_SENT_1", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean reminderSent1;

    @Column(name = "REMINDER_SENT_2", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean reminderSent2;

    @Column(name = "REMINDER_SENT_6", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean reminderSent6;

    @Column(name = "REMINDER_SENT_12", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean reminderSent12;

    @Column(name = "REMINDER_SENT_24", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean reminderSent24;

    @Column(name = "REMINDER_SENT_48", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean reminderSent48;

    @Convert(converter = UtcTimestampStringConverter.class)
    @Column(name = "FROM_DATE_UTC_TIMESTAMP", length = 50)
    private LocalDateTime fromDateUtcTimestamp;

    @Column(name = "THRU_DATE_UTC_TIMESTAMP", length = 50)
    private String thruDateUtcTimestamp;

    @Column(name = "APPOINTMENT_TIMEZONE", length = 50)
    private String appointmentTimezone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false),
        @JoinColumn(name = "DATE", referencedColumnName = "DATE", insertable = false, updatable = false)
    })
    private DoctorDate doctorDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARTY_ID", insertable = false, updatable = false)
    private Party party;
}