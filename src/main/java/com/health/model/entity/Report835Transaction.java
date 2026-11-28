package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Stores each transaction entry from an 835 (Remittance Advice) report file.
 * One row per transaction element inside the "transactions" array returned by
 * GET /medicalnetwork/reports/v2/{filename}/835.
 */
@Entity
@Table(name = "REPORT_835_TRANSACTION")
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = true)
public class Report835Transaction extends Auditable {

    @Id
    @Column(name = "REPORT_835_TRANSACTION_ID", length = 20, nullable = false)
    private String transactionId;

    /** FK to CLEARINGHOUSE_REPORT.REPORT_ID */
    @Column(name = "REPORT_ID", length = 50)
    private String reportId;

    @Column(name = "REPORT_NAME", length = 100)
    private String reportName;

    @Column(name = "CONTROL_NUMBER", length = 50)
    private String controlNumber;

    /** productionDate – e.g. "20200422" */
    @Column(name = "PRODUCTION_DATE", length = 20)
    private String productionDate;

    @Column(name = "RECEIVER_IDENTIFIER", length = 50)
    private String receiverIdentifier;

    /** paymentAndRemitReassociationDetails.checkOrEFTTraceNumber */
    @Column(name = "CHECK_OR_EFT_TRACE_NUMBER", length = 100)
    private String checkOrEFTTraceNumber;

    /** financialInformation.totalActualProviderPaymentAmount */
    @Column(name = "TOTAL_PAYMENT_AMOUNT", length = 30)
    private String totalPaymentAmount;

    /** financialInformation.checkIssueOrEFTEffectiveDate */
    @Column(name = "CHECK_ISSUE_OR_EFT_EFFECTIVE_DATE", length = 20)
    private String checkIssueOrEFTEffectiveDate;

    /** payer.name */
    @Column(name = "PAYER_NAME", length = 200)
    private String payerName;

    /** payee.npi */
    @Column(name = "PAYEE_NPI", length = 20)
    private String payeeNpi;

    /** payee.name */
    @Column(name = "PAYEE_NAME", length = 200)
    private String payeeName;

    /** Full transaction JSON (one element of the "transactions" array) */
    @Column(name = "FULL_RESPONSE_JSON", columnDefinition = "LONGTEXT")
    private String responseJson;

    @Column(name = "SENDER_ID", length = 100)
    private String senderId;

    @Column(name = "APPLICATION_MODE", length = 50)
    private String applicationMode;
}
