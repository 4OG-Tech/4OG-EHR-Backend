package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.sql.Timestamp;

/**
 * Entity class representing health care delivery details.
 * This class stores information related to health care deliveries for patients.
 * 
 * It extends the Auditable class to inherit audit-related fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_DELIVERY")
public class HealthCareDelivery extends Auditable {
    
    @Id
    @Column(name = "HEALTH_CARE_DELIVERY_ID", length = 20, nullable = false)
    private String id;
    
    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId;
    
    @Column(name = "PARTY_ID", length = 20)
    private String patientId;
    
    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;
    
    @Column(name = "FROM_DATE")
    private Timestamp fromDate;
    
    @Column(name = "THRU_DATE")
    private Timestamp thruDate;
    
    @Column(name = "DELIVERY_NOTES", length = 21000)
    private String deliveryNotes;
    
    @Column(name = "PRIVATE_PRACTITIONER_NOTES", length = 255)
    private String privatePractitionerNotes;
    
    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_DRUG_ORDER_ID", referencedColumnName = "HEALTH_CARE_DRUG_ORDER_ID", foreignKey = @ForeignKey(name = "FK_HC_DRUG_ORDER"))
    private HealthCareDrugOrder healthCareDrugOrder;
    
    @Column(name = "USER_TYPE", length = 1)
    private String userType;
    
    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName;
    
    @Column(name = "ASSIGNE_ID", length = 50)
    private String assigneeId;
    
    @Column(name = "STATUS", length = 50)
    private String status;
    
    @Column(name = "UPDATED_TIMESTAMP")
    private Timestamp updatedTimestamp;
}
