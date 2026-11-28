package com.health.model.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "CLAIM_STATUS_HISTORY")
@EntityListeners(AuditingEntityListener.class)
@Data
public class ClaimStatusHistory extends Auditable {

    @Id
    @Column(name = "CLAIM_STATUS_HISTORY_ID")
    private String claimStatusHistoryId;

    @Column(name = "CONTROL_NUMBER", nullable = false)
    private String controlNumber;

    @Column(name = "TRADING_PARTNER_CLAIM_NUMBER", nullable = false)
    private String tradingPartnerClaimNumber;

    @Column(name = "STATUS_CATEGORY_CODE")
    private String statusCategoryCode;

    @Column(name = "STATUS_CODE")
    private String statusCode;
    
    @Column(name = "STATUS_CODE_VALUE")
    private String statusCodeValue;

    @Column(name = "EFFECTIVE_DATE")
    private LocalDate effectiveDate;

    @Column(name = "CLAIM_SERVICE_DATE")
    private LocalDate claimServiceDate;

    @Column(name = "SUBMITTED_AMOUNT")
    private BigDecimal submittedAmount;

    @Column(name = "AMOUNT_PAID")
    private BigDecimal amountPaid;

    @Column(name = "TRACKING_NUMBER")
    private String trackingNumber;

    @Column(name = "CLAIM_ID")
    private String claimId;

    @Column(name = "PATIENT_PARTY_ID")
    private String patientPartyId;

    @Column(name = "TRADING_PARTNER_SERVICE_ID")
    private String tradingPartnerServiceId;

    @Column(name = "CLAIM_STATUS_JSON", columnDefinition = "TEXT")
    private String claimStatusJson;

    @Column(name = "FULL_RESPONSE_JSON", columnDefinition = "TEXT")
    private String fullResponseJson;
}
