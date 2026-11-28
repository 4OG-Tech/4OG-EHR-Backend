package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

/**
 * Entity class representing the PARTY_PROFILE_VISITED table.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_PROFILE_VISITED")
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class PartyProfileVisited extends Auditable{

    @EmbeddedId
    private PartyProfileVisitedIdCK id; // Composite key reference

    @Column(name = "TIMESTAMP")
    private Date timestamp; // Timestamp when the profile was visited

    // Define relationships with Party if needed
    @ManyToOne
    @JoinColumn(name = "VISITED_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party visitedParty; // Reference to Party entity (visited profile)

    @ManyToOne
    @JoinColumn(name = "VISITED_BY_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party visitedByParty; // Reference to Party entity (who visited the profile)
}
