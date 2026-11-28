package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HOSPITAL_TEST_CODE")
@Data
public class HospitalTestCode extends Auditable{

    // Unique identifier for the test code
    @Id
    @Column(name = "TEST_CODE_ID", length = 20, nullable = false, unique = true)
    private String testCodeId;

    // Associated product (if applicable)
    @ManyToOne
    @JoinColumn(name = "PRODUCT_ID", referencedColumnName = "PRODUCT_ID")
    private Product product;

    // ID of the hospital performing the test
    @Column(name = "HOSPITAL_PARTY_ID")
    private String hospitalCodeId;
    
    @ManyToOne
    @JoinColumn(name = "HOSPITAL_PARTY_ID", referencedColumnName = "PARTY_ID", nullable = false,insertable = false,updatable = false)
    private Party hospital;

    // Test code value
    @Column(name = "TEST_CODE", length = 20, nullable = false)
    private String testCode;

    // Result of the test
    @Column(name = "RESULT", length = 255)
    private String result;

    // Unit of the result measurement
    @Column(name = "RESULT_UNIT", length = 20)
    private String resultUnit;

    // Reference range for the test
    @Column(name = "REFERENCE_RANGE", length = 255)
    private String referenceRange;

   
}

