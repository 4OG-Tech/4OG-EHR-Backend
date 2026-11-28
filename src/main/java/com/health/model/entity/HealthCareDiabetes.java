package com.health.model.entity;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entity class representing the health_care_diabetes table.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "HEALTH_CARE_DIABETES")
@Data
public class HealthCareDiabetes extends Auditable{

    @Id
    @Column(name = "HEALTH_CARE_DIABETES_ID", length = 20, nullable = false)
    private String healthCareDiabetesId; // Primary key

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20)
    private String healthCareVisitId; // Associated healthcare visit ID

    @Column(name = "PARTY_ID", length = 20)
    private String partyId; // Associated patient ID

    @Column(name = "DOCTOR_PARTY_ID", length = 20)
    private String doctorPartyId; // Associated doctor ID

    @Column(name = "DIABETESTYPE", length = 20)
    private String diabetesType; // Type of diabetes (e.g., Type 1, Type 2)

    @Column(name = "FASTING_GLUCOSE", length = 20)
    private String fastingGlucose; // Fasting glucose level

    @Column(name = "POST_PRANDIAL_GLUCOSE", length = 20)
    private String postPrandialGlucose; // Post-prandial glucose level

    @Column(name = "FASTING_UNIT", length = 10)
    private String fastingUnit; // Unit for fasting glucose level

    @Column(name = "HBA1C_RESULT", length = 20)
    private String hba1cResult; // HbA1c result

    @Column(name = "DIABETES_SYMPTOMS", length = 500)
    private String diabetesSymptoms; // Diabetes-related symptoms

    @Column(name = "PULSESTRENGTHTYPE", length = 20)
    private String pulseStrengthType; // Pulse strength type

    @Column(name = "EDEMA_STATUS", length = 20)
    private String edemaStatus; // Edema status

    @Column(name = "HEART_SOUNDS_STATUS", length = 20)
    private String heartSoundsStatus; // Heart sounds status

    @Column(name = "RETINOPATHYTYPE", length = 20)
    private String retinopathyType; // Retinopathy type

    @Column(name = "FUNDUS_EXAMINATION", length = 20)
    private String fundusExamination; // Fundus examination result

    @Column(name = "LDL", length = 20)
    private String ldl; // Low-density lipoprotein level

    @Column(name = "HDL", length = 20)
    private String hdl; // High-density lipoprotein level

    @Column(name = "TRIGLYCERIDES", length = 20)
    private String triglycerides; // Triglycerides level

    @Column(name = "TOTAL_CHOLESTROL", length = 20)
    private String totalCholestrol; // Total cholesterol level

    @Column(name = "SERUM_CREATININE", length = 20)
    private String serumCreatinine; // Serum creatinine level

    @Column(name = "EGFR", length = 20)
    private String egfr; // Estimated glomerular filtration rate

    @Column(name = "RENAL_TEST_UNIT", length = 10)
    private String renalTestUnit; // Unit of renal test values

    @Column(name = "UACR", length = 20)
    private String uacr; // Urinary albumin-to-creatinine ratio

    @Column(name = "BUN", length = 20)
    private String bun; // Blood urea nitrogen level

    @Column(name = "CYSTATIN", length = 20)
    private String cystatin; // Cystatin C level

    @Column(name = "SODIUM", length = 20)
    private String sodium; // Sodium level

    @Column(name = "POTASSIUM", length = 20)
    private String potassium; // Potassium level

    @Column(name = "ABDOMINAL_EXAM_STATUS", length = 20)
    private String abdominalExamStatus; // Abdominal exam status

    @Column(name = "DIABETICNEPHROPATHY", length = 20)
    private String diabeticNephropathy; // Diabetic nephropathy status

    @Column(name = "REFLEXESTYPE", length = 20)
    private String reflexesType; // Reflexes type

    @Column(name = "SENSORYLOSSTYPE", length = 20)
    private String sensoryLossType; // Sensory loss type

    @Column(name = "ASPARTATE_AMINOTRANSFERASE", length = 20)
    private String aspartateAminotransferase; // Aspartate aminotransferase level

    @Column(name = "ALANINE_AMINOTRANSFERASE", length = 20)
    private String alanineAminotransferase; // Alanine aminotransferase level

    @Column(name = "THYROIDTSH", length = 20)
    private String thyroidTsh; // Thyroid stimulating hormone level

    @Column(name = "THYROIDT3", length = 20)
    private String thyroidT3; // Triiodothyronine (T3) level

    @Column(name = "THYROIDT4", length = 20)
    private String thyroidT4; // Thyroxine (T4) level
    
    @Column(name = "DURATION", length = 10)
    private String duration; // Duration of diabetes
    
    @Column(name = "DURATION_UNIT", length = 10)
    private String durationUnit; // Duration unit for diabetes
    
    @Column(name = "FOOT_ULCERS", length = 20)
    private String footUlcers; // foot ulcers or problems
}
