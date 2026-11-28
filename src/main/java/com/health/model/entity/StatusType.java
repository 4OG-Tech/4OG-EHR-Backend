package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@RequiredArgsConstructor
@Table(name = "STATUS_TYPE")
public class StatusType extends Auditable{

    @Id
    @Column(name = "STATUS_TYPE_ID", length = 20, nullable = false)
    private String statusTypeId;

    @Column(name = "PARENT_TYPE_ID", length = 20)
    private String parentTypeId;

    @Column(name = "HAS_TABLE", length = 1)
    private String hasTable;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    // Self-referencing foreign key
    @ManyToOne
    @JoinColumn(name = "PARENT_TYPE_ID", referencedColumnName = "STATUS_TYPE_ID", insertable = false, updatable = false)
    private StatusType parentType;  // Self-referencing relationship
}

