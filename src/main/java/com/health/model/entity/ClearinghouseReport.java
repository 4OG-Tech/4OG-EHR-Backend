package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "CLEARINGHOUSE_REPORT")
@EntityListeners(AuditingEntityListener.class)
@Data
@EqualsAndHashCode(callSuper = true)
public class ClearinghouseReport extends Auditable {

    @Id
    @Column(name = "REPORT_ID", length = 50, nullable = false)
    private String reportId;

    @Column(name = "REPORT_NAME", length = 100, nullable = false, unique = true)
    private String reportName;

    /**
     * Two-letter code derived from the report file name prefix.
     * Clearinghouse: CF, UF, FX
     * Payer Response: CN, SF, X3, SD, R5
     */
    @Column(name = "REPORT_TYPE", length = 10)
    private String reportType;

    /**
     * High-level grouping: CLEARINGHOUSE or PAYER_RESPONSE
     */
    @Column(name = "REPORT_CATEGORY", length = 30)
    private String reportCategory;

    @Column(name = "SENDER_ID", length = 100)
    private String senderId;

    @Column(name = "APPLICATION_MODE", length = 50)
    private String applicationMode;
}
