package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the ReportEmail entity, which maps to the "REPORT_EMAIL" table in the database.
 * This entity stores information about emails sent for reports, including sender details.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "REPORT_EMAIL")
@EqualsAndHashCode(callSuper = true)
public class ReportEmail extends Auditable {

    /**
     * The party ID of the recipient.
     * This is a foreign key that links to the "party" table.
     */
    @Id
    @Column(name = "PARTY_ID", nullable = false, length = 20)
    private String partyId;

    /**
     * The party ID of the person who reported or generated the email.
     * This is stored as a regular column since there is no explicit foreign key.
     */
    @Column(name = "REPORT_BY", length = 20)
    private String reportBy;

    /**
     * Stores information about the email that was sent.
     */
    @Column(name = "MAIL_SENT", length = 255)
    private String mailSent;
}
