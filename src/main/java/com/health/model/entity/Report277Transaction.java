package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Stores each transaction entry from a 277 (Claim Status) report file.
 * One row per transaction element inside the "transactions" array returned by
 * GET /medicalnetwork/reports/v2/{filename}/277.
 */
@Entity
@Table(name = "REPORT_277_TRANSACTION")
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = true)
public class Report277Transaction extends Auditable {

    @Id
    @Column(name = "REPORT_277_TRANSACTION_ID", length = 20, nullable = false)
    private String transactionId;

    /** FK to CLEARINGHOUSE_REPORT.REPORT_ID */
    @Column(name = "REPORT_ID", length = 50)
    private String reportId;

    @Column(name = "REPORT_NAME", length = 100)
    private String reportName;

    @Column(name = "CONTROL_NUMBER", length = 50)
    private String controlNumber;

    @Column(name = "REFERENCE_IDENTIFICATION", length = 50)
    private String referenceIdentification;

    /** transactionSetCreationDate – e.g. "20200107" */
    @Column(name = "TRANSACTION_CREATION_DATE")
    private String creationDate;

    /** transactionSetCreationTime – e.g. "231952" */
    @Column(name = "TRANSACTION_CREATION_TIME", length = 20)
    private String creationTime;

    /** First payer's organizationName */
    @Column(name = "PAYER_ORGANIZATION_NAME", length = 200)
    private String payerOrganizationName;

    /** First payer's payerIdentification */
    @Column(name = "PAYER_IDENTIFICATION", length = 50)
    private String payerIdentification;

    /** Full transaction JSON (one element of the "transactions" array) */
    @Column(name = "FULL_RESPONSE_JSON", columnDefinition = "LONGTEXT")
    private String responseJson;

    @Column(name = "SENDER_ID", length = 100)
    private String senderId;

    @Column(name = "APPLICATION_MODE", length = 50)
    private String applicationMode;
}
