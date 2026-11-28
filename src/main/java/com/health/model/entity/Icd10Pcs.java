package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "ICD10_PCS")
@Data
public class Icd10Pcs extends Auditable {

    // ICD-10 PCS number (not primary key)
    @Column(name = "ICD10_PCS_NO", length = 20)
    private String icd10PcsNo;

    // ICD-10 PCS ID (not primary key)
    @Id
    @Column(name = "ICD10_PCS_ID", length = 20)
    private String icd10PcsId;

    // Header flag
    @Column(name = "HEADER", length = 1)
    private String header;

    // Short description
    @Column(name = "SHORT_DESCRIPTION", length = 255)
    private String shortDescription;

    // Long description
    @Column(name = "LONG_DESCRIPTION", length = 255)
    private String longDescription;

   
}

