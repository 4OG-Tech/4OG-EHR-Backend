package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "CLAIMS_ERROR")
@Data
public class ClaimError {

    @Id
    @Column(name = "ERROR_ID", length = 50, nullable = false)
    private String errorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CLAIM_ID", insertable = false, updatable = false) 
    private ClaimHeader claimHeader;
    
    @Column(name = "CLAIM_ID", nullable = false)
    private String claimId;

    @Column(name = "CLAIM_HISTORY_ID", length = 50)
    private String claimsHistoryId;

    @Column(name = "ERROR_MESSAGE", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "ERROR_STATUS", length = 100)
    private String errorStatus;

    @Column(name = "ERROR_DESCRIPTION", columnDefinition = "TEXT")
    private String errorDescription;

    @Column(name = "VALIDATION_HISTORY_ID", length = 50)
    private String validationHistoryId;

    @Column(name = "ERROR_CODE", length = 50)
    private String errorCode;

    @Column(name = "ERROR_FIELD", length = 200)
    private String errorField;

    @Column(name = "ERROR_LOCATION", length = 200)
    private String errorLocation;

    @Column(name = "ERROR_SEVERITY", length = 50)
    private String errorSeverity;

    @Column(name = "SOURCE", length = 20)
    private String source;
}
