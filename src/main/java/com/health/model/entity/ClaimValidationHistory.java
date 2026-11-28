package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "CLAIM_HISTORY")
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = true)
public class ClaimValidationHistory extends Auditable {

    @Id
    @Column(name = "CLAIM_HISTORY_ID", length = 50, nullable = false)
    private String claimHistoryId;

    @Column(name = "CONTROL_NUMBER", length = 100)
    private String controlNumber;

    @Column(name = "TRADING_PARTNER_SERVICE_ID", length = 50)
    private String tradingPartnerServiceId;

    @Column(name = "CLAIM_REFERENCE", length = 100)
    private String claimReference;

    @Column(name = "VALIDATION_STATUS", length = 50)
    private String validationStatus;

    @Column(name = "ERROR_COUNT")
    private Integer errorCount;

    @Column(name = "WARNING_COUNT")
    private Integer warningCount;

    @Column(name = "PATIENT_PARTY_ID", length = 50)
    private String patientPartyId;

    @Column(name = "CLAIM_ID", length = 50)
    private String claimId;

    @Column(name = "REQUEST_JSON", columnDefinition = "TEXT")
    private String requestJson;

    @Column(name = "RESPONSE_JSON", columnDefinition = "TEXT")
    private String responseJson;

    @Column(name = "ERRORS_JSON", columnDefinition = "TEXT")
    private String errorsJson;

    @Column(name = "HTTP_STATUS_CODE")
    private Integer httpStatusCode;

    @Column(name = "OPTUM_STATUS", length = 50)
    private String optumStatus;
    
    @Column(name = "SOURCE", length = 20)
    private String source;
    
}
