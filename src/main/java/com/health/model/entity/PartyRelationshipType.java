package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_RELATIONSHIP_TYPE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartyRelationshipType extends Auditable {

    @Id
    @Column(name = "PARTY_RELATIONSHIP_TYPE_ID", length = 20, nullable = false)
    private String partyRelationshipTypeId;

    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "PARTY_RELATIONSHIP_TYPE_ID")
    private PartyRelationshipType parentType; // Self-referencing Foreign Key

    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;

    @Column(name = "PARTY_RELATIONSHIP_NAME", length = 100)
    private String partyRelationshipName;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    @ManyToOne
    @JoinColumn(name = "ROLE_TYPE_ID_VALID_FROM", referencedColumnName = "ROLE_TYPE_ID")
    private RoleType roleTypeValidFrom; // Foreign Key to ROLE_TYPE

    @ManyToOne
    @JoinColumn(name = "ROLE_TYPE_ID_VALID_TO", referencedColumnName = "ROLE_TYPE_ID")
    private RoleType roleTypeValidTo; // Foreign Key to ROLE_TYPE
    
}

