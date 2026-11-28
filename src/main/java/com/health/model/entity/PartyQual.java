package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Entity class representing qualifications associated with a party.
 * This entity tracks details about a party's qualifications, including their status and verification details.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "PARTY_QUAL")
public class PartyQual extends Auditable {

    @Id
    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @Column(name = "PARTY_QUAL_TYPE_ID", length = 20, nullable = false)
    private String partyQualTypeId;

    @Column(name = "QUALIFICATION_DESC", length = 60)
    private String qualificationDesc;

    @Column(name = "TITLE", length = 60)
    private String title;

    @Column(name = "STATUS_ID", length = 20)
    private String statusId;

    @Column(name = "VERIF_STATUS_ID", length = 20)
    private String verifStatusId;

    @Column(name = "FROM_DATE", nullable = false)
    private Timestamp fromDate;

    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate;
}
