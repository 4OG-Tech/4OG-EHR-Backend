package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents the PartyContactMech entity, mapping to the "party_contact_mech" table.
 * This entity establishes a relationship between parties and their contact mechanisms,
 * along with role and other metadata.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_CONTACT_MECH")
@EqualsAndHashCode(callSuper = true)
public class PartyContactMech extends Auditable {

    /**
     * Composite key for the PartyContactMech entity.
     */
    @EmbeddedId
    private PartyContactMechIdCK id;

    /**
     * Date until which the contact mechanism is valid.
     */
    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;

    /**
     * Indicates if solicitation is allowed.
     * Expected values: "Y" (Yes) or "N" (No).
     */
    @Column(name = "ALLOW_SOLICITATION", length = 1)
    private String allowSolicitation;

    /**
     * Contact mechanism extension details.
     */
    @Column(name = "EXTENSION", length = 255)
    private String extension;

    /**
     * Indicates if the contact mechanism is verified.
     * Expected values: "Y" (Yes) or "N" (No).
     */
    @Column(name = "VERIFIED", length = 1)
    private String verified;

    /**
     * Comments or notes associated with the contact mechanism.
     */
    @Column(name = "COMMENTS", length = 255)
    private String comments;

    /**
     * Number of years associated with this contact mechanism.
     */
    @Column(name = "YEARS_WITH_CONTACT_MECH", precision = 20, scale = 0)
    private BigDecimal yearsWithContactMech;

    /**
     * Number of months associated with this contact mechanism.
     */
    @Column(name = "MONTHS_WITH_CONTACT_MECH", precision = 20, scale = 0)
    private BigDecimal monthsWithContactMech;

    /**
     * Many-to-one relationship linking to the Party entity.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PARTY_ID", insertable = false, updatable = false)
    private Party party;

    /**
     * Many-to-one relationship linking to the ContactMech entity.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CONTACT_MECH_ID", insertable = false, updatable = false)
    private ContactMech contactMech;

    /**
     * Many-to-one relationship linking to the RoleType entity.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ROLE_TYPE_ID", insertable = false, updatable = false)
    private RoleType roleType;
    
    /**
     * Many-to-one relationship linking to the PartyRole entity.
     * This enforces the constraint (`PARTY_ID`, `ROLE_TYPE_ID`) -> `party_role(PARTY_ID, ROLE_TYPE_ID)`.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false),
        @JoinColumn(name = "ROLE_TYPE_ID", referencedColumnName = "ROLE_TYPE_ID", insertable = false, updatable = false)
    })
    private PartyRole partyRole;
}