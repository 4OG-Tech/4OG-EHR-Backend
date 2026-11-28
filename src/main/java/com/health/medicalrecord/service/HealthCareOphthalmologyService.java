package com.health.medicalrecord.service;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareOphthalmologyDTO;
import com.health.medicalrecord.repository.HealthCareOphthalmologyRepository;
import com.health.model.entity.HealthCareOphthalmology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareOphthalmologyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private final HealthCareOphthalmologyRepository healthCareOphthalmologyRepository;
	
	private static final String MODULE_NAME = "Ophthalmology";

	/**
	 * Validates all ophthalmology fields according to medical standards and database constraints
	 * @param dto The HealthCareOphthalmologyDTO to validate
	 * @throws GlobalException if any field is outside acceptable range or exceeds length limits
	 */
	private void validateOphthalmology(HealthCareOphthalmologyDTO dto) {
		// Validate field lengths based on database table structure
		Utils.validateFieldLength("Error Type", 100, dto.getErrorType());
		Utils.validateFieldLength("Vision Correction Used", 50, dto.getVisionCorrectionUsed());
		Utils.validateFieldLength("Duration", 20, dto.getDuration());
		Utils.validateFieldLength("Visual Acuity", 20, dto.getVisualAcuity());
		Utils.validateFieldLength("Eye Surgery History", 300, dto.getEyeSurgeryHistory());
		Utils.validateFieldLength("Eye Pressure", 20, dto.getEyePressure());
		Utils.validateFieldLength("Pupil Examination", 20, dto.getPupilExamination());
		Utils.validateFieldLength("Extraocular Movements", 20, dto.getExtraocularMovements());

		// Validate Visual Acuity fields (VARCHAR(10))
		Utils.validateFieldLength("Unaided Visual Acuity OD", 300, dto.getUnaidedVisualAcuityOD());
		Utils.validateFieldLength("Unaided Visual Acuity OS", 300, dto.getUnaidedVisualAcuityOS());
		Utils.validateFieldLength("Near Visual Acuity OD", 300, dto.getNearVisualAcuityOD());
		Utils.validateFieldLength("Near Visual Acuity OS", 300, dto.getNearVisualAcuityOS());
		Utils.validateFieldLength("Aided Visual Acuity OD", 300, dto.getAidedVisualAcuityOD());
		Utils.validateFieldLength("Aided Visual Acuity OS", 300, dto.getAidedVisualAcuityOS());
		Utils.validateFieldLength("Objective Refraction OD", 300, dto.getObjectiveRefractionOD());
		Utils.validateFieldLength("Objective Refraction OS", 300, dto.getObjectiveRefractionOS());
		Utils.validateFieldLength("Subjective Refraction OD", 300, dto.getSubjectiveRefractionOD());
		Utils.validateFieldLength("Subjective Refraction OS", 300, dto.getSubjectiveRefractionOS());

		// Validate Eye Examination fields (VARCHAR(10))
		Utils.validateFieldLength("Adnexa OD", 300, dto.getAdnexaOD());
		Utils.validateFieldLength("Adnexa OS", 300, dto.getAdnexaOS());
		Utils.validateFieldLength("Globe OD", 300, dto.getGlobeOD());
		Utils.validateFieldLength("Globe OS", 300, dto.getGlobeOS());
		Utils.validateFieldLength("Eyelids OD", 300, dto.getEyelidsOD());
		Utils.validateFieldLength("Eyelids OS", 300, dto.getEyelidsOS());
		Utils.validateFieldLength("Conjunctival OD", 300, dto.getConjunctivalOD());
		Utils.validateFieldLength("Conjunctival OS", 300, dto.getConjunctivalOS());
		Utils.validateFieldLength("Sclera OD", 300, dto.getScleraOD());
		Utils.validateFieldLength("Sclera OS", 300, dto.getScleraOS());
		Utils.validateFieldLength("Limbus OD", 300, dto.getLimbusOD());
		Utils.validateFieldLength("Limbus OS", 300, dto.getLimbusOS());
		Utils.validateFieldLength("Cornea OD", 300, dto.getCorneaOD());
		Utils.validateFieldLength("Cornea OS", 300, dto.getCorneaOS());
		Utils.validateFieldLength("Iris OD", 300, dto.getIrisOD());
		Utils.validateFieldLength("Iris OS", 300, dto.getIrisOS());
		Utils.validateFieldLength("Anterior Chamber OD", 300, dto.getAnteriorChamberOD());
		Utils.validateFieldLength("Anterior Chamber OS", 300, dto.getAnteriorChamberOS());
		Utils.validateFieldLength("Pupil OD", 300, dto.getPupilOD());
		Utils.validateFieldLength("Pupil OS", 300, dto.getPupilOS());

		// Validate Test fields (VARCHAR(10))
		Utils.validateFieldLength("Extraocular Muscles Test OD", 300, dto.getExtraocularMusclesTestOD());
		Utils.validateFieldLength("Extraocular Muscles Test OS", 300, dto.getExtraocularMusclesTestOS());
		Utils.validateFieldLength("Phoria Test OD", 300, dto.getPhoriaTestOD());
		Utils.validateFieldLength("Phoria Test OS", 300, dto.getPhoriaTestOS());
		Utils.validateFieldLength("Dry Eyes Test OD", 300, dto.getDryEyesTestOD());
		Utils.validateFieldLength("Dry Eyes Test OS", 300, dto.getDryEyesTestOS());
		Utils.validateFieldLength("Colour Vision Deficiency Test OD", 300, dto.getColourVisionDeficiencyTestOD());
		Utils.validateFieldLength("Colour Vision Deficiency Test OS", 300, dto.getColourVisionDeficiencyTestOS());
		Utils.validateFieldLength("Pachymetry CCT Test OD", 300, dto.getPachymetryCctTestOD());
		Utils.validateFieldLength("Pachymetry CCT Test OS", 300, dto.getPachymetryCctTestOS());
		Utils.validateFieldLength("Tonometry Test OD", 300, dto.getTonometryTestOD());
		Utils.validateFieldLength("Tonometry Test OS", 300, dto.getTonometryTestOS());

		// Validate Fundus Photography fields (VARCHAR(10))
		Utils.validateFieldLength("Lens OD", 300, dto.getLensOD());
		Utils.validateFieldLength("Lens OS", 300, dto.getLensOS());
		Utils.validateFieldLength("Vitreous OD", 300, dto.getVitreousOD());
		Utils.validateFieldLength("Vitreous OS", 300, dto.getVitreousOS());
		Utils.validateFieldLength("Macular OD", 300, dto.getMacularOD());
		Utils.validateFieldLength("Macular OS", 300, dto.getMacularOS());
		Utils.validateFieldLength("CDR OD", 300, dto.getCdrOD());
		Utils.validateFieldLength("CDR OS", 300, dto.getCdrOS());
		Utils.validateFieldLength("AVR OD", 300, dto.getAvOD());
		Utils.validateFieldLength("AVR OS", 300, dto.getAvOS());
		Utils.validateFieldLength("Periphery OD", 300, dto.getPeripheryOD());
		Utils.validateFieldLength("Periphery OS", 300, dto.getPeripheryOS());
		Utils.validateFieldLength("CVF OD", 300, dto.getCvfOD());
		Utils.validateFieldLength("CVF OS", 300, dto.getCvfOS());
		Utils.validateFieldLength("OCT OD", 300, dto.getOctOD());
		Utils.validateFieldLength("OCT OS", 300, dto.getOctOS());
		Utils.validateFieldLength("Notes And Comments", 300, dto.getNotesAndComments());

		if(!Utils.isEmpty(dto.getPrescriptionType())) {
			if(dto.getPrescriptionType().contains("OU")) {
				Utils.validateRangeWithInterval(dto.getOuSph(), -20.00, 20.00, 0.25, "OU SPH");
				Utils.validateRangeWithInterval(dto.getOuCyl(), -6.00, 6.00, 0.25, "OU CYL");
				Utils.validateIntegerRangeWithInterval(dto.getOuAxis(), 0, 180, 1, "OU Axis");
				Utils.validateRangeWithInterval(dto.getOuAdd(), 0.75, 3.50, 0.25, "OU ADD");
				
				dto.setOdSph(null);
				dto.setOdCyl(null);
				dto.setOdAxis(null);
				dto.setOdAdd(null);
				dto.setOsSph(null);
				dto.setOsCyl(null);
				dto.setOsAxis(null);
				dto.setOsAdd(null);
			} else {
				Utils.validateRangeWithInterval(dto.getOdSph(), -20.00, 20.00, 0.25, "OD SPH");
				Utils.validateRangeWithInterval(dto.getOdCyl(), -6.00, 6.00, 0.25, "OD CYL");
				Utils.validateIntegerRangeWithInterval(dto.getOdAxis(), 0, 180, 1, "OD Axis");
				Utils.validateRangeWithInterval(dto.getOdAdd(), 0.75, 3.50, 0.25, "OD ADD");

				Utils.validateRangeWithInterval(dto.getOsSph(), -20.00, 20.00, 0.25, "OS SPH");
				Utils.validateRangeWithInterval(dto.getOsCyl(), -6.00, 6.00, 0.25, "OS CYL");
				Utils.validateIntegerRangeWithInterval(dto.getOsAxis(), 0, 180, 1, "OS Axis");
				Utils.validateRangeWithInterval(dto.getOsAdd(), 0.75, 3.50, 0.25, "OS ADD");
				
				dto.setOuSph(null);
				dto.setOuCyl(null);
				dto.setOuAxis(null);
				dto.setOuAdd(null);
			}
		}

		// Validate Pupillary Distance range (normal range: 41mm to 74mm)
		Utils.validateIntegerRangeWithInterval(dto.getPupillaryDistance(), 41, 74, 1, "Pupillary Distance");
		Utils.validateFieldLength("Type of Glasses", 50, dto.getTypeOfGlasses());
	}

	public HealthCareOphthalmologyDTO getOphthalmology(String visitId) {
		
	HealthCareOphthalmology ophthalmology = 	healthCareOphthalmologyRepository.findByHealthCareVisitId(visitId).orElse(null);	
    if (ophthalmology == null) {
        return null; 
    }
		
	HealthCareOphthalmologyDTO dto = new HealthCareOphthalmologyDTO();
	dto.setHealthCareOphthalmologyId(ophthalmology.getHealthCareOphthalmologyId());
	dto.setHealthCareVisitId(ophthalmology.getHealthCareVisitId());
	dto.setPatientPartyId(ophthalmology.getPartyId());
	dto.setDoctorPartyId(ophthalmology.getDoctorPartyId());
	
	dto.setErrorType(ophthalmology.getErrorType());
    dto.setVisionCorrectionUsed(ophthalmology.getVisionCorrectionUsed());
    dto.setDuration(ophthalmology.getDuration());
    dto.setVisualAcuity(ophthalmology.getVisualAcuity());
    dto.setEyeConditions(Utils.convertStringToArray(ophthalmology.getEyeConditions()));
    dto.setEyeSurgeryHistory(ophthalmology.getEyeSurgeryHistory());
    dto.setLastEyeExaminationDate(ophthalmology.getLastEyeExaminationDate());
    dto.setEyePressure(ophthalmology.getEyePressure());
    dto.setPupilExamination(ophthalmology.getPupilExamination());
    dto.setExtraocularMovements(ophthalmology.getExtraocularMovements());

    dto.setUnaidedVisualAcuityOD(ophthalmology.getUnaidedVisualAcuityOd());
    dto.setUnaidedVisualAcuityOS(ophthalmology.getUnaidedVisualAcuityOs());
    dto.setNearVisualAcuityOD(ophthalmology.getNearVisualAcuityOd());
    dto.setNearVisualAcuityOS(ophthalmology.getNearVisualAcuityOs());
    dto.setAidedVisualAcuityOD(ophthalmology.getAidedVisualAcuityOd());
    dto.setAidedVisualAcuityOS(ophthalmology.getAidedVisualAcuityOs());
    dto.setObjectiveRefractionOD(ophthalmology.getObjectiveRefractionOd());
    dto.setObjectiveRefractionOS(ophthalmology.getObjectiveRefractionOs());
    dto.setSubjectiveRefractionOD(ophthalmology.getSubjectiveRefractionOd());
    dto.setSubjectiveRefractionOS(ophthalmology.getSubjectiveRefractionOs());

    dto.setAdnexaOD(ophthalmology.getAdnexaOd());
    dto.setAdnexaOS(ophthalmology.getAdnexaOs());
    dto.setGlobeOD(ophthalmology.getGlobeOd());
    dto.setGlobeOS(ophthalmology.getGlobeOs());
    dto.setEyelidsOD(ophthalmology.getEyelidsOd());
    dto.setEyelidsOS(ophthalmology.getEyelidsOs());
    dto.setConjunctivalOD(ophthalmology.getConjunctivalOd());
    dto.setConjunctivalOS(ophthalmology.getConjunctivalOs());
    dto.setScleraOD(ophthalmology.getScleraOd());
    dto.setScleraOS(ophthalmology.getScleraOs());
    dto.setLimbusOD(ophthalmology.getLimbusOd());
    dto.setLimbusOS(ophthalmology.getLimbusOs());
    dto.setCorneaOD(ophthalmology.getCorneaOd());
    dto.setCorneaOS(ophthalmology.getCorneaOs());
    dto.setIrisOD(ophthalmology.getIrisOd());
    dto.setIrisOS(ophthalmology.getIrisOs());
    dto.setAnteriorChamberOD(ophthalmology.getAnteriorChamberOd());
    dto.setAnteriorChamberOS(ophthalmology.getAnteriorChamberOs());
    dto.setPupilOD(ophthalmology.getPupilOd());
    dto.setPupilOS(ophthalmology.getPupilOs());
    dto.setExtraocularMusclesTestOD(ophthalmology.getExtraocularMusclesTestOd());
    dto.setExtraocularMusclesTestOS(ophthalmology.getExtraocularMusclesTestOs());
    dto.setPhoriaTestOD(ophthalmology.getPhoriaTestOd());
    dto.setPhoriaTestOS(ophthalmology.getPhoriaTestOs());
    dto.setDryEyesTestOD(ophthalmology.getDryEyesTestOd());
    dto.setDryEyesTestOS(ophthalmology.getDryEyesTestOs());
    dto.setColourVisionDeficiencyTestOD(ophthalmology.getColourVisionDeficiencyTestOd());
    dto.setColourVisionDeficiencyTestOS(ophthalmology.getColourVisionDeficiencyTestOs());
    dto.setPachymetryCctTestOD(ophthalmology.getPachymetryCctTestOd());
    dto.setPachymetryCctTestOS(ophthalmology.getPachymetryCctTestOs());
    dto.setTonometryTestOD(ophthalmology.getTonometryTestOd());
    dto.setTonometryTestOS(ophthalmology.getTonometryTestOs());
    dto.setLensOD(ophthalmology.getLensOd());
    dto.setLensOS(ophthalmology.getLensOs());
    dto.setVitreousOD(ophthalmology.getVitreousOd());
    dto.setVitreousOS(ophthalmology.getVitreousOs());
    dto.setMacularOD(ophthalmology.getMacularOd());
    dto.setMacularOS(ophthalmology.getMacularOs());
    dto.setCdrOD(ophthalmology.getCdROd());
    dto.setCdrOS(ophthalmology.getCdROs());
    dto.setAvOD(ophthalmology.getAvROd());
    dto.setAvOS(ophthalmology.getAvROs());
    dto.setPeripheryOD(ophthalmology.getPeripheryOd());
    dto.setPeripheryOS(ophthalmology.getPeripheryOs());
    dto.setCvfOD(ophthalmology.getCvfOd());
    dto.setCvfOS(ophthalmology.getCvfOs());
    dto.setOctOD(ophthalmology.getOctOd());
    dto.setOctOS(ophthalmology.getOctOs());

    dto.setPrescriptionType(ophthalmology.getPrescriptionType());
    dto.setOdSph(ophthalmology.getOdSph());
    dto.setOdCyl(ophthalmology.getOdCyl());
    dto.setOdAxis(ophthalmology.getOdAxis());
    dto.setOdAdd(ophthalmology.getOdAdd());
    dto.setOsSph(ophthalmology.getOsSph());
    dto.setOsCyl(ophthalmology.getOsCyl());
    dto.setOsAxis(ophthalmology.getOsAxis());
    dto.setOsAdd(ophthalmology.getOsAdd());
    dto.setOuSph(ophthalmology.getOuSph());
    dto.setOuCyl(ophthalmology.getOuCyl());
    dto.setOuAxis(ophthalmology.getOuAxis());
    dto.setOuAdd(ophthalmology.getOuAdd());

    dto.setPupillaryDistance(ophthalmology.getPupillaryDistance());
    dto.setTypeOfGlasses(ophthalmology.getTypeOfGlasses());
    dto.setNotesAndComments(ophthalmology.getNotes());

	dto.setCreateDated(ophthalmology.getCreatedStamp().toString());
    dto.setLastUpdated(ophthalmology.getLastUpdatedStamp().toString());
    dto.setCreatedBy(commonService.getFullNameByPartyId(ophthalmology.getDoctorPartyId()));
    
	return dto;
	
	}
	
	@Transactional
	public ResponseEntity<Object> saveAndUpdateOphthalmology(HealthCareOphthalmologyDTO dto){

		String visitId = dto.getHealthCareVisitId();
		String patientPartyId = dto.getPatientPartyId();
		String ophthalmologyId = dto.getHealthCareOphthalmologyId();

		if(Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is required");
		}

		// Validate prescription fields
		validateOphthalmology(dto);
        String eyeConditions = Utils.validateMultiSelectField(500, dto.getEyeConditions(), "Eye Conditions");
		
		boolean status = false;
		
		visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
		
		HealthCareOphthalmology ophthalmology;
		
		if(Utils.isEmpty(ophthalmologyId)) {
			// Check if an ophthalmology record already exists for this visit
			Optional<HealthCareOphthalmology> existingOphthalmology = healthCareOphthalmologyRepository.findByHealthCareVisitId(visitId);
			
			if (existingOphthalmology.isPresent()) {
		        throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS, "Ophthalmology record already exists for this visit.");
		    }
			
			ophthalmologyId = commonService.getNextSequenceValue("HEALTH_CARE_OPHTHALMOLOGY");
			ophthalmology = new HealthCareOphthalmology(); 
			ophthalmology.setHealthCareOphthalmologyId(ophthalmologyId);
			status = true;
			
		} else {
			ophthalmology = healthCareOphthalmologyRepository.findById(ophthalmologyId)
			        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Ophthalmology record not found!"));
		}
		
	    ophthalmology.setHealthCareVisitId(visitId);
	    ophthalmology.setPartyId(patientPartyId);
	    ophthalmology.setDoctorPartyId(CurrentUserUtils.getPartyId());

	    ophthalmology.setErrorType(dto.getErrorType());
	    ophthalmology.setVisionCorrectionUsed(dto.getVisionCorrectionUsed());
	    ophthalmology.setDuration(dto.getDuration());
	    ophthalmology.setVisualAcuity(dto.getVisualAcuity());
	    ophthalmology.setEyeConditions(eyeConditions);
	    ophthalmology.setEyeSurgeryHistory(dto.getEyeSurgeryHistory());
	    ophthalmology.setLastEyeExaminationDate(Utils.isEmpty(dto.getLastEyeExaminationDate()) ? null : Utils.convertDateToSQLDateFormat(dto.getLastEyeExaminationDate(), CurrentUserUtils.getDateFormat(), String.class));
	    ophthalmology.setEyePressure(dto.getEyePressure());
	    ophthalmology.setPupilExamination(dto.getPupilExamination());
	    ophthalmology.setExtraocularMovements(dto.getExtraocularMovements());

	    ophthalmology.setUnaidedVisualAcuityOd(dto.getUnaidedVisualAcuityOD());
	    ophthalmology.setUnaidedVisualAcuityOs(dto.getUnaidedVisualAcuityOS());
	    ophthalmology.setNearVisualAcuityOd(dto.getNearVisualAcuityOD());
	    ophthalmology.setNearVisualAcuityOs(dto.getNearVisualAcuityOS());
	    ophthalmology.setAidedVisualAcuityOd(dto.getAidedVisualAcuityOD());
	    ophthalmology.setAidedVisualAcuityOs(dto.getAidedVisualAcuityOS());
	    ophthalmology.setObjectiveRefractionOd(dto.getObjectiveRefractionOD());
	    ophthalmology.setObjectiveRefractionOs(dto.getObjectiveRefractionOS());
	    ophthalmology.setSubjectiveRefractionOd(dto.getSubjectiveRefractionOD());
	    ophthalmology.setSubjectiveRefractionOs(dto.getSubjectiveRefractionOS());

	    ophthalmology.setAdnexaOd(dto.getAdnexaOD());
	    ophthalmology.setAdnexaOs(dto.getAdnexaOS());
	    ophthalmology.setGlobeOd(dto.getGlobeOD());
	    ophthalmology.setGlobeOs(dto.getGlobeOS());
	    ophthalmology.setEyelidsOd(dto.getEyelidsOD());
	    ophthalmology.setEyelidsOs(dto.getEyelidsOS());
	    ophthalmology.setConjunctivalOd(dto.getConjunctivalOD());
	    ophthalmology.setConjunctivalOs(dto.getConjunctivalOS());
	    ophthalmology.setScleraOd(dto.getScleraOD());
	    ophthalmology.setScleraOs(dto.getScleraOS());
	    ophthalmology.setLimbusOd(dto.getLimbusOD());
	    ophthalmology.setLimbusOs(dto.getLimbusOS());
	    ophthalmology.setCorneaOd(dto.getCorneaOD());
	    ophthalmology.setCorneaOs(dto.getCorneaOS());
	    ophthalmology.setIrisOd(dto.getIrisOD());
	    ophthalmology.setIrisOs(dto.getIrisOS());
	    ophthalmology.setAnteriorChamberOd(dto.getAnteriorChamberOD());
	    ophthalmology.setAnteriorChamberOs(dto.getAnteriorChamberOS());
	    ophthalmology.setPupilOd(dto.getPupilOD());
	    ophthalmology.setPupilOs(dto.getPupilOS());
	    ophthalmology.setExtraocularMusclesTestOd(dto.getExtraocularMusclesTestOD());
	    ophthalmology.setExtraocularMusclesTestOs(dto.getExtraocularMusclesTestOS());
	    ophthalmology.setPhoriaTestOd(dto.getPhoriaTestOD());
	    ophthalmology.setPhoriaTestOs(dto.getPhoriaTestOS());
	    ophthalmology.setDryEyesTestOd(dto.getDryEyesTestOD());
	    ophthalmology.setDryEyesTestOs(dto.getDryEyesTestOS());
	    ophthalmology.setColourVisionDeficiencyTestOd(dto.getColourVisionDeficiencyTestOD());
	    ophthalmology.setColourVisionDeficiencyTestOs(dto.getColourVisionDeficiencyTestOS());
	    ophthalmology.setPachymetryCctTestOd(dto.getPachymetryCctTestOD());
	    ophthalmology.setPachymetryCctTestOs(dto.getPachymetryCctTestOS());
	    ophthalmology.setTonometryTestOd(dto.getTonometryTestOD());
	    ophthalmology.setTonometryTestOs(dto.getTonometryTestOS());
	    ophthalmology.setLensOd(dto.getLensOD());
	    ophthalmology.setLensOs(dto.getLensOS());
	    ophthalmology.setVitreousOd(dto.getVitreousOD());
	    ophthalmology.setVitreousOs(dto.getVitreousOS());
	    ophthalmology.setMacularOd(dto.getMacularOD());
	    ophthalmology.setMacularOs(dto.getMacularOS());
	    ophthalmology.setCdROd(dto.getCdrOD());
	    ophthalmology.setCdROs(dto.getCdrOS());
	    ophthalmology.setAvROd(dto.getAvOD());
	    ophthalmology.setAvROs(dto.getAvOS());
	    ophthalmology.setPeripheryOd(dto.getPeripheryOD());
	    ophthalmology.setPeripheryOs(dto.getPeripheryOS());
	    ophthalmology.setCvfOd(dto.getCvfOD());
	    ophthalmology.setCvfOs(dto.getCvfOS());
	    ophthalmology.setOctOd(dto.getOctOD());
	    ophthalmology.setOctOs(dto.getOctOS());

	    ophthalmology.setPrescriptionType(dto.getPrescriptionType());
	    ophthalmology.setOdSph(dto.getOdSph());
	    ophthalmology.setOdCyl(dto.getOdCyl());
	    ophthalmology.setOdAxis(dto.getOdAxis());
	    ophthalmology.setOdAdd(dto.getOdAdd());
	    ophthalmology.setOsSph(dto.getOsSph());
	    ophthalmology.setOsCyl(dto.getOsCyl());
	    ophthalmology.setOsAxis(dto.getOsAxis());
	    ophthalmology.setOsAdd(dto.getOsAdd());
	    ophthalmology.setOuSph(dto.getOuSph());
	    ophthalmology.setOuCyl(dto.getOuCyl());
	    ophthalmology.setOuAxis(dto.getOuAxis());
	    ophthalmology.setOuAdd(dto.getOuAdd());

	    ophthalmology.setPupillaryDistance(dto.getPupillaryDistance());
	    ophthalmology.setTypeOfGlasses(dto.getTypeOfGlasses());
	    ophthalmology.setNotes(dto.getNotesAndComments());

		healthCareOphthalmologyRepository.save(ophthalmology);
		
		dto.setHealthCareOphthalmologyId(ophthalmologyId);
		dto.setHealthCareVisitId(visitId);
		dto.setLastEyeExaminationDate(ophthalmology.getLastEyeExaminationDate());;
		
		// Log the audit trail
		auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId,ophthalmologyId);
		
		if (status) {
			return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
		} else {
			return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
		}
		
	}
	
	
	@Transactional
	public ResponseEntity<Object> deleteOphthalmology(String ophthalmologyId) {
		
		if (Utils.isEmpty(ophthalmologyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Ophthalmology ID is missing or invalid");
		}
		
		HealthCareOphthalmology ophthalmology = healthCareOphthalmologyRepository.findById(ophthalmologyId)
		.orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "The Ophthalmology record not found for the provided ID."));
		
		String visitId = ophthalmology.getHealthCareVisitId();
		String patientPartyId = ophthalmology.getPartyId();
		
		healthCareOphthalmologyRepository.delete(ophthalmology);
		healthCareVisitService.updateHealthRecord(visitId);
		
		auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId,patientPartyId, ophthalmologyId);
		
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}
}
