package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.sql.Timestamp;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@Table(name = "MESSAGE")
@EqualsAndHashCode(callSuper = true)
public class Message extends Auditable {

    @Id
    @Column(name = "MESSAGE_ID", length = 20, nullable = false)
    private String messageId;

    @Column(name = "SUBJECT", length = 255)
    private String subject;

    @Column(name = "DESCRIPTION", columnDefinition = "LONGTEXT")
    private String description;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID_FROM", referencedColumnName = "PARTY_ID")
    private Party partyFrom;  // Foreign key reference to PARTY table

    @Column(name = "ROLE_TYPE_ID_FROM", length = 20)
    private String roleTypeIdFrom;

    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    @Column(name = "IS_DELETED_MESSAGE", length = 1)
    private String isDeletedMessage;

    @Column(name = "REQUEST_STATUS", length = 35)
    private String requestStatus;

    @Column(name = "PRESCRIPTION_ID", length = 10)
    private String prescriptionId;

    @Column(name = "CHANGE_REQ_ID", length = 5)
    private String changeReqId;

    @Column(name = "DELEGATE", length = 100)
    private String delegate;

    @Column(name = "OLD_PARTY_ID", length = 20)
    private String oldPartyId;

    @Column(name = "IMPORT_VISIT_ID", length = 20)
    private String importVisitId;

    @Column(name = "IMPORT_STATUS", length = 20)
    private String importStatus;
}
