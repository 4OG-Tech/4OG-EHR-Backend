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
@Table(name = "STATUS_ITEM")
public class StatusItem extends Auditable{

    @Id
    @Column(name = "STATUS_ID", length = 20, nullable = false)
    private String statusId;

    @Column(name = "STATUS_TYPE_ID", length = 20)
    private String statusTypeId;

    @Column(name = "STATUS_CODE", length = 60)
    private String statusCode;

    @Column(name = "SEQUENCE_ID", length = 20)
    private String sequenceId;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "STATUS_TYPE_ID", referencedColumnName = "STATUS_TYPE_ID", insertable = false, updatable = false)
    private StatusType statusType; // Foreign key reference

}
