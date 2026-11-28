package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.sql.Timestamp;

/**
 * Represents the HealthCareLabTestOrder entity, which maps to the "health_care_lab_test_order" table.
 * This entity stores information related to laboratory test orders within a healthcare visit.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_LAB_TEST_ORDER")
@EqualsAndHashCode(callSuper = true)
public class HealthCareLabTestOrder extends Auditable {

    /**
     * Primary key for the health_care_lab_test_order table.
     * Represents the unique identifier for each laboratory test order.
     */
    @Id
    @Column(name = "HEALTH_CARE_LAB_TEST_ORDER_ID")
    private String healthCareLabTestOrderId;

    /**
     * Many-to-one relationship with the HealthCareVisit entity.
     * Maps the healthCareVisitId to the HEALTH_CARE_VISIT_ID column in the HealthCareVisit table.
     */
 
    
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit; // This is the entity reference

    @Column(name = "HEALTH_CARE_VISIT_ID", insertable = true, updatable = true)
    private String healthCareVisitId; // This is just the ID for easier lookup or joining in some cases


    /**
     * The date from which the test order is valid.
     */
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;

    /**
     * Status of the laboratory test order (e.g., pending, completed).
     */
    @Column(name = "STATUS", length = 255)
    private String status;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullname;

}