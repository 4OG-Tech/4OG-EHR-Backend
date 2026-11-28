package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Entity class representing the HEALTH_CARE_DRUG table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DRUG")
@Data // Generates getters, setters, equals, hashCode, and toString
public class HealthCareDrug extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_DRUG_ID", length = 20, nullable = false)
    private String healthCareDrugId; // Primary key

    @Column(name = "HEALTH_CARE_DELIVERY_ID", length = 20)
    private String healthCareDeliveryId; // Foreign key referencing health care delivery

    @Column(name = "DRUG_NAME", length = 100)
    private String drugName; // Name of the drug

    @Column(name = "RXNORM", length = 30)
    private String rxNorm; // RxNorm identifier for drug standardization

    @Column(name = "STRENGTH", length = 3000)
    private String strength; // Strength of the drug

    @Column(name = "SIG_DIRECTIONS", length = 3000)
    private String sigDirections; // Prescription directions

    @Column(name = "DISP_QUANTITY", precision = 20, scale = 0)
    private BigDecimal dispQuantity; // Quantity to be dispensed

    @Column(name = "REFILLS", precision = 20, scale = 0)
    private BigDecimal refills; // Number of refills allowed

    @Column(name = "GENERIC_SUBSTITUTION", length = 5)
    private String genericSubstitution; // Indicates if a generic substitute is allowed

    @Column(name = "DAYS_SUPPLIED", length = 4)
    private String daysSupplied; // Number of days the drug should last

    @Column(name = "COMPANY", length = 3000)
    private String company; // Company manufacturing the drug

    @Column(name = "DRUG_CODE_ID", length = 20)
    private String drugCodeId; // Drug code identifier

    @Column(name = "DRUG_CODE", length = 20)
    private String drugCode; // Drug code

    @Column(name = "SHORT_DESCRIPTION", length = 3000)
    private String shortDescription; // Short description of the drug

    @Column(name = "NOTES", length = 3000)
    private String notes; // Additional notes

    @Column(name = "PENDING", length = 10)
    private String pending; // Pending status of the drug order

    @Column(name = "START_DATE", length = 30)
    private String startDate; // Start date of medication

    @Column(name = "END_DATE", length = 30)
    private String endDate; // End date of medication

    @Column(name = "PRICE", precision = 18, scale = 2)
    private BigDecimal price; // Price of the drug

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "THRU_DATE")
    private LocalDateTime thruDate; // Expiry date of medication

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATED_TIMESTAMP")
    private Date updatedTimestamp; // Last updated timestamp

    @Column(name = "USER_TYPE", length = 1)
    private String userType; // Type of user who prescribed the medication

    @Column(name = "USER_FULLNAME", length = 255)
    private String userFullName; // Full name of the user

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_DIAGNOSIS_ID", referencedColumnName = "HEALTH_CARE_DIAGNOSIS_ID", insertable = false, updatable = false)
    private transient HealthCareDiagnosis healthCareDiagnosis;
    
    @Column(name = "REFILLS_REMINDER_DATE_1")
    private LocalDate refillsReminderDate1;

    @Column(name = "REFILLS_REMINDER_DATE_2")
    private LocalDate refillsReminderDate2;

    @Column(name = "REFILLS_REMINDER_DATE_3")
    private LocalDate refillsReminderDate3;

    @Column(name = "REFILLS_REMINDER_DATE_4")
    private LocalDate refillsReminderDate4;

    @Column(name = "REFILLS_REMINDER_DATE_5")
    private LocalDate refillsReminderDate5;
}
