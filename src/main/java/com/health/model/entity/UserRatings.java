package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USER_RATINGS")
@EqualsAndHashCode(callSuper = true)
public class UserRatings extends Auditable{

    @Id
    @Column(name = "RATING_ID", nullable = false, length = 20)
    private String ratingId;

    @Column(name = "USER_RATING")
    private Integer userRating;

    @Column(name = "TIME_STAMP")
    private LocalDateTime timeStamp;

    @Column(name = "APPLICATION", length = 20)
    private String application;

    @Column(name = "USER_LOGIN_ID", length = 250)
    private String userLoginId;

    @Lob
    @Column(name = "USER_FEEDBACK")
    private String userFeedback;

    @Column(name = "USER_LIKED", length = 500)
    private String userLiked;

    @Column(name = "USER_TYPE", length = 10)
    private String userType;

    @Column(name = "PARTY_ID", length = 20)
    private String partyId;

    @Column(name = "VERSION_NUMBER", length = 45)
    private String versionNumber;

    @Column(name = "DATA_FROM", length = 30)
    private String dataFrom;

}

