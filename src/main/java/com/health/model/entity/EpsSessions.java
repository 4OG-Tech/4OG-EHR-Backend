package com.health.model.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.RequiredArgsConstructor;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "EPS_SESSIONS")
@Getter
@Setter
@RequiredArgsConstructor
public class EpsSessions extends Auditable {

    @Id
    @Column(name = "EPS_SESSION_ENTRY_ID", nullable = false, length = 20)
    private String epsSessionEntryId;

    @Column(name = "EPS_VISIT_ID", length = 20)
    private String epsVisitId;

    @Column(name = "EPS_SESSION_ID", length = 250)
    private String epsSessionId;

    @Column(name = "EPS_USER_PARTYID", length = 20)
    private String epsUserPartyId;

    @Column(name = "EPS_PATIENT_PARTYID", length = 20)
    private String epsPatientPartyId;

    @Column(name = "EPS_PERSON_ID", length = 100)
    private String epsPersonId;

    @Column(name = "EPS_LOG_STATUS", length = 20)
    private String epsLogStatus;

    @Column(name = "FROM_DATE")
    private Date fromDate;

    @Column(name = "THRU_DATE")
    private Date thruDate;

}

