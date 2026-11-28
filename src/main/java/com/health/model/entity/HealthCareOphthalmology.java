package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "HEALTH_CARE_OPHTHALMOLOGY")
@EqualsAndHashCode(callSuper = true)
public class HealthCareOphthalmology extends Auditable {

    @Id
    @Column(name = "HEALTH_CARE_OPHTHALMOLOGY_ID", length = 20, nullable = false)
    private String healthCareOphthalmologyId;

    @Column(name = "HEALTH_CARE_VISIT_ID", length = 20, nullable = false)
    private String healthCareVisitId;

    @ManyToOne
    @JoinColumn(name = "HEALTH_CARE_VISIT_ID", referencedColumnName = "HEALTH_CARE_VISIT_ID", insertable = false, updatable = false)
    private HealthCareVisit healthCareVisit;

    @Column(name = "PARTY_ID", length = 20, nullable = false)
    private String partyId;

    @ManyToOne
    @JoinColumn(name = "PARTY_ID", referencedColumnName = "PARTY_ID", insertable = false, updatable = false)
    private Patient patient;

    @Column(name = "DOCTOR_PARTY_ID", length = 20, nullable = false)
    private String doctorPartyId;

    @Column(name = "ERROR_TYPE", length = 100)
    private String errorType;

    @Column(name = "VISION_CORRECTION_USED", length = 50)
    private String visionCorrectionUsed;

    @Column(name = "DURATION", length = 20)
    private String duration;

    @Column(name = "VISUAL_ACUITY", length = 20)
    private String visualAcuity;

    @Column(name = "EYE_CONDITIONS", length = 500)
    private String eyeConditions;

    @Column(name = "EYE_SURGERY_HISTORY", length = 300)
    private String eyeSurgeryHistory;

    @Column(name = "LAST_EYE_EXAMINATION_DATE", length = 20)
    private String lastEyeExaminationDate;

    @Column(name = "EYE_PRESSURE", length = 20)
    private String eyePressure;

    @Column(name = "PUPIL_EXAMINATION", length = 20)
    private String pupilExamination;

    @Column(name = "EXTRAOCULAR_MOVEMENTS", length = 20)
    private String extraocularMovements;

    // Visual Acuity OD/OS
    @Column(name = "UNAIDED_VISUAL_ACUITY_OD", length = 300)
    private String unaidedVisualAcuityOd;

    @Column(name = "UNAIDED_VISUAL_ACUITY_OS", length = 300)
    private String unaidedVisualAcuityOs;

    @Column(name = "NEAR_VISUAL_ACUITY_OD", length = 300)
    private String nearVisualAcuityOd;

    @Column(name = "NEAR_VISUAL_ACUITY_OS", length = 300)
    private String nearVisualAcuityOs;

    @Column(name = "AIDED_VISUAL_ACUITY_OD", length = 300)
    private String aidedVisualAcuityOd;

    @Column(name = "AIDED_VISUAL_ACUITY_OS", length = 300)
    private String aidedVisualAcuityOs;

    // Refractions
    @Column(name = "OBJECTIVE_REFRACTION_OD", length = 300)
    private String objectiveRefractionOd;

    @Column(name = "OBJECTIVE_REFRACTION_OS", length = 300)
    private String objectiveRefractionOs;

    @Column(name = "SUBJECTIVE_REFRACTION_OD", length = 300)
    private String subjectiveRefractionOd;

    @Column(name = "SUBJECTIVE_REFRACTION_OS", length = 300)
    private String subjectiveRefractionOs;

    // Eye parts (OD/OS)
    @Column(name = "ADNEXA_OD", length = 300)
    private String adnexaOd;

    @Column(name = "ADNEXA_OS", length = 300)
    private String adnexaOs;

    @Column(name = "GLOBE_OD", length = 300)
    private String globeOd;

    @Column(name = "GLOBE_OS", length = 300)
    private String globeOs;

    @Column(name = "EYELIDS_OD", length = 300)
    private String eyelidsOd;

    @Column(name = "EYELIDS_OS", length = 300)
    private String eyelidsOs;

    @Column(name = "CONJUNCTIVAL_OD", length = 300)
    private String conjunctivalOd;

    @Column(name = "CONJUNCTIVAL_OS", length = 300)
    private String conjunctivalOs;

    @Column(name = "SCLERA_OD", length = 300)
    private String scleraOd;

    @Column(name = "SCLERA_OS", length = 300)
    private String scleraOs;

    @Column(name = "LIMBUS_OD", length = 300)
    private String limbusOd;

    @Column(name = "LIMBUS_OS", length = 300)
    private String limbusOs;

    @Column(name = "CORNEA_OD", length = 300)
    private String corneaOd;

