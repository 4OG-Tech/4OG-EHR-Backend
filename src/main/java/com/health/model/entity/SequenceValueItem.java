package com.health.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "SEQUENCE_VALUE_ITEM")
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class SequenceValueItem extends Auditable{

    @Id
    @Column(name = "SEQ_NAME", nullable = false, length = 60)
    private String seqName;

    @Column(name = "SEQ_ID", precision = 20, scale = 0)
    private Long seqId;

}
