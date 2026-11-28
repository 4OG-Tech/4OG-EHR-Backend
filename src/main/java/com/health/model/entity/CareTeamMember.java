package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Entity class representing a Care Team Member in the system.
 * This entity extends Auditable to inherit auditing fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "CARE_TEAM_MEMBER")
public class CareTeamMember extends Auditable {

    @Id
    @Column(name = "CARE_TEAM_MEMBER_ID", length = 20, nullable = false)
    private String careTeamMemberId;
    
    @Column(name = "PATIENT_PARTY_ID", length = 20)
    private String patientPartyId;
    
    @Column(name = "CARE_TEAM_MEMBER_PARTY_ID", length = 20)
    private String careTeamMemberPartyId;
    
    @ManyToOne
    @JoinColumn(name = "PATIENT_PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Party patientParty;
}
