package com.health.medicalrecord.dto;

import java.util.List;
import lombok.Data;

@Data
public class HealthCareOphthalmologyDTO {
	
    private String healthCareOphthalmologyId;
    private String healthCareVisitId;
    private String patientPartyId;
    private String doctorPartyId;
   
    private String errorType;
    private String visionCorrectionUsed;
    private String duration;
    private String visualAcuity;
    private List<String> eyeConditions;
    private String eyeSurgeryHistory;
    private String lastEyeExaminationDate;
    private String eyePressure;
    private String pupilExamination;
    private String extraocularMovements;

    private String unaidedVisualAcuityOD;
    private String unaidedVisualAcuityOS;
    private String nearVisualAcuityOD;
    private String nearVisualAcuityOS;
    private String aidedVisualAcuityOD;
    private String aidedVisualAcuityOS;
    private String objectiveRefractionOD;
    private String objectiveRefractionOS;
    private String subjectiveRefractionOD;
    private String subjectiveRefractionOS;

    private String adnexaOD;
    private String adnexaOS;
    private String globeOD;
    private String globeOS;
    private String eyelidsOD;
    private String eyelidsOS;
    private String conjunctivalOD;
    private String conjunctivalOS;
    private String scleraOD;
    private String scleraOS;
    private String limbusOD;
    private String limbusOS;
    private String corneaOD;
    private String corneaOS;
    private String irisOD;
    private String irisOS;
    private String anteriorChamberOD;
    private String anteriorChamberOS;
    private String pupilOD;
    private String pupilOS;
    private String extraocularMusclesTestOD;
    private String extraocularMusclesTestOS;
    private String phoriaTestOD;
    private String phoriaTestOS;
    private String dryEyesTestOD;
    private String dryEyesTestOS;
    private String colourVisionDeficiencyTestOD;
    private String colourVisionDeficiencyTestOS;
    private String pachymetryCctTestOD;
    private String pachymetryCctTestOS;
    private String tonometryTestOD;
    private String tonometryTestOS;
    private String lensOD;
    private String lensOS;
    private String vitreousOD;
    private String vitreousOS;
    private String macularOD;
    private String macularOS;
    private String cdrOD;
    private String cdrOS;
    private String avOD;
    private String avOS;
    private String peripheryOD;
    private String peripheryOS;
    private String cvfOD;
    private String cvfOS;
    private String octOD;
    private String octOS;

    private String prescriptionType;
    private String odSph;
    private String odCyl;
    private String odAxis;
    private String odAdd;
    private String osSph;
    private String osCyl;
    private String osAxis;
    private String osAdd;
    private String ouSph;
    private String ouCyl;
    private String ouAxis;
    private String ouAdd;

    private String pupillaryDistance;
    private String typeOfGlasses;
    private String notesAndComments;
    
	private String createDated;
    private String lastUpdated;
    private String createdBy;
}
