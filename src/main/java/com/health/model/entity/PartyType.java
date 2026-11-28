package com.health.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_TYPE")
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class PartyType extends Auditable {

    @Id
    @Column(name = "PARTY_TYPE_ID", nullable = false, length = 20)
    private String partyTypeId;

    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "PARTY_TYPE_ID")
    private PartyType parentType;

    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

}

