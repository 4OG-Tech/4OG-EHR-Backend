package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "RCM_ENROLLMENT_USERS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class RcmEnrollmentUser extends Auditable {

    @Id
    @Column(name = "ENROLLMENT_USER_SEQ_ID", length = 20, nullable = false)
    private String enrollmentUserSeqId;

    @Column(name = "PARTY_ID_FROM", length = 10)
    private String partyIdFrom;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "STATUS_ID", length = 50)
    private String statusId;

    @Column(name = "BILLER_ID", length = 50)
    private String billerId;

    @Column(name = "SUBMITTER_ID", length = 50)
    private String submitterId;
    
}
