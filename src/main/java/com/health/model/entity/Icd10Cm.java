package com.health.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "ICD10_CM")
@Data
@EqualsAndHashCode(callSuper = true)
public class Icd10Cm extends Auditable {

    /** ICD-10-CM number. */
    @Column(name = "ICD10_CM_NO", length = 20)
    private String icd10CmNo;

    /** ICD-10-CM unique identifier. */
    @Id
    @Column(name = "ICD10_CM_ID", length = 20)
    private String icd10CmId;

    /** Indicates if this is a header entry (Y/N). */
    @Column(name = "HEADER", length = 1)
    private String header;

    /** Short description of the ICD-10-CM code. */
    @Column(name = "SHORT_DESCRIPTION", length = 355)
    private String shortDescription;

    /** Long description of the ICD-10-CM code. */
    @Column(name = "LONG_DESCRIPTION", length = 400)
    private String longDescription;

}

