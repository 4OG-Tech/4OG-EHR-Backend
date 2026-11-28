package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.sql.Timestamp;

@Entity
@Table(name = "LOGIN_TRACKER")
@Data
@RequiredArgsConstructor
public class LoginTracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LOGIN_TRACKER_ID")
    private Integer loginTrackerId;

    @Column(name = "PARTY_ID_FROM", nullable = false, length = 10)
    private String partyIdFrom;

    @Column(name = "PARTY_ID_TO", nullable = false, length = 10)
    private String partyIdTo;

    @Column(name = "LOGIN_DATE_TIME")
    private Timestamp loginDateTime;
}