    @Column(name = "CORNEA_OS", length = 300)
    private String corneaOs;

    @Column(name = "IRIS_OD", length = 300)
    private String irisOd;

    @Column(name = "IRIS_OS", length = 300)
    private String irisOs;

    @Column(name = "ANTERIOR_CHAMBER_OD", length = 300)
    private String anteriorChamberOd;

    @Column(name = "ANTERIOR_CHAMBER_OS", length = 300)
    private String anteriorChamberOs;

    @Column(name = "PUPIL_OD", length = 300)
    private String pupilOd;

    @Column(name = "PUPIL_OS", length = 300)
    private String pupilOs;

    @Column(name = "EXTRAOCULAR_MUSCLES_TEST_OD", length = 300)
    private String extraocularMusclesTestOd;

    @Column(name = "EXTRAOCULAR_MUSCLES_TEST_OS", length = 300)
    private String extraocularMusclesTestOs;

    @Column(name = "PHORIA_TEST_OD", length = 300)
    private String phoriaTestOd;

    @Column(name = "PHORIA_TEST_OS", length = 300)
    private String phoriaTestOs;

    @Column(name = "DRY_EYES_TEST_OD", length = 300)
    private String dryEyesTestOd;

    @Column(name = "DRY_EYES_TEST_OS", length = 300)
    private String dryEyesTestOs;

    @Column(name = "COLOUR_VISION_DEFICIENCY_TEST_OD", length = 300)
    private String colourVisionDeficiencyTestOd;

    @Column(name = "COLOUR_VISION_DEFICIENCY_TEST_OS", length = 300)
    private String colourVisionDeficiencyTestOs;

    @Column(name = "PACHYMETRY_CCT_TEST_OD", length = 300)
    private String pachymetryCctTestOd;

    @Column(name = "PACHYMETRY_CCT_TEST_OS", length = 300)
    private String pachymetryCctTestOs;

    @Column(name = "TONOMETRY_TEST_OD", length = 300)
    private String tonometryTestOd;

    @Column(name = "TONOMETRY_TEST_OS", length = 300)
    private String tonometryTestOs;

    @Column(name = "LENS_OD", length = 300)
    private String lensOd;

    @Column(name = "LENS_OS", length = 300)
    private String lensOs;

    @Column(name = "VITREOUS_OD", length = 300)
    private String vitreousOd;

    @Column(name = "VITREOUS_OS", length = 300)
    private String vitreousOs;

    @Column(name = "MACULAR_OD", length = 300)
    private String macularOd;

    @Column(name = "MACULAR_OS", length = 300)
    private String macularOs;

    @Column(name = "CD_R_OD", length = 300)
    private String cdROd;

    @Column(name = "CD_R_OS", length = 300)
    private String cdROs;

    @Column(name = "AV_R_OD", length = 300)
    private String avROd;

    @Column(name = "AV_R_OS", length = 300)
    private String avROs;

    @Column(name = "PERIPHERY_OD", length = 300)
    private String peripheryOd;

    @Column(name = "PERIPHERY_OS", length = 300)
    private String peripheryOs;

    @Column(name = "CVF_OD", length = 300)
    private String cvfOd;

    @Column(name = "CVF_OS", length = 300)
    private String cvfOs;

    @Column(name = "OCT_OD", length = 300)
    private String octOd;

    @Column(name = "OCT_OS", length = 300)
    private String octOs;

    // Prescription values
    @Column(name = "PRESCRIPTION_TYPE", length = 20)
    private String prescriptionType;
    
    @Column(name = "OD_SPH", length = 10)
    private String odSph;

    @Column(name = "OD_CYL", length = 10)
    private String odCyl;

    @Column(name = "OD_AXIS", length = 10)
    private String odAxis;

    @Column(name = "OD_ADD", length = 10)
    private String odAdd;

    @Column(name = "OS_SPH", length = 10)
    private String osSph;

    @Column(name = "OS_CYL", length = 10)
    private String osCyl;

    @Column(name = "OS_AXIS", length = 10)
    private String osAxis;

    @Column(name = "OS_ADD", length = 10)
    private String osAdd;

    @Column(name = "OU_SPH", length = 10)
    private String ouSph;

    @Column(name = "OU_CYL", length = 10)
    private String ouCyl;

    @Column(name = "OU_AXIS", length = 10)
    private String ouAxis;

    @Column(name = "OU_ADD", length = 10)
    private String ouAdd;

    @Column(name = "PUPILLARY_DISTANCE", length = 20)
    private String pupillaryDistance;

    @Column(name = "TYPE_OF_GLASSES", length = 50)
    private String typeOfGlasses;
    
    @Column(name = "NOTES", length = 300)
    private String notes;
}
