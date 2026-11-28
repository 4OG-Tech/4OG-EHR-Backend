package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Service;
import com.health.common.repository.DataResourceRepository;
import com.health.common.repository.HealthCareVisitReasonRepository;
import com.health.common.repository.HospitalProcedureCodeRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareVisitService;
import com.health.medicalrecord.dto.ImportDTO;
import com.health.medicalrecord.repository.HealthCareAlertRepository;
import com.health.medicalrecord.repository.HealthCareAllergyRepository;
import com.health.medicalrecord.repository.HealthCareAmendmentRepository;
import com.health.medicalrecord.repository.HealthCareCardiologyRepository;
import com.health.medicalrecord.repository.HealthCareClinicalHistoryRepository;
import com.health.medicalrecord.repository.HealthCareDeliveryRepository;
import com.health.medicalrecord.repository.HealthCareDiagnosisRepository;
import com.health.medicalrecord.repository.HealthCareDirectivesRepository;
import com.health.medicalrecord.repository.HealthCareDrugOrderRepository;
import com.health.medicalrecord.repository.HealthCareDrugRepository;
import com.health.medicalrecord.repository.HealthCareFamilyRepository;
import com.health.medicalrecord.repository.HealthCareGoalsRepository;
import com.health.medicalrecord.repository.HealthCareImplantableDevicesRepository;
import com.health.medicalrecord.repository.HealthCareLabTestOrderRepository;
import com.health.medicalrecord.repository.HealthCareLaboratoryRepository;
import com.health.medicalrecord.repository.HealthCareMedicalIssuesRepository;
import com.health.medicalrecord.repository.HealthCarePhysicalExaminationRepository;
import com.health.medicalrecord.repository.HealthCareProcedureRepository;
import com.health.medicalrecord.repository.HealthCareReferRepository;
import com.health.medicalrecord.repository.HealthCareResultsRepository;
import com.health.medicalrecord.repository.HealthCareSocialRepository;
import com.health.medicalrecord.repository.StatusRepository;
import com.health.medicalrecord.repository.HealthCareSymptomRepository;
import com.health.medicalrecord.repository.HealthCareVaccineRepository;
import com.health.medicalrecord.repository.HealthCareDiabetesRepository;
import com.health.medicalrecord.repository.HealthCareNeurologyRepository;
import com.health.medicalrecord.repository.HealthCareDentalRepository;
import com.health.medicalrecord.repository.HealthCarePulmonologyRepository;
import com.health.medicalrecord.repository.HealthCareUrologyRepository;
import com.health.medicalrecord.repository.HealthCareOphthalmologyRepository;
import com.health.medicalrecord.repository.HealthCareDermatologyRepository;
import com.health.medicalrecord.repository.HealthCareGastroenterologyRepository;
import com.health.medicalrecord.repository.HealthCarePhysiotherapyRepository;
import com.health.medicalrecord.repository.HealthCarePediatricsRepository;
import com.health.medicalrecord.repository.HealthCareOtalaryngologyRepository;
import com.health.medicalrecord.repository.HealthCarePartyImageDataResourceRepository;
import com.health.medicalrecord.repository.HealthCareOrthopedicsRepository;
import com.health.medicalrecord.repository.HealthCareGynecologyRepository;
import com.health.medicalrecord.repository.HealthCareOncologyRepository;
import com.health.model.entity.DataResource;
import com.health.model.entity.HealthCareAlert;
import com.health.model.entity.HealthCareAllergy;
import com.health.model.entity.HealthCareAmendment;
import com.health.model.entity.HealthCareCardiology;
import com.health.model.entity.HealthCareClinicalHistory;
import com.health.model.entity.HealthCareDelivery;
import com.health.model.entity.HealthCareDental;
import com.health.model.entity.HealthCareDermatology;
import com.health.model.entity.HealthCareDiabetes;
import com.health.model.entity.HealthCareDiagnosis;
import com.health.model.entity.HealthCareDirectives;
import com.health.model.entity.HealthCareDrug;
import com.health.model.entity.HealthCareDrugOrder;
import com.health.model.entity.HealthCareFamily;
import com.health.model.entity.HealthCareGastroenterology;
import com.health.model.entity.HealthCareGoals;
import com.health.model.entity.HealthCareGynecology;
import com.health.model.entity.HealthCareImplantableDevices;
import com.health.model.entity.HealthCareLabTestOrder;
import com.health.model.entity.HealthCareLaboratory;
import com.health.model.entity.HealthCareMedicalIssues;
import com.health.model.entity.HealthCareNeurology;
import com.health.model.entity.HealthCareOncology;
import com.health.model.entity.HealthCareOphthalmology;
import com.health.model.entity.HealthCareOrthopedics;
import com.health.model.entity.HealthCareOtolaryngology;
import com.health.model.entity.HealthCarePartyImageDataResource;
import com.health.model.entity.HealthCarePediatrics;
import com.health.model.entity.HealthCarePhysicalExamination;
import com.health.model.entity.HealthCarePhysiotherapy;
import com.health.model.entity.HealthCareProcedure;
import com.health.model.entity.HealthCarePulmonology;
import com.health.model.entity.HealthCareResults;
import com.health.model.entity.HealthCareSocial;
import com.health.model.entity.HealthCareStatus;
import com.health.model.entity.HealthCareSymptom;
import com.health.model.entity.HealthCareUrology;
import com.health.model.entity.HealthCareVaccine;
import com.health.model.entity.HealthCareVisit;
import com.health.model.entity.HealthCareVisitReason;
import com.health.model.entity.PartyRefer;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthRecordImportService {

	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;

	// General Modules Repositories
	private final HealthCareVisitReasonRepository healthCareVisitReasonRepository;
	private final HealthCareMedicalIssuesRepository healthCareMedicalIssuesRepository;
	private final HealthCareClinicalHistoryRepository healthCareClinicalHistoryRepository;
	private final HealthCareVaccineRepository healthCareVaccineRepository;
	private final HealthCareSocialRepository healthCareSocialRepository;
	private final HealthCareImplantableDevicesRepository healthCareImplantableDevicesRepository;
	private final HealthCareSymptomRepository healthCareSymptomRepository;
	private final HealthCareAllergyRepository healthCareAllergyRepository;
	private final HealthCareProcedureRepository healthCareProcedureRepository;
	private final HealthCareDeliveryRepository healthCareDeliveryRepository;
	private final HealthCareDirectivesRepository healthCareDirectivesRepository;
	private final HealthCareFamilyRepository healthCareFamilyRepository;
	private final StatusRepository healthCareStatusRepository;
	private final HealthCareDiagnosisRepository healthCareDiagnosisRepository;
	private final HealthCareDrugRepository healthCareDrugRepository;
	private final HealthCareDrugOrderRepository healthCareDrugOrderRepository;
	private final HealthCareLabTestOrderRepository healthCareLabTestOrderRepository;
	private final HealthCareLaboratoryRepository healthCareLaboratoryRepository;
	private final HealthCarePhysicalExaminationRepository healthCarePhysicalExaminationRepository;
	private final HealthCareGoalsRepository healthCareGoalsRepository;
	private final HealthCareReferRepository healthCareReferRepository;
	private final HealthCareResultsRepository healthCareResultsRepository;	
	private final HospitalProcedureCodeRepository hospitalProcedureCodeRepos;
	private final DataResourceRepository dataResourceRepository;    
	private final HealthCarePartyImageDataResourceRepository healthCarePartyImageDataResourceRepo;
	private final HealthCareAlertRepository healthCareAlertRepository;

	// Specialty Modules Repositories
	private final HealthCareCardiologyRepository healthCareCardiologyRepository;
	private final HealthCareDiabetesRepository healthCareDiabetesRepository;
	private final HealthCareNeurologyRepository healthCareNeurologyRepository;
	private final HealthCareDentalRepository healthCareDentalRepository;
	private final HealthCarePulmonologyRepository healthCarePulmonologyRepository;
	private final HealthCareUrologyRepository healthCareUrologyRepository;
	private final HealthCareOphthalmologyRepository healthCareOphthalmologyRepository;
	private final HealthCareDermatologyRepository healthCareDermatologyRepository;
	private final HealthCareGastroenterologyRepository healthCareGastroenterologyRepository;
	private final HealthCarePhysiotherapyRepository healthCarePhysiotherapyRepository;
	private final HealthCarePediatricsRepository healthCarePediatricsRepository;
	private final HealthCareOtalaryngologyRepository healthCareOtalaryngologyRepository;
	private final HealthCareOrthopedicsRepository healthCareOrthopedicsRepository;
	private final HealthCareGynecologyRepository healthCareGynecologyRepository;
	private final HealthCareOncologyRepository healthCareOncologyRepository;
	private final HealthCareAmendmentRepository healthCareAmendmentRepository;
	
//	private final String userType = commonService.getUserType(CurrentUserUtils.getRole());
	private String userType = null;
	
    public Map<String, Object> importEHRModules(ImportDTO importDTO) {
		userType = commonService.getUserType(CurrentUserUtils.getRole());
		String visitId = importDTO.getVisitId();
		String patientId = importDTO.getPatientId();
		String newPatientId = importDTO.getNewPatientId();
		List<String> oldVisitIds = new ArrayList<>();
		boolean isSingleVisit = false;
		String newSingleVisitId = null;
		if(Utils.isEmpty(visitId) && !Utils.isEmpty(patientId)) {
	    	oldVisitIds = healthCareVisitService.getAllVisitIds(patientId);
		} else {
			oldVisitIds.add(visitId);
			isSingleVisit = true;
		}
    	String doctorPartyId = CurrentUserUtils.getPartyId();

    	for (String oldVisitId : oldVisitIds) {
    		String newVisitId = healthCareVisitService.createHealthRecord(newPatientId);
    		if(isSingleVisit) {
				newSingleVisitId = newVisitId;
			}
    		importEHRGeneralModules(oldVisitId, newPatientId, newVisitId, doctorPartyId);
    		importEHRSpecialtyModules(oldVisitId, newPatientId, newVisitId, doctorPartyId);
		}
    	
    	return Map.of("newSingleVisitId", Utils.isEmpty(newSingleVisitId) ? "" : newSingleVisitId, "message", "EHR modules imported successfully");
    }
    
    private void importEHRGeneralModules(String visitId, String newPatientId, String newVisitId, String doctorPartyId) {
		String userFullName = CurrentUserUtils.getFullName();
		
    	// 1. Vitals (HEALTH_CARE_LABORATORY + HEALTH_CARE_RESULTS)
    	importVitals(visitId, newPatientId, newVisitId, doctorPartyId, userFullName);

    	// 2. Visit Reason/Chief Complaint (HEALTH_CARE_VISIT_REASON)
    	importVisitReason(visitId, newVisitId, userFullName);

    	// 3. Review Of Systems (ROS) - HEALTH_CARE_MEDICAL_ISSUES
    	importROS(visitId, newPatientId, newVisitId, doctorPartyId, userFullName);

    	// 4. Past Medical History (HEALTH_CARE_CLINICAL_HISTORY)
    	importClinicalHistory(visitId, newPatientId, newVisitId, userFullName);

    	// 5. Vaccine (HEALTH_CARE_VACCINE)
    	importVaccines(visitId, newPatientId, newVisitId, doctorPartyId, userFullName);

    	// 6. Social History (HEALTH_CARE_SOCIAL)
    	importSocialHistory(visitId, newPatientId, newVisitId, userFullName);

    	// 7. Implantable Devices (HEALTH_CARE_IMPLANTABLE_DEVICES)
    	importImplantableDevices(visitId, newPatientId, newVisitId, userFullName);

    	// 8. Symptoms (HEALTH_CARE_SYMPTOM)
    	importSymptoms(visitId, newPatientId, newVisitId, userFullName);

    	// 9. Allergy (HEALTH_CARE_ALLERGY)
    	importAllergies(visitId, newPatientId, newVisitId, userFullName);

    	// 10. Procedure (HEALTH_CARE_PROCEDURE + HEALTH_CARE_DELIVERY)
    	importProcedures(visitId, newPatientId, newVisitId, userFullName);

    	// 11. Treatment Plan (HEALTH_CARE_DIRECTIVES)
    	importTreatmentPlan(visitId, newPatientId, newVisitId, userFullName);

    	// 12. Family Health (HEALTH_CARE_FAMILY)
    	importFamilyHealth(visitId, newPatientId, newVisitId, userFullName);

    	// 13. Status (HEALTH_CARE_STATUS)
    	importStatus(visitId, newPatientId, newVisitId, userFullName);

    	// 14. Problems/Assessment (HEALTH_CARE_DIAGNOSIS)
    	importProblemsAndAssessment(visitId, newPatientId, newVisitId, userFullName);

    	// 15. Medications (HEALTH_CARE_DELIVERY + HEALTH_CARE_DRUG + HEALTH_CARE_DRUG_ORDER)
    	importMedications(visitId, newPatientId, newVisitId, userFullName);

    	// 16. Lab Order (HEALTH_CARE_LAB_TEST_ORDER + HEALTH_CARE_LABORATORY)
    	importLabTestOrders(visitId, newVisitId, newPatientId, doctorPartyId, userFullName);

    	// 17. Notes/Instructions (HEALTH_CARE_DELIVERY with notes)
		importNotes(visitId, newPatientId, newVisitId, userFullName);

    	// 18. Goals (HEALTH_CARE_GOALS)
		importGoals(visitId, newPatientId, newVisitId, userFullName);

    	// 19. Referral (PARTY_REFER)
		importReferrals(visitId, newPatientId, newVisitId, doctorPartyId);
		
    	// 20. Physical Examination (HEALTH_CARE_PHYSICAL_EXAMINATION)
    	importPhysicalExamination(visitId, newPatientId, newVisitId, userFullName);

    	importAttachments(visitId, newVisitId, userFullName);
    	
    	importAlerts(visitId, newPatientId, newVisitId);
    	
    	importAmendments(visitId, newPatientId, newVisitId, userFullName);
    	// Note: Forms, Documents/Attach Files require special handling for file uploads and MongoDB integration
    	// These would need to be handled separately with proper file copying logic
	}
    
    private void importVitals(String visitId, String newPatientId, String newVisitId, String doctorPartyId, String userFullName) {
    	List<HealthCareLaboratory> labs =  new ArrayList<>();
    	List<HealthCareResults> results =  new ArrayList<>();
    	healthCareLaboratoryRepository.findAllByHealthCareVisitId(visitId).forEach(laboratory -> {
    		String laboratoryId = commonService.getNextSequenceValue("HEALTH_CARE_LABORATORY");
			HealthCareLaboratory lab = new HealthCareLaboratory();
			lab.setHealthCareLaboratoryId(laboratoryId);
			lab.setHealthCareVisitId(newVisitId);
			lab.setPartyId(newPatientId);
			lab.setDoctorPartyId(doctorPartyId);
			lab.setFromDate(laboratory.getFromDate());
			lab.setTestOrder(laboratory.getTestOrder());
			lab.setUserType(userType);
			lab.setUserFullname(userFullName);
			labs.add(lab);
			
			healthCareResultsRepository.findAllByHealthCareLaboratoryId(laboratory.getHealthCareLaboratoryId()).forEach(result -> {
	    		String resultId = commonService.getNextSequenceValue("HEALTHCARE_TEST_RESULT_ID");
	    		HealthCareResults newResult = new HealthCareResults();
	    		newResult.setHealthCareLaboratoryId(laboratoryId);
	    		newResult.setHealthCareResultId(resultId);
	    		newResult.setHealthCareVisitId(newVisitId);
	    		newResult.setPartyId(newPatientId);
	    		newResult.setResultLoincNum(result.getResultLoincNum());
	    		newResult.setDescription(result.getDescription());
	    		newResult.setShortDescription(result.getShortDescription());
	    		newResult.setResult(result.getResult());
	    		newResult.setAbnormal(result.getAbnormal());
	    		newResult.setResultUnit(result.getResultUnit());
	    		newResult.setReferenceRange(result.getReferenceRange());
	    		newResult.setTestOrder(result.getTestOrder());
	    		newResult.setFromDate(result.getFromDate());
	    		newResult.setUserType(userType);
	    		newResult.setUserFullName(userFullName);
	            results.add(newResult);
			});
    	});
    	if (!Utils.isEmpty(labs)) {
            healthCareLaboratoryRepository.saveAll(labs);
    	}
    	if (!Utils.isEmpty(results)) {
			healthCareResultsRepository.saveAll(results);
		}
    }
    
    private void importVisitReason(String visitId, String newVisitId, String userFullName) {
		healthCareVisitReasonRepository.findByVisit_HealthCareVisitId(visitId).ifPresent(visitReason -> {
			String visitReasonId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON");
			HealthCareVisitReason newVisitReason = new HealthCareVisitReason();
			newVisitReason.setId(visitReasonId);
			HealthCareVisit visit = new HealthCareVisit();
			visit.setHealthCareVisitId(newVisitId);
			newVisitReason.setVisit(visit);
			newVisitReason.setDescription(visitReason.getDescription());
			newVisitReason.setTriage(visitReason.getTriage());
			newVisitReason.setTriageDesc(visitReason.getTriageDesc());
			newVisitReason.setHistoryOfPresentIllness(visitReason.getHistoryOfPresentIllness());
			newVisitReason.setUserFullName(userFullName);
			healthCareVisitReasonRepository.save(newVisitReason);
		});
	}

	private void importROS(String visitId, String newPatientId, String newVisitId, String doctorPartyId, String userFullName) {
		List<HealthCareMedicalIssues> medicalIssues = new ArrayList<>();
		healthCareMedicalIssuesRepository.findByHealthCareVisitId(visitId).stream().findFirst().ifPresent(medicalIssue -> {
			String medicalIssueId = commonService.getNextSequenceValue("MEDICAL_ISSUE_ID");
			HealthCareMedicalIssues newMedicalIssue = new HealthCareMedicalIssues();
			newMedicalIssue.setMedicalIssueId(medicalIssueId);
			newMedicalIssue.setHealthCareVisitId(newVisitId);
			newMedicalIssue.setPatientPartyId(newPatientId);
			newMedicalIssue.setDoctorPartyId(doctorPartyId);
			newMedicalIssue.setGeneralIssues(medicalIssue.getGeneralIssues());
			newMedicalIssue.setSkinIssues(medicalIssue.getSkinIssues());
			newMedicalIssue.setHeentIssues(medicalIssue.getHeentIssues());
			newMedicalIssue.setCardiovascularIssues(medicalIssue.getCardiovascularIssues());
			newMedicalIssue.setRespiratoryIssues(medicalIssue.getRespiratoryIssues());
			newMedicalIssue.setGastrointestinalIssues(medicalIssue.getGastrointestinalIssues());
			newMedicalIssue.setGenitourinaryIssues(medicalIssue.getGenitourinaryIssues());
			newMedicalIssue.setMusculoskeletalIssues(medicalIssue.getMusculoskeletalIssues());
			newMedicalIssue.setNeurologicalIssues(medicalIssue.getNeurologicalIssues());
			newMedicalIssue.setPsychiatricIssues(medicalIssue.getPsychiatricIssues());
			newMedicalIssue.setEndocrineIssues(medicalIssue.getEndocrineIssues());
			newMedicalIssue.setHematologicIssues(medicalIssue.getHematologicIssues());
			newMedicalIssue.setUserFullName(userFullName);
			medicalIssues.add(newMedicalIssue);
		});
		if (!Utils.isEmpty(medicalIssues)) {
			healthCareMedicalIssuesRepository.saveAll(medicalIssues);
		}
	}

	private void importClinicalHistory(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareClinicalHistory> clinicalHistories = new ArrayList<>();
		healthCareClinicalHistoryRepository.findAllByHealthCareVisitId(visitId).forEach(clinicalHistory -> {
			String clinicalHistoryId = commonService.getNextSequenceValue("HEALTH_CARE_CLINICAL_HISTORY");
			HealthCareClinicalHistory newClinicalHistory = new HealthCareClinicalHistory();
			newClinicalHistory.setHealthCareClinicalHistoryId(clinicalHistoryId);
			newClinicalHistory.setHealthCareVisitId(newVisitId);
			newClinicalHistory.setPartyId(newPatientId);
			newClinicalHistory.setHistoryOfPresentIllness(clinicalHistory.getHistoryOfPresentIllness());
			newClinicalHistory.setPastClinicalHistory(clinicalHistory.getPastClinicalHistory());
			newClinicalHistory.setProblemHistory(clinicalHistory.getProblemHistory());
			newClinicalHistory.setHospitalization(clinicalHistory.getHospitalization());
			newClinicalHistory.setSurgicalHistory(clinicalHistory.getSurgicalHistory());
			newClinicalHistory.setMedicationHistory(clinicalHistory.getMedicationHistory());
			newClinicalHistory.setUserType(userType);
			newClinicalHistory.setUserFullName(userFullName);
			clinicalHistories.add(newClinicalHistory);
		});
		if (!Utils.isEmpty(clinicalHistories)) {
			healthCareClinicalHistoryRepository.saveAll(clinicalHistories);
		}
	}

	private void importVaccines(String visitId, String newPatientId, String newVisitId, String doctorPartyId, String userFullName) {
		List<HealthCareVaccine> vaccines = new ArrayList<>();
		healthCareVaccineRepository.findByHealthCareVisitId(visitId).forEach(vaccine -> {
			String vaccineId = commonService.getNextSequenceValue("HEALTH_CARE_VACCINE");
			HealthCareVaccine newVaccine = new HealthCareVaccine();
			newVaccine.setHealthCareVaccineId(vaccineId);
			newVaccine.setPartyId(newPatientId);
			newVaccine.setHealthCareVisitId(newVisitId);
			newVaccine.setCvxCode(vaccine.getCvxCode());
			newVaccine.setDescription(vaccine.getDescription());
			newVaccine.setVaccineName(vaccine.getVaccineName());
			newVaccine.setDosage(vaccine.getDosage());
			newVaccine.setAdministrationRoute(vaccine.getAdministrationRoute());
			newVaccine.setManufacturingDate(vaccine.getManufacturingDate());
			newVaccine.setExpiryDate(vaccine.getExpiryDate());
			newVaccine.setNotes(vaccine.getNotes());
			newVaccine.setBatchNo(vaccine.getBatchNo());
			newVaccine.setDoctorPartyId(doctorPartyId);
			newVaccine.setStatus(vaccine.getStatus());
			newVaccine.setVaccineDate(vaccine.getVaccineDate());
			newVaccine.setReminderDate(vaccine.getReminderDate());
			newVaccine.setUserFullName(userFullName);
			vaccines.add(newVaccine);
		});
		if (!Utils.isEmpty(vaccines)) {
			healthCareVaccineRepository.saveAll(vaccines);
		}
	}

	private void importSocialHistory(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareSocial> socials = new ArrayList<>();
		healthCareSocialRepository.findAllByHealthCareVisitId(visitId).forEach(social -> {
			String socialId = commonService.getNextSequenceValue("HEALTH_CARE_SOCIAL");
			HealthCareSocial newSocial = new HealthCareSocial();
			newSocial.setHealthCareSocialId(socialId);
			newSocial.setHealthCareVisitId(newVisitId);
			newSocial.setPartyId(newPatientId);
			newSocial.setHabitType(social.getHabitType());
			newSocial.setDescription(social.getDescription());
			newSocial.setSnomedCt(social.getSnomedCt());
			newSocial.setFromDate(social.getFromDate());
			newSocial.setThruDate(social.getThruDate());
			newSocial.setUserFullName(userFullName);
			socials.add(newSocial);
		});
		if (!Utils.isEmpty(socials)) {
			healthCareSocialRepository.saveAll(socials);
		}
	}

	private void importImplantableDevices(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareImplantableDevices> devices = new ArrayList<>();
		healthCareImplantableDevicesRepository.findByHealthCareVisitId(visitId).forEach(device -> {
			String deviceId = commonService.getNextSequenceValue("HEALTH_CARE_IMPLANTABLE_DEVICES");
			HealthCareImplantableDevices newDevice = new HealthCareImplantableDevices();
			newDevice.setHealthCareDeviceId(deviceId);
			newDevice.setHealthCareVisitId(newVisitId);
			newDevice.setPartyId(newPatientId);
			newDevice.setFromDate(device.getFromDate());
			newDevice.setUdi(device.getUdi());
			newDevice.setUdiJson(device.getUdiJson());
			newDevice.setDiJson(device.getDiJson());
			newDevice.setDeviceNotes(device.getDeviceNotes());
			newDevice.setStatus(device.getStatus());
			newDevice.setManufactureDate(device.getManufactureDate());
			newDevice.setExpirationDate(device.getExpirationDate());
			newDevice.setUpdatedTimestamp(Utils.getSQLTimestamp());
			newDevice.setUserType(userType);
			newDevice.setUserFullName(userFullName);
			devices.add(newDevice);
		});
		if (!Utils.isEmpty(devices)) {
			healthCareImplantableDevicesRepository.saveAll(devices);
		}
	}

	private void importSymptoms(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareSymptom> symptoms = new ArrayList<>();
		healthCareSymptomRepository.findAllByHealthCareVisitId(visitId).forEach(symptom -> {
			String symptomId = commonService.getNextSequenceValue("HEALTH_CARE_SYMPTOM");
			HealthCareSymptom newSymptom = new HealthCareSymptom();
			newSymptom.setHealthCareSymptomId(symptomId);
			newSymptom.setIcd10CmId(symptom.getIcd10CmId());
			newSymptom.setPatient(commonService.fetchPatient(newPatientId));
			newSymptom.setFromDate(symptom.getFromDate());
			newSymptom.setShortDescription(symptom.getShortDescription());
			newSymptom.setDescription(symptom.getDescription());
			newSymptom.setDurationDays(symptom.getDurationDays());
			newSymptom.setUserFullName(userFullName);
			symptoms.add(newSymptom);
		});
		if (!Utils.isEmpty(symptoms)) {
			healthCareSymptomRepository.saveAll(symptoms);
		}

		List<HealthCareVisitReason> visitReasons = new ArrayList<>();
		for (HealthCareSymptom symptom : symptoms) {
			HealthCareVisitReason healthCareVisitReason = new HealthCareVisitReason();
        	String healthCareVisitReasonId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON");
        	healthCareVisitReason.setId(healthCareVisitReasonId);	
        	healthCareVisitReason.setSymptom(symptom);
        	HealthCareVisit healthCareVisit = new HealthCareVisit();
        	healthCareVisit.setHealthCareVisitId(newVisitId);
        	healthCareVisitReason.setVisit(healthCareVisit);
        	visitReasons.add(healthCareVisitReason);
		}
		if (!Utils.isEmpty(visitReasons)) {
        	healthCareVisitReasonRepository.saveAll(visitReasons);
		}
	}

	private void importAllergies(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareAllergy> allergies = new ArrayList<>();
		healthCareAllergyRepository.findAllByHealthCareVisit_healthCareVisitId(visitId).forEach(allergy -> {
			String allergyId = commonService.getNextSequenceValue("HEALTH_CARE_ALLERGY");
			HealthCareAllergy newAllergy = new HealthCareAllergy();
			newAllergy.setHealthCareAllergyId(allergyId);
			newAllergy.setAllergyType(allergy.getAllergyType());
			newAllergy.setAllergen(allergy.getAllergen());
			newAllergy.setRxnorm(allergy.getRxnorm());
			newAllergy.setSnomedCt(allergy.getSnomedCt());
			newAllergy.setPatient(commonService.fetchPatient(newPatientId));
			newAllergy.setHealthCareVisit(commonService.fetchHealthCareVisit(newVisitId));
			newAllergy.setReaction(allergy.getReaction());
			newAllergy.setSeverity(allergy.getSeverity());
			newAllergy.setOnSet(allergy.getOnSet());
			newAllergy.setDescription(allergy.getDescription());
			newAllergy.setShortDescription(allergy.getShortDescription());
			newAllergy.setStatus(allergy.getStatus());
			newAllergy.setUpdatedTimestamp(Utils.getSQLTimestamp());
			newAllergy.setUserType(userType);
			newAllergy.setUserFullName(userFullName);
			allergies.add(newAllergy);
		});
		if (!Utils.isEmpty(allergies)) {
			healthCareAllergyRepository.saveAll(allergies);
		}
	}

	private void importProcedures(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareDelivery> deliverys = new ArrayList<>();
		List<HealthCareProcedure> procedures = new ArrayList<>();
		healthCareProcedureRepository.findAllByHealthCareVisitId(visitId).forEach(procedure -> {
			String procedureId = commonService.getNextSequenceValue("HEALTH_CARE_PROCEDURE");
			String deliveryId = commonService.getNextSequenceValue("HEALTH_CARE_DELIVERY");
			
			healthCareDeliveryRepository.findById(procedure.getHealthCareDeliveryId()).ifPresent(delivery -> {
				HealthCareDelivery newDelivery = new HealthCareDelivery();
				newDelivery.setId(deliveryId);
				newDelivery.setHealthCareVisitId(newVisitId);
				newDelivery.setPatientId(newPatientId);
				newDelivery.setFromDate(delivery.getFromDate());
				deliverys.add(newDelivery);
			});

			HealthCareProcedure newProcedure = new HealthCareProcedure();
			newProcedure.setHealthCareProcedureId(procedureId);
			newProcedure.setHealthCareDeliveryId(deliveryId);
			newProcedure.setIcd10PcsId(procedure.getIcd10PcsId());
			newProcedure.setCptId(procedure.getCptId());
			newProcedure.setHcpcsId(procedure.getHcpcsId());
			newProcedure.setSnomedCt(procedure.getSnomedCt());
			newProcedure.setShortDescription(procedure.getShortDescription());
			newProcedure.setProcedureCode(procedure.getProcedureCode());
			if(!Utils.isEmpty(procedure.getProcedureCodeId())) {
				if(Utils.isEmpty(procedure.getShortDescription())) {
					hospitalProcedureCodeRepos.findById(procedure.getProcedureCodeId()).ifPresent(code -> {
						newProcedure.setShortDescription(code.getShortDescription());
					});
				} else {
					newProcedure.setShortDescription(procedure.getShortDescription());
				}
				newProcedure.setProcedureCode(null);
			}
			newProcedure.setProcedureCodeId(null);
			newProcedure.setPrice(procedure.getPrice());
			newProcedure.setFromDate(procedure.getFromDate());
			newProcedure.setDescription(procedure.getDescription());
			newProcedure.setStatus(procedure.getStatus());
			newProcedure.setUpdatedTimestamp(procedure.getUpdatedTimestamp());
			newProcedure.setUserType(userType);
			newProcedure.setUserFullname(userFullName);
			procedures.add(newProcedure);
		});
		if(!Utils.isEmpty(deliverys)) {
			healthCareDeliveryRepository.saveAll(deliverys);
		}
		if (!Utils.isEmpty(procedures)) {
			healthCareProcedureRepository.saveAll(procedures);
		}
	}

	private void importTreatmentPlan(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareDirectives> directives = new ArrayList<>();
		healthCareDirectivesRepository.findAllByHealthCareVisitId(visitId).forEach(directive -> {
			String directiveId = commonService.getNextSequenceValue("HEALTH_CARE_DIRECTIVES");
			HealthCareDirectives newDirective = new HealthCareDirectives();
			newDirective.setHealthCareDirectiveId(directiveId);
			newDirective.setHealthCareVisitId(newVisitId);
			newDirective.setPartyId(newPatientId);
			newDirective.setModuleType(directive.getModuleType());
			newDirective.setDescription(directive.getDescription());
			newDirective.setUserType(userType);
			newDirective.setUserFullname(userFullName);
			directives.add(newDirective);
		});
		if (!Utils.isEmpty(directives)) {
			healthCareDirectivesRepository.saveAll(directives);
		}
	}

	private void importFamilyHealth(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareFamily> families = new ArrayList<>();
		healthCareFamilyRepository.findAllByHealthCareVisitId(visitId).forEach(family -> {
			String familyId = commonService.getNextSequenceValue("HEALTH_CARE_FAMILY_PATIENT");
			HealthCareFamily newFamily = new HealthCareFamily();
			newFamily.setHealthCareFamilyId(familyId);
			newFamily.setHealthCareVisitId(newVisitId);
			newFamily.setPatientPartyId(newPatientId);
			newFamily.setRelationship(family.getRelationship());
			newFamily.setIcd10CmId(family.getIcd10CmId());
			newFamily.setSnomedCt(family.getSnomedCt());
			newFamily.setShortDescription(family.getShortDescription());
			newFamily.setDescription(family.getDescription());
			newFamily.setUserFullName(userFullName);
			families.add(newFamily);
		});
		if (!Utils.isEmpty(families)) {
			healthCareFamilyRepository.saveAll(families);
		}
	}

	private void importStatus(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareStatus> statuses = new ArrayList<>();
		healthCareStatusRepository.findAllByHealthCareVisitId(visitId).forEach(status -> {
			String statusId = commonService.getNextSequenceValue("HEALTH_CARE_STATUS");
			HealthCareStatus newStatus = new HealthCareStatus();
			newStatus.setHealthCareStatusId(statusId);
			newStatus.setPartyId(newPatientId);
			newStatus.setHealthCareVisitId(newVisitId);
			newStatus.setBarthelScore(status.getBarthelScore());
			newStatus.setMmseScore(status.getMmseScore());
			newStatus.setModuleType(status.getModuleType());
			newStatus.setSnomedCt(status.getSnomedCt());
			newStatus.setDescription(status.getDescription());
			newStatus.setUserType(userType);
			newStatus.setPhysicalNotes(status.getPhysicalNotes());
			newStatus.setMentalNotes(status.getMentalNotes());
			newStatus.setFromDate(status.getFromDate());
			newStatus.setUpdatedTimestamp(Utils.getSQLTimestamp());
			newStatus.setUserFullName(userFullName);
			statuses.add(newStatus);
		});
		if (!Utils.isEmpty(statuses)) {
			healthCareStatusRepository.saveAll(statuses);
		}
	}

	private void importProblemsAndAssessment(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareDiagnosis> problems = new ArrayList<>();
		healthCareDiagnosisRepository.findAllByHealthCareVisitId(visitId).forEach(diagnosis -> {
			String diagnosisId = commonService.getNextSequenceValue("HEALTH_CARE_DIAGNOSIS");

			HealthCareDiagnosis newDiagnosis = new HealthCareDiagnosis();
			newDiagnosis.setHealthCareDiagnosisId(diagnosisId);
			newDiagnosis.setIcd10CmId(diagnosis.getIcd10CmId());
			newDiagnosis.setSnomedCt(diagnosis.getSnomedCt());
			newDiagnosis.setShortDescription(diagnosis.getShortDescription());
			newDiagnosis.setDescription(diagnosis.getDescription());
			newDiagnosis.setStatus(diagnosis.getStatus());
			newDiagnosis.setFromDate(diagnosis.getFromDate());
			newDiagnosis.setUpdatedTimestamp(diagnosis.getUpdatedTimestamp());
			newDiagnosis.setUserType(userType);
			newDiagnosis.setUserFullname(userFullName);
			newDiagnosis.setPatient(commonService.fetchPatient(newPatientId));
			problems.add(newDiagnosis);
		});
		if (!Utils.isEmpty(problems)) {
			healthCareDiagnosisRepository.saveAll(problems);
		}
		
		List<HealthCareVisitReason> visitReasons = new ArrayList<>();
		for (HealthCareDiagnosis problem : problems) {
			HealthCareVisitReason healthCareVisitReason = new HealthCareVisitReason();
        	String healthCareVisitReasonId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON");
        	healthCareVisitReason.setId(healthCareVisitReasonId);	
        	healthCareVisitReason.setDiagnosis(problem);
        	HealthCareVisit healthCareVisit = new HealthCareVisit();
        	healthCareVisit.setHealthCareVisitId(newVisitId);
        	healthCareVisitReason.setVisit(healthCareVisit);
        	visitReasons.add(healthCareVisitReason);
		}
		if (!Utils.isEmpty(visitReasons)) {
        	healthCareVisitReasonRepository.saveAll(visitReasons);
		}
	}

	private void importMedications(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareDelivery> deliveries = new ArrayList<>();
		List<HealthCareDrug> drugs = new ArrayList<>();
		List<HealthCareDrugOrder> drugOrders = new ArrayList<>();
		healthCareDrugOrderRepository.findByHealthCareVisit_healthCareVisitId(visitId).forEach(order -> {
			String orderId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ORDER");
			HealthCareDrugOrder newOrder = new HealthCareDrugOrder();
			newOrder.setHealthCareDrugOrderId(orderId);
        	HealthCareVisit healthCareVisit = new HealthCareVisit();
        	healthCareVisit.setHealthCareVisitId(newVisitId);
			newOrder.setHealthCareVisit(healthCareVisit);
			newOrder.setStatus(order.getStatus());
			newOrder.setFromDate(order.getFromDate());
			newOrder.setThruDate(order.getThruDate());
			drugOrders.add(newOrder);
			
			healthCareDeliveryRepository.findAllByVisitId(visitId).forEach(delivery -> {
				String newDeliveryId = commonService.getNextSequenceValue("HEALTH_CARE_DELIVERY");
				HealthCareDelivery newDelivery = new HealthCareDelivery();
				newDelivery.setId(newDeliveryId);
				newDelivery.setHealthCareVisitId(newVisitId);
				newDelivery.setPatientId(newPatientId);
				newDelivery.setFromDate(delivery.getFromDate());
				newDelivery.setHealthCareDrugOrder(order);
				deliveries.add(newDelivery);

				healthCareDrugRepository.findAllByHealthCareDeliveryId(delivery.getId()).forEach(drug -> {
					String drugId = commonService.getNextSequenceValue("HEALTH_CARE_DRUG_ID");
					HealthCareDrug newDrug = new HealthCareDrug();
					newDrug.setHealthCareDrugId(drugId);
					newDrug.setHealthCareDeliveryId(newDeliveryId);
					newDrug.setRxNorm(drug.getRxNorm());
					newDrug.setDrugName(drug.getDrugName());
					newDrug.setDispQuantity(drug.getDispQuantity());
					newDrug.setStrength(drug.getStrength());
					newDrug.setSigDirections(drug.getSigDirections());
					newDrug.setRefills(drug.getRefills());
					newDrug.setDaysSupplied(drug.getDaysSupplied());
					newDrug.setThruDate(drug.getThruDate());
					newDrug.setUpdatedTimestamp(drug.getUpdatedTimestamp());
					newDrug.setUserType(userType);
					newDrug.setUserFullName(userFullName);
					newDrug.setNotes(drug.getNotes());
					newDrug.setStartDate(drug.getStartDate());
					newDrug.setEndDate(drug.getEndDate());
					newDrug.setShortDescription(drug.getShortDescription());
					if(CurrentUserUtils.getPlan().contains("ENTERPRISE")) {
						newDrug.setRefillsReminderDate1(drug.getRefillsReminderDate1());
						newDrug.setRefillsReminderDate2(drug.getRefillsReminderDate2());
						newDrug.setRefillsReminderDate3(drug.getRefillsReminderDate3());
						newDrug.setRefillsReminderDate4(drug.getRefillsReminderDate4());
						newDrug.setRefillsReminderDate5(drug.getRefillsReminderDate5());
					}
					drugs.add(newDrug);
				});
			});
		});
		if (!Utils.isEmpty(drugOrders)) {
			healthCareDrugOrderRepository.saveAll(drugOrders);
		}
		if (!Utils.isEmpty(deliveries)) {
			healthCareDeliveryRepository.saveAll(deliveries);
		}
		if (!Utils.isEmpty(drugs)) {
			healthCareDrugRepository.saveAll(drugs);
		}
	}

	private void importLabTestOrders(String visitId, String newVisitId, String newPatientId, String doctorPartyId, String userFullName) {
		List<HealthCareLabTestOrder> labTestOrders = new ArrayList<>();
		List<HealthCareLaboratory> laboratories = new ArrayList<>();

		healthCareLaboratoryRepository.findLabsByHealthCareVisitId(visitId).forEach(lab -> {
			String labOrderId = commonService.getNextSequenceValue("HEALTH_CARE_LAB_TEST_ORDER");
			String labId = commonService.getNextSequenceValue("HEALTH_CARE_LABORATORY");

			healthCareLabTestOrderRepository.findAllByHealthCareVisitId(visitId).forEach(labOrder -> {
				HealthCareLabTestOrder newLabOrder = new HealthCareLabTestOrder();
				newLabOrder.setHealthCareLabTestOrderId(labOrderId);
				newLabOrder.setHealthCareVisitId(newVisitId);
				newLabOrder.setFromDate(labOrder.getFromDate());
				newLabOrder.setStatus(labOrder.getStatus());
				newLabOrder.setUserFullname(userFullName);
				labTestOrders.add(newLabOrder);
			});
			
			HealthCareLaboratory newLab = new HealthCareLaboratory();
			newLab.setHealthCareLaboratoryId(labId);
			newLab.setHealthCareVisitId(newVisitId);
			newLab.setHealthCareLabTestOrderId(labOrderId);
			newLab.setPartyId(newPatientId);
			newLab.setDoctorPartyId(doctorPartyId);
			newLab.setFromDate(lab.getFromDate());
			newLab.setUserType(userType);
			newLab.setUserFullname(userFullName);
			newLab.setStatus(lab.getStatus());
			newLab.setUpdatedTimestamp(lab.getUpdatedTimestamp());
			newLab.setLoincNum(lab.getLoincNum());
			newLab.setDescription(lab.getDescription());
			newLab.setShortDescription(lab.getShortDescription());
			newLab.setDiagnosticImage(lab.getDiagnosticImage());
			newLab.setPrice(lab.getPrice());
			newLab.setTestCode(lab.getTestCode());
			laboratories.add(newLab);
		});	
			
		if (!Utils.isEmpty(labTestOrders)) {
			healthCareLabTestOrderRepository.saveAll(labTestOrders);
		}
		if (!Utils.isEmpty(laboratories)) {
			healthCareLaboratoryRepository.saveAll(laboratories);
		}
	}

	private void importPhysicalExamination(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCarePhysicalExamination> physicalExaminations = new ArrayList<>();
		List<DataResource> dataResources = new ArrayList<>();
		healthCarePhysicalExaminationRepository.findAllByHealthCareVisitId(visitId).forEach(physicalExam -> {
			AtomicReference<String> dataResourceIdRef = new AtomicReference<>(physicalExam.getDataResourceId());
            
            if(!Utils.isEmpty(physicalExam.getDataResourceId())) {
                dataResourceRepository.findById(physicalExam.getDataResourceId()).ifPresent(existingDataResource -> {
                	String dataResourceId = commonService.getNextSequenceValue("DATA_RESOURCE_ID");
                	DataResource newDataResource = new DataResource();
    				newDataResource.setDataResourceId(dataResourceId);
    				newDataResource.setDataResourceTypeId(existingDataResource.getDataResourceTypeId());
    				newDataResource.setObjectInfo(existingDataResource.getObjectInfo());
    				newDataResource.setCreatedDate(existingDataResource.getCreatedDate());
    				dataResources.add(newDataResource);
    				dataResourceIdRef.set(dataResourceId);
    			});
			}
			
			String physicalExamId = commonService.getNextSequenceValue("HEALTH_CARE_IMAGE_DATA_RESOURCE");
			HealthCarePhysicalExamination newPhysicalExam = new HealthCarePhysicalExamination();
			newPhysicalExam.setImageId(physicalExamId);
			newPhysicalExam.setDataResourceId(dataResourceIdRef.get());
			newPhysicalExam.setHealthCareVisitId(newVisitId);
			newPhysicalExam.setPatientPartyId(newPatientId);
			newPhysicalExam.setPartyIdFrom(CurrentUserUtils.getGrandParentId());
			newPhysicalExam.setType(physicalExam.getType());
			newPhysicalExam.setUserFullName(userFullName);
			newPhysicalExam.setPhysicalFinding(physicalExam.getPhysicalFinding());
			newPhysicalExam.setPhysicalNotes(physicalExam.getPhysicalNotes());
			newPhysicalExam.setBodyPart(physicalExam.getBodyPart());
			newPhysicalExam.setFromDate(physicalExam.getFromDate());
			newPhysicalExam.setFileName(physicalExam.getFileName());
			newPhysicalExam.setHashValue(physicalExam.getHashValue());
			newPhysicalExam.setFileSize(physicalExam.getFileSize());
			physicalExaminations.add(newPhysicalExam);
		});
		if (!Utils.isEmpty(dataResources)) {
			dataResourceRepository.saveAll(dataResources);
		}
		if (!Utils.isEmpty(physicalExaminations)) {
			healthCarePhysicalExaminationRepository.saveAll(physicalExaminations);
		}
	}

	private void importNotes(String visitId, String newPatientId, String newVisitId, String userFullName) {
    	List<HealthCareDelivery> deliveries = new ArrayList<>();
		healthCareDeliveryRepository.findAllByHealthCareVisitId(visitId).forEach(delivery -> {
    		String deliveryNotesId = commonService.getNextSequenceValue("HEALTH_CARE_DELIVERY");
    		HealthCareDelivery deliveryNotes = new HealthCareDelivery();
    		deliveryNotes.setId(deliveryNotesId);
    		deliveryNotes.setHealthCareVisitId(newVisitId);
    		deliveryNotes.setPatientId(newPatientId);
    		deliveryNotes.setFromDate(delivery.getFromDate());
    		deliveryNotes.setDeliveryNotes(delivery.getDeliveryNotes());
    		deliveryNotes.setUserType(userType);
    		deliveryNotes.setUserFullName(userFullName);
    		deliveries.add(deliveryNotes);
    	});
		if (!Utils.isEmpty(deliveries)) {
			healthCareDeliveryRepository.saveAll(deliveries);
		}
	}

	private void importGoals(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareGoals> goals = new ArrayList<>();
		healthCareGoalsRepository.findAllByHealthCareVisitId(visitId).forEach(goal -> {
			String goalId = commonService.getNextSequenceValue("HEALTH_CARE_GOALS");
			HealthCareGoals newGoal = new HealthCareGoals();
			newGoal.setHealthCareGoalId(goalId);
			newGoal.setHealthCareVisitId(newVisitId);
			newGoal.setPartyId(newPatientId);
			newGoal.setGoals(goal.getGoals());
			newGoal.setUserType(userType);
			newGoal.setUserFullName(userFullName);
			newGoal.setStatus(goal.getStatus());
			newGoal.setUpdatedTimestamp(goal.getUpdatedTimestamp());
			newGoal.setFromDate(goal.getFromDate());
			newGoal.setThruDate(goal.getThruDate());
			goals.add(newGoal);
		});
		if (!Utils.isEmpty(goals)) {
			healthCareGoalsRepository.saveAll(goals);
		}
	}

	private void importReferrals(String visitId, String newPatientId, String newVisitId, String userFullName) {
    	List<PartyRefer> referrals = new ArrayList<>();
		healthCareReferRepository.findByHealthCareVisitId(visitId).forEach(refer -> {
    		String referId = commonService.getNextSequenceValue("PARTY_REFER");
            PartyRefer partyRefer = new PartyRefer();
            partyRefer.setReferId(referId);
            partyRefer.setPartyId(newPatientId);
            partyRefer.setReferredByPartyId(refer.getReferredByPartyId());
            partyRefer.setReferredToPartyId(refer.getReferredToPartyId());
            partyRefer.setHealthCareVisitId(newVisitId);
            partyRefer.setName(refer.getName());
            partyRefer.setEmail(refer.getEmail());
            partyRefer.setPhone(refer.getPhone());
            partyRefer.setMobileCountryCode(refer.getMobileCountryCode());
            partyRefer.setCountryCode(refer.getCountryCode());
            partyRefer.setNotes(refer.getNotes());
            partyRefer.setFromTime(refer.getFromTime());
            partyRefer.setUserFullName(userFullName);
            referrals.add(partyRefer);
    	});
		if (!Utils.isEmpty(referrals)) {
			healthCareReferRepository.saveAll(referrals);
		}
	}
	
	private void importAttachments(String visitId, String newVisitId, String userFullName) {
		List<HealthCarePartyImageDataResource> attachments = new ArrayList<>();
		List<DataResource> dataResources = new ArrayList<>();
		healthCarePartyImageDataResourceRepo.findAllByHealthCareVisitId(visitId).forEach(attachment -> {
			String attachmentId = commonService.getNextSequenceValue("HEALTH_CARE_IMAGE_DATA_RESOURCE");
			AtomicReference<String> dataResourceIdRef = new AtomicReference<>(attachment.getDataResourceId());

			if(!Utils.isEmpty(attachment.getType()) && !"weblink".equalsIgnoreCase(attachment.getType())) { 
				String dataResourceId = commonService.getNextSequenceValue("DATA_RESOURCE_ID");
				dataResourceRepository.findById(attachment.getDataResourceId()).ifPresent(existingDataResource -> {
					DataResource newDataResource = new DataResource();
					newDataResource.setDataResourceId(dataResourceId);
					newDataResource.setDataResourceTypeId(existingDataResource.getDataResourceTypeId());
					newDataResource.setObjectInfo(existingDataResource.getObjectInfo());
					newDataResource.setCreatedDate(existingDataResource.getCreatedDate());
					dataResources.add(newDataResource);
					dataResourceIdRef.set(dataResourceId);
				});
			}
			HealthCarePartyImageDataResource newAttachment = new HealthCarePartyImageDataResource();
			newAttachment.setImageId(attachmentId);
			newAttachment.setHealthCareVisitId(newVisitId);
			newAttachment.setDataResourceId(dataResourceIdRef.get());
			newAttachment.setFileDesc(attachment.getFileDesc());
			newAttachment.setReportType(attachment.getReportType());
			newAttachment.setType(attachment.getType());
			newAttachment.setUserFullName(userFullName);
			newAttachment.setSource(attachment.getSource());
			newAttachment.setFromDate(attachment.getFromDate());
			newAttachment.setFileName(attachment.getFileName());
			newAttachment.setHashValue(attachment.getHashValue());
			newAttachment.setFileSize(attachment.getFileSize());
			attachments.add(newAttachment);
		});
		if (!Utils.isEmpty(dataResources)) {
			dataResourceRepository.saveAll(dataResources);
		}
		if (!Utils.isEmpty(attachments)) {
			healthCarePartyImageDataResourceRepo.saveAll(attachments);
		}
	}
	
	private void importAlerts(String visitId, String newPatientId, String newVisitId) {
		List<HealthCareAlert> alerts = new ArrayList<>();
		healthCareAlertRepository.findByHealthCareVisitId(visitId).forEach(alert -> {
			String alertId = commonService.getNextSequenceValue("HEALTH_CARE_ALERT");
			HealthCareAlert newAlert = new HealthCareAlert();
			newAlert.setHealthCareAlertId(alertId);
			newAlert.setHealthCareVisitId(newVisitId);
			newAlert.setFromDate(alert.getFromDate());
			newAlert.setThruDate(alert.getThruDate());
			newAlert.setPatient(commonService.fetchPatient(newPatientId));
			newAlert.setAlert(alert.getAlert());
			newAlert.setVisibility(alert.getVisibility());
			newAlert.setVisibilityPartyId(CurrentUserUtils.getPartyId());
			alerts.add(newAlert);
		});
		if (!Utils.isEmpty(alerts)) {
			healthCareAlertRepository.saveAll(alerts);
		}
	}
	
	private void importAmendments(String visitId, String newPatientId, String newVisitId, String userFullName) {
		List<HealthCareAmendment> amendments = new ArrayList<>();
		healthCareAmendmentRepository.findByHealthCareVisitId(visitId).forEach(amendment -> {
			String amendmentId = commonService.getNextSequenceValue("HEALTH_CARE_AMENDMENT");
			HealthCareAmendment newAmendment = new HealthCareAmendment();
			newAmendment.setHealthCareAmendmentId(amendmentId);
			newAmendment.setHealthCareVisitId(newVisitId);
			newAmendment.setPartyId(newPatientId);
			newAmendment.setSource(amendment.getSource());
			newAmendment.setNotes(amendment.getNotes());
			newAmendment.setStatus(amendment.getStatus());
			newAmendment.setReason(amendment.getReason());
			newAmendment.setUserType(userType);
			newAmendment.setUserFullname(userFullName);
	        amendments.add(newAmendment);
		});
    	if (!Utils.isEmpty(amendments)) {
    		healthCareAmendmentRepository.saveAll(amendments);
		}
	}
    
    private void importEHRSpecialtyModules(String visitId, String newPatientId, String newVisitId, String doctorPartyId) {
    	// Implementation for importing specialty health records

    	// 1. Cardiology
    	healthCareCardiologyRepository.findByHealthCareVisitId(visitId).ifPresent(cardiology -> {
		    String cardiologyId = commonService.getNextSequenceValue("HEALTH_CARE_CARDIOLOGY");
		    HealthCareCardiology newCardiology = new HealthCareCardiology();
		    newCardiology.setHealthCareCardiologyId(cardiologyId);
		    newCardiology.setHealthCareVisitId(newVisitId);
		    newCardiology.setPartyId(newPatientId);
		    newCardiology.setDoctorPartyId(doctorPartyId);
		    newCardiology.setHeartRate(cardiology.getHeartRate());
		    newCardiology.setRespiratoryRate(cardiology.getRespiratoryRate());
		    newCardiology.setSystolicBp(cardiology.getSystolicBp());
		    newCardiology.setDiastolicBp(cardiology.getDiastolicBp());
		    newCardiology.setOxygenSaturation(cardiology.getOxygenSaturation());
			newCardiology.setCardiologySymptoms(cardiology.getCardiologySymptoms());
			newCardiology.setHeartRhythm(cardiology.getHeartRhythm());
			newCardiology.setEjectionFraction(cardiology.getEjectionFraction());
			newCardiology.setQrsComplex(cardiology.getQrsComplex());
			newCardiology.setLdl(cardiology.getLdl());
			newCardiology.setHdl(cardiology.getHdl());
			newCardiology.setTriglycerides(cardiology.getTriglycerides());
			newCardiology.setTotalCholesterol(cardiology.getTotalCholesterol());
			newCardiology.setCardiacOutput(cardiology.getCardiacOutput());
			newCardiology.setStrokeVolume(cardiology.getStrokeVolume());
			newCardiology.setNormalPap(cardiology.getNormalPap());
			newCardiology.setSystolicPap(cardiology.getSystolicPap());
			newCardiology.setDiastolicPap(cardiology.getDiastolicPap());
			healthCareCardiologyRepository.save(newCardiology);
		});

    	// 2. Diabetes
    	healthCareDiabetesRepository.findByHealthCareVisitId(visitId).ifPresent(diabetes -> {
    		String diabetesId = commonService.getNextSequenceValue("HEALTH_CARE_DIABETES_ID");
    		HealthCareDiabetes newDiabetes = new HealthCareDiabetes();
    		newDiabetes.setHealthCareDiabetesId(diabetesId);
    		newDiabetes.setHealthCareVisitId(newVisitId);
    		newDiabetes.setPartyId(newPatientId);
    		newDiabetes.setDoctorPartyId(doctorPartyId);
    		newDiabetes.setDiabetesType(diabetes.getDiabetesType());
    		newDiabetes.setFastingGlucose(diabetes.getFastingGlucose());
    		newDiabetes.setPostPrandialGlucose(diabetes.getPostPrandialGlucose());
    		newDiabetes.setFastingUnit(diabetes.getFastingUnit());
    		newDiabetes.setHba1cResult(diabetes.getHba1cResult());
    		newDiabetes.setDiabetesSymptoms(diabetes.getDiabetesSymptoms());
    		newDiabetes.setLdl(diabetes.getLdl());
    		newDiabetes.setHdl(diabetes.getHdl());
    		newDiabetes.setTriglycerides(diabetes.getTriglycerides());
    		newDiabetes.setTotalCholestrol(diabetes.getTotalCholestrol());
    		newDiabetes.setThyroidTsh(diabetes.getThyroidTsh());
    		newDiabetes.setEdemaStatus(diabetes.getEdemaStatus());
    		newDiabetes.setFootUlcers(diabetes.getFootUlcers());
    		newDiabetes.setDuration(diabetes.getDuration());
    		newDiabetes.setDurationUnit(diabetes.getDurationUnit());
    		newDiabetes.setDiabeticNephropathy(diabetes.getDiabeticNephropathy());
    		healthCareDiabetesRepository.save(newDiabetes);
    	});

    	// 3. Neurology
    	healthCareNeurologyRepository.findByHealthCareVisitId(visitId).ifPresent(neurology -> {
    		String neurologyId = commonService.getNextSequenceValue("HEALTH_CARE_NEUROLOGY_ID");
    		HealthCareNeurology newNeurology = new HealthCareNeurology();
    		newNeurology.setHealthCareNeurologyId(neurologyId);
    		newNeurology.setHealthCareVisitId(newVisitId);
    		newNeurology.setPartyId(newPatientId);
    		newNeurology.setDoctorPartyId(doctorPartyId);
    		newNeurology.setMuscleStrength(neurology.getMuscleStrength());
    		newNeurology.setSensoryCheck(neurology.getSensoryCheck());
    		newNeurology.setBasicSensoryCheckText(neurology.getBasicSensoryCheckText());
    		newNeurology.setDeepTendonReflexes(neurology.getDeepTendonReflexes());
    		newNeurology.setCranialNerveScreening(neurology.getCranialNerveScreening());
    		newNeurology.setGaitBalance(neurology.getGaitBalance());
    		newNeurology.setMentalStatus(neurology.getMentalStatus());
    		newNeurology.setConsciousnessLevel(neurology.getConsciousnessLevel());
    		healthCareNeurologyRepository.save(newNeurology);
    	});

    	// 4. Dental
    	healthCareDentalRepository.findByHealthCareVisitId(visitId).ifPresent(dental -> {
    		String dentalId = commonService.getNextSequenceValue("HEALTH_CARE_DENTAL_ID");
    		HealthCareDental newDental = new HealthCareDental();
    		newDental.setHealthCareDentalId(dentalId);
    		newDental.setHealthCareVisitId(newVisitId);
    		newDental.setPartyId(newPatientId);
    		newDental.setDoctorPartyId(doctorPartyId);
    		newDental.setMainConcern(dental.getMainConcern());
    		newDental.setConcernDuration(dental.getConcernDuration());
    		newDental.setDuration(dental.getDuration());
    		newDental.setDentalExam(dental.getDentalExam());
    		newDental.setExtraoralExaminationFindings(dental.getExtraoralExaminationFindings());
    		newDental.setIntraoralFindings(dental.getIntraoralFindings());
    		newDental.setHardTissueCharting(dental.getHardTissueCharting());
    		newDental.setBleedingOnProbing(dental.getBleedingOnProbing());
    		newDental.setToothDecay(dental.getToothDecay());
    		newDental.setCalculusStatus(dental.getCalculusStatus());
    		newDental.setImplantPresent(dental.getImplantPresent());
    		newDental.setImplantLocation(dental.getImplantLocation());
    		newDental.setPlacementDate(dental.getPlacementDate());
    		newDental.setSystemUsed(dental.getSystemUsed());
    		healthCareDentalRepository.save(newDental);
    	});

    	// 5. Pulmonology
    	healthCarePulmonologyRepository.findByHealthCareVisitId(visitId).ifPresent(pulmonology -> {
    		String pulmonologyId = commonService.getNextSequenceValue("HEALTH_CARE_PULMONOLOGY_ID");
    		HealthCarePulmonology newPulmonology = new HealthCarePulmonology();
    		newPulmonology.setHealthCarePulmonologyId(pulmonologyId);
    		newPulmonology.setHealthCareVisitId(newVisitId);
    		newPulmonology.setPartyId(newPatientId);
    		newPulmonology.setDoctorPartyId(doctorPartyId);
    		newPulmonology.setMainConcerns(pulmonology.getMainConcerns());
    		newPulmonology.setConcernDuration(pulmonology.getConcernDuration());
    		newPulmonology.setOnset(pulmonology.getOnset());
    		newPulmonology.setProgression(pulmonology.getProgression());
    		newPulmonology.setCoughType(pulmonology.getCoughType());
    		newPulmonology.setCoughFrequency(pulmonology.getCoughFrequency());
    		newPulmonology.setSputum(pulmonology.getSputum());
    		newPulmonology.setDyspneaSeverity(pulmonology.getDyspneaSeverity());
    		newPulmonology.setDyspneaType(pulmonology.getDyspneaType());
    		newPulmonology.setWheezing(pulmonology.getWheezing());
    		newPulmonology.setHemoptysis(pulmonology.getHemoptysis());
    		healthCarePulmonologyRepository.save(newPulmonology);
    	});

    	// 6. Urology
    	healthCareUrologyRepository.findByHealthCareVisitId(visitId).ifPresent(urology -> {
    		String urologyId = commonService.getNextSequenceValue("HEALTH_CARE_UROLOGY_ID");
    		HealthCareUrology newUrology = new HealthCareUrology();
    		newUrology.setHealthCareUrologyId(urologyId);
    		newUrology.setHealthCareVisitId(newVisitId);
    		newUrology.setPartyId(newPatientId);
    		newUrology.setDoctorPartyId(doctorPartyId);
    		newUrology.setPresentingComplaint(urology.getPresentingComplaint());
    		newUrology.setPainLocation(urology.getPainLocation());
    		newUrology.setPainSeverity(urology.getPainSeverity());
    		newUrology.setPainCharacter(urology.getPainCharacter());
    		newUrology.setAggravatingFactors(urology.getAggravatingFactors());
    		newUrology.setVoidingPattern(urology.getVoidingPattern());
    		newUrology.setNocturia(urology.getNocturia());
    		newUrology.setUrineColour(urology.getUrineColour());
    		newUrology.setUrineOdour(urology.getUrineOdour());
    		newUrology.setUrineSediment(urology.getUrineSediment());
    		newUrology.setUrineBlood(urology.getUrineBlood());
    		healthCareUrologyRepository.save(newUrology);
    	});

    	// 7. Ophthalmology
    	healthCareOphthalmologyRepository.findByHealthCareVisitId(visitId).ifPresent(ophthalmology -> {
    		String ophthalmologyId = commonService.getNextSequenceValue("HEALTH_CARE_OPHTHALMOLOGY");
    		HealthCareOphthalmology newOphthalmology = new HealthCareOphthalmology();
    		newOphthalmology.setHealthCareOphthalmologyId(ophthalmologyId);
    		newOphthalmology.setHealthCareVisitId(newVisitId);
    		newOphthalmology.setPartyId(newPatientId);
    		newOphthalmology.setDoctorPartyId(doctorPartyId);
    		newOphthalmology.setErrorType(ophthalmology.getErrorType());
    		newOphthalmology.setVisionCorrectionUsed(ophthalmology.getVisionCorrectionUsed());
    		newOphthalmology.setDuration(ophthalmology.getDuration());
    		newOphthalmology.setVisualAcuity(ophthalmology.getVisualAcuity());
    		newOphthalmology.setEyeConditions(ophthalmology.getEyeConditions());
    		newOphthalmology.setEyeSurgeryHistory(ophthalmology.getEyeSurgeryHistory());
    		newOphthalmology.setLastEyeExaminationDate(ophthalmology.getLastEyeExaminationDate());
    		newOphthalmology.setEyePressure(ophthalmology.getEyePressure());
    		newOphthalmology.setPupilExamination(ophthalmology.getPupilExamination());
    		newOphthalmology.setExtraocularMovements(ophthalmology.getExtraocularMovements());
    		newOphthalmology.setUnaidedVisualAcuityOd(ophthalmology.getUnaidedVisualAcuityOd());
    		newOphthalmology.setUnaidedVisualAcuityOs(ophthalmology.getUnaidedVisualAcuityOs());
    		newOphthalmology.setNearVisualAcuityOd(ophthalmology.getNearVisualAcuityOd());
    		newOphthalmology.setNearVisualAcuityOs(ophthalmology.getNearVisualAcuityOs());
    		newOphthalmology.setAidedVisualAcuityOd(ophthalmology.getAidedVisualAcuityOd());
    		newOphthalmology.setAidedVisualAcuityOs(ophthalmology.getAidedVisualAcuityOs());
    		newOphthalmology.setObjectiveRefractionOd(ophthalmology.getObjectiveRefractionOd());
    		newOphthalmology.setObjectiveRefractionOs(ophthalmology.getObjectiveRefractionOs());
    		newOphthalmology.setSubjectiveRefractionOd(ophthalmology.getSubjectiveRefractionOd());
    		newOphthalmology.setSubjectiveRefractionOs(ophthalmology.getSubjectiveRefractionOs());
    		newOphthalmology.setAdnexaOd(ophthalmology.getAdnexaOd());
    		newOphthalmology.setAdnexaOs(ophthalmology.getAdnexaOs());
    		newOphthalmology.setGlobeOd(ophthalmology.getGlobeOd());
    		newOphthalmology.setGlobeOs(ophthalmology.getGlobeOs());
    		newOphthalmology.setEyelidsOd(ophthalmology.getEyelidsOd());
    		newOphthalmology.setEyelidsOs(ophthalmology.getEyelidsOs());
    		newOphthalmology.setConjunctivalOd(ophthalmology.getConjunctivalOd());
    		newOphthalmology.setConjunctivalOs(ophthalmology.getConjunctivalOs());
    		newOphthalmology.setScleraOd(ophthalmology.getScleraOd());
    		newOphthalmology.setScleraOs(ophthalmology.getScleraOs());
    		newOphthalmology.setLimbusOd(ophthalmology.getLimbusOd());
    		newOphthalmology.setLimbusOs(ophthalmology.getLimbusOs());
    		newOphthalmology.setCorneaOd(ophthalmology.getCorneaOd());
    		newOphthalmology.setCorneaOs(ophthalmology.getCorneaOs());
    		newOphthalmology.setIrisOd(ophthalmology.getIrisOd());
    		newOphthalmology.setIrisOs(ophthalmology.getIrisOs());
    		newOphthalmology.setAnteriorChamberOd(ophthalmology.getAnteriorChamberOd());
    		newOphthalmology.setAnteriorChamberOs(ophthalmology.getAnteriorChamberOs());
    		newOphthalmology.setPupilOd(ophthalmology.getPupilOd());
    		newOphthalmology.setPupilOs(ophthalmology.getPupilOs());
    		newOphthalmology.setExtraocularMusclesTestOd(ophthalmology.getExtraocularMusclesTestOd());
    		newOphthalmology.setExtraocularMusclesTestOs(ophthalmology.getExtraocularMusclesTestOs());
    		newOphthalmology.setPhoriaTestOd(ophthalmology.getPhoriaTestOd());
    		newOphthalmology.setPhoriaTestOs(ophthalmology.getPhoriaTestOs());
    		newOphthalmology.setDryEyesTestOd(ophthalmology.getDryEyesTestOd());
    		newOphthalmology.setDryEyesTestOs(ophthalmology.getDryEyesTestOs());
    		newOphthalmology.setColourVisionDeficiencyTestOd(ophthalmology.getColourVisionDeficiencyTestOd());
    		newOphthalmology.setColourVisionDeficiencyTestOs(ophthalmology.getColourVisionDeficiencyTestOs());
    		newOphthalmology.setPachymetryCctTestOd(ophthalmology.getPachymetryCctTestOd());
    		newOphthalmology.setPachymetryCctTestOs(ophthalmology.getPachymetryCctTestOs());
    		newOphthalmology.setTonometryTestOd(ophthalmology.getTonometryTestOd());
    		newOphthalmology.setTonometryTestOs(ophthalmology.getTonometryTestOs());
    		newOphthalmology.setLensOd(ophthalmology.getLensOd());
    		newOphthalmology.setLensOs(ophthalmology.getLensOs());
    		newOphthalmology.setVitreousOd(ophthalmology.getVitreousOd());
    		newOphthalmology.setVitreousOs(ophthalmology.getVitreousOs());
    		newOphthalmology.setMacularOd(ophthalmology.getMacularOd());
    		newOphthalmology.setMacularOs(ophthalmology.getMacularOs());
    		newOphthalmology.setCdROd(ophthalmology.getCdROd());
    		newOphthalmology.setCdROs(ophthalmology.getCdROs());
    		newOphthalmology.setAvROd(ophthalmology.getAvROd());
    		newOphthalmology.setAvROs(ophthalmology.getAvROs());
    		newOphthalmology.setPeripheryOd(ophthalmology.getPeripheryOd());
    		newOphthalmology.setPeripheryOs(ophthalmology.getPeripheryOs());
    		newOphthalmology.setCvfOd(ophthalmology.getCvfOd());
    		newOphthalmology.setCvfOs(ophthalmology.getCvfOs());
    		newOphthalmology.setOctOd(ophthalmology.getOctOd());
    		newOphthalmology.setOctOs(ophthalmology.getOctOs());
    		newOphthalmology.setPrescriptionType(ophthalmology.getPrescriptionType());
    		newOphthalmology.setOdSph(ophthalmology.getOdSph());
    		newOphthalmology.setOdCyl(ophthalmology.getOdCyl());
    		newOphthalmology.setOdAxis(ophthalmology.getOdAxis());
    		newOphthalmology.setOdAdd(ophthalmology.getOdAdd());
    		newOphthalmology.setOsSph(ophthalmology.getOsSph());
    		newOphthalmology.setOsCyl(ophthalmology.getOsCyl());
    		newOphthalmology.setOsAxis(ophthalmology.getOsAxis());
    		newOphthalmology.setOsAdd(ophthalmology.getOsAdd());
    		newOphthalmology.setOuSph(ophthalmology.getOuSph());
    		newOphthalmology.setOuCyl(ophthalmology.getOuCyl());
    		newOphthalmology.setOuAxis(ophthalmology.getOuAxis());
    		newOphthalmology.setOuAdd(ophthalmology.getOuAdd());
    		newOphthalmology.setPupillaryDistance(ophthalmology.getPupillaryDistance());
    		newOphthalmology.setTypeOfGlasses(ophthalmology.getTypeOfGlasses());
    		newOphthalmology.setNotes(ophthalmology.getNotes());
    		healthCareOphthalmologyRepository.save(newOphthalmology);
    	});

    	// 8. Dermatology
    	healthCareDermatologyRepository.findByHealthCareVisitId(visitId).ifPresent(dermatology -> {
    		String dermatologyId = commonService.getNextSequenceValue("HEALTH_CARE_DERMATOLOGY_ID");
    		HealthCareDermatology newDermatology = new HealthCareDermatology();
    		newDermatology.setHealthCareDermatologyId(dermatologyId);
    		newDermatology.setHealthCareVisitId(newVisitId);
    		newDermatology.setPartyId(newPatientId);
    		newDermatology.setDoctorPartyId(doctorPartyId);
    		newDermatology.setSkinColour(dermatology.getSkinColour());
    		newDermatology.setSkinType(dermatology.getSkinType());
    		newDermatology.setSkinFindingsType(dermatology.getSkinFindingsType());
    		newDermatology.setSkinFindingsColour(dermatology.getSkinFindingsColour());
    		newDermatology.setSkinFindingsShape(dermatology.getSkinFindingsShape());
    		newDermatology.setSkinFindingsTexture(dermatology.getSkinFindingsTexture());
    		newDermatology.setSkinDescription(dermatology.getSkinDescription());
    		newDermatology.setHairScalpCondition(dermatology.getHairScalpCondition());
    		newDermatology.setHairType(dermatology.getHairType());
    		newDermatology.setHairDensity(dermatology.getHairDensity());
    		newDermatology.setHairDescription(dermatology.getHairDescription());
    		newDermatology.setHairBreakage(dermatology.getHairBreakage());
    		newDermatology.setPatternOfHairLoss(dermatology.getPatternOfHairLoss());
    		newDermatology.setHairConditions(dermatology.getHairConditions());
    		newDermatology.setNailShape(dermatology.getNailShape());
    		newDermatology.setNailColour(dermatology.getNailColour());
    		newDermatology.setNailTexture(dermatology.getNailTexture());
    		newDermatology.setNailInvolvement(dermatology.getNailInvolvement());
    		newDermatology.setNailSurfaceChanges(dermatology.getNailSurfaceChanges());
    		newDermatology.setNailDescription(dermatology.getNailDescription());
    		healthCareDermatologyRepository.save(newDermatology);
    	});

    	// 9. Gastroenterology
    	healthCareGastroenterologyRepository.findByHealthCareVisitId(visitId).ifPresent(gastro -> {
    		String gastroId = commonService.getNextSequenceValue("HEALTH_CARE_GASTROENTEROLOGY_ID");
    		HealthCareGastroenterology newGastro = new HealthCareGastroenterology();
    		newGastro.setHealthCareGastroenterologyId(gastroId);
    		newGastro.setHealthCareVisitId(newVisitId);
    		newGastro.setPartyId(newPatientId);
    		newGastro.setDoctorPartyId(doctorPartyId);
    		newGastro.setPrimaryConcerns(gastro.getPrimaryConcerns());
    		newGastro.setConcernDurationValue(gastro.getConcernDurationValue());
    		newGastro.setConcernDurationUnit(gastro.getConcernDurationUnit());
    		newGastro.setProgression(gastro.getProgression());
    		newGastro.setPresenceOfPain(gastro.getPresenceOfPain());
    		newGastro.setAffectedLocation(gastro.getAffectedLocation());
    		newGastro.setPainQuality(gastro.getPainQuality());
    		newGastro.setSeverity(gastro.getSeverity());
    		newGastro.setOnset(gastro.getOnset());
    		newGastro.setPattern(gastro.getPattern());
    		newGastro.setStoolFrequencyPerDay(gastro.getStoolFrequencyPerDay());
    		newGastro.setStoolConsistency(gastro.getStoolConsistency());
    		newGastro.setStoolColour(gastro.getStoolColour());
    		newGastro.setBloodInStool(gastro.getBloodInStool());
    		healthCareGastroenterologyRepository.save(newGastro);
    	});

    	// 10. Physiotherapy
    	healthCarePhysiotherapyRepository.findByHealthCareVisitId(visitId).ifPresent(physiotherapy -> {
    		String physiotherapyId = commonService.getNextSequenceValue("HEALTH_CARE_PHYSIOTHERAPY_ID");
    		HealthCarePhysiotherapy newPhysiotherapy = new HealthCarePhysiotherapy();
    		newPhysiotherapy.setHealthCarePhysiotherapyId(physiotherapyId);
    		newPhysiotherapy.setHealthCareVisitId(newVisitId);
    		newPhysiotherapy.setPartyId(newPatientId);
    		newPhysiotherapy.setDoctorPartyId(doctorPartyId);
    		newPhysiotherapy.setPrimaryConcerns(physiotherapy.getPrimaryConcerns());
    		newPhysiotherapy.setDurationValue(physiotherapy.getDurationValue());
    		newPhysiotherapy.setDurationUnit(physiotherapy.getDurationUnit());
    		newPhysiotherapy.setAffectedArea(physiotherapy.getAffectedArea());
    		newPhysiotherapy.setPresenceOfPain(physiotherapy.getPresenceOfPain());
    		newPhysiotherapy.setPainIntensity(physiotherapy.getPainIntensity());
    		newPhysiotherapy.setPainCharacter(physiotherapy.getPainCharacter());
    		newPhysiotherapy.setTriggersModifiers(physiotherapy.getTriggersModifiers());
    		newPhysiotherapy.setActivitiesAffected(physiotherapy.getActivitiesAffected());
    		newPhysiotherapy.setImpactOnDailyLife(physiotherapy.getImpactOnDailyLife());
    		newPhysiotherapy.setRangeOfMotion(physiotherapy.getRangeOfMotion());
    		newPhysiotherapy.setMuscleStrength(physiotherapy.getMuscleStrength());
    		newPhysiotherapy.setPostureGait(physiotherapy.getPostureGait());
    		healthCarePhysiotherapyRepository.save(newPhysiotherapy);
    	});

    	// 11. Pediatrics
    	healthCarePediatricsRepository.findByHealthCareVisitId(visitId).ifPresent(pediatrics -> {
    		String pediatricsId = commonService.getNextSequenceValue("HEALTH_CARE_PEDIATRICS_ID");
    		HealthCarePediatrics newPediatrics = new HealthCarePediatrics();
    		newPediatrics.setHealthCarePediatricsId(pediatricsId);
    		newPediatrics.setHealthCareVisitId(newVisitId);
    		newPediatrics.setPartyId(newPatientId);
    		newPediatrics.setDoctorPartyId(doctorPartyId);
    		newPediatrics.setSkin(pediatrics.getSkin());
    		newPediatrics.setHeartSounds(pediatrics.getHeartSounds());
    		newPediatrics.setBreathSounds(pediatrics.getBreathSounds());
    		newPediatrics.setAbdomen(pediatrics.getAbdomen());
    		newPediatrics.setComplications(pediatrics.getComplications());
    		newPediatrics.setChronicConditions(pediatrics.getChronicConditions());
    		newPediatrics.setNutritionConcerns(pediatrics.getNutritionConcerns());
    		newPediatrics.setInfections(pediatrics.getInfections());
    		healthCarePediatricsRepository.save(newPediatrics);
    	});

    	// 12. Otolaryngology (ENT)
    	healthCareOtalaryngologyRepository.findByHealthCareVisitId(visitId).ifPresent(otolaryngology -> {
    		String otolaryngologyId = commonService.getNextSequenceValue("HEALTH_CARE_OTOLARYNGOLOGY");
    		HealthCareOtolaryngology newOtolaryngology = new HealthCareOtolaryngology();
    		newOtolaryngology.setHealthCareOtolaryngologyId(otolaryngologyId);
    		newOtolaryngology.setHealthCareVisitId(newVisitId);
    		newOtolaryngology.setPartyId(newPatientId);
    		newOtolaryngology.setDoctorPartyId(doctorPartyId);
    		newOtolaryngology.setEarColour(otolaryngology.getEarColour());
    		newOtolaryngology.setEarPerforation(otolaryngology.getEarPerforation());
    		newOtolaryngology.setEarDischarge(otolaryngology.getEarDischarge());
    		newOtolaryngology.setEarTenderness(otolaryngology.getEarTenderness());
    		newOtolaryngology.setEarFindings(otolaryngology.getEarFindings());
    		newOtolaryngology.setNasalSeptum(otolaryngology.getNasalSeptum());
    		newOtolaryngology.setNasalTurbinatesHypertrophy(otolaryngology.getNasalTurbinatesHypertrophy());
    		newOtolaryngology.setNasalDischarge(otolaryngology.getNasalDischarge());
    		newOtolaryngology.setNasalEpistaxis(otolaryngology.getNasalEpistaxis());
    		newOtolaryngology.setNasalFindings(otolaryngology.getNasalFindings());
    		newOtolaryngology.setThroatTonsilsSize(otolaryngology.getThroatTonsilsSize());
    		newOtolaryngology.setThroatSwallowingDifficulty(otolaryngology.getThroatSwallowingDifficulty());
    		newOtolaryngology.setThroatUlcer(otolaryngology.getThroatUlcer());
    		newOtolaryngology.setThroatPharynaxAppearance(otolaryngology.getThroatPharynaxAppearance());
    		newOtolaryngology.setThroalFinding(otolaryngology.getThroalFinding());
    		healthCareOtalaryngologyRepository.save(newOtolaryngology);
    	});

    	// 13. Orthopedics
    	healthCareOrthopedicsRepository.findByHealthCareVisitId(visitId).ifPresent(orthopedics -> {
    		String orthopedicsId = commonService.getNextSequenceValue("HEALTH_CARE_ORTHOPEDICS_ID");
    		HealthCareOrthopedics newOrthopedics = new HealthCareOrthopedics();
    		newOrthopedics.setHealthCareOrthopedicsId(orthopedicsId);
    		newOrthopedics.setHealthCareVisitId(newVisitId);
    		newOrthopedics.setPartyId(newPatientId);
    		newOrthopedics.setDoctorPartyId(doctorPartyId);
    		newOrthopedics.setLocation(orthopedics.getLocation());
    		newOrthopedics.setSeverity(orthopedics.getSeverity());
    		newOrthopedics.setPainCharacter(orthopedics.getPainCharacter());
    		newOrthopedics.setAggravatingFactors(orthopedics.getAggravatingFactors());
    		newOrthopedics.setStrength(orthopedics.getStrength());
    		newOrthopedics.setRangeOfMotion(orthopedics.getRangeOfMotion());
    		newOrthopedics.setGait(orthopedics.getGait());
    		healthCareOrthopedicsRepository.save(newOrthopedics);
    	});

    	// 14. Gynecology
    	healthCareGynecologyRepository.findByHealthCareVisitId(visitId).ifPresent(gynecology -> {
    		String gynecologyId = commonService.getNextSequenceValue("HEALTH_CARE_GYNECOLOGY_ID");
    		HealthCareGynecology newGynecology = new HealthCareGynecology();
    		newGynecology.setHealthCareGynecologyId(gynecologyId);
    		newGynecology.setHealthCareVisitId(newVisitId);
    		newGynecology.setPartyId(newPatientId);
    		newGynecology.setDoctorPartyId(doctorPartyId);
    		newGynecology.setMenarcheAge(gynecology.getMenarcheAge());
    		newGynecology.setMenopauseAge(gynecology.getMenopauseAge());
    		newGynecology.setCycleRegularity(gynecology.getCycleRegularity());
    		newGynecology.setCycleDuration(gynecology.getCycleDuration());
    		newGynecology.setDaysCycle(gynecology.getDaysCycle());
    		newGynecology.setFlow(gynecology.getFlow());
    		newGynecology.setDysmenorrhea(gynecology.getDysmenorrhea());
    		newGynecology.setSexuallyActive(gynecology.getSexuallyActive());
    		newGynecology.setContraceptiveMethod(gynecology.getContraceptiveMethod());
    		newGynecology.setPresentingComplaint(gynecology.getPresentingComplaint());
    		newGynecology.setNotes(gynecology.getNotes());
    		newGynecology.setGravida(gynecology.getGravida());
    		newGynecology.setPara(gynecology.getPara());
    		newGynecology.setAbortion(gynecology.getAbortion());
    		newGynecology.setLivingChildren(gynecology.getLivingChildren());
    		newGynecology.setDatePregnancyConfirmed(gynecology.getDatePregnancyConfirmed());
    		newGynecology.setGestationalAge(gynecology.getGestationalAge());
    		newGynecology.setEstimatedDueDate(gynecology.getEstimatedDueDate());
    		newGynecology.setUrineAnalysis(gynecology.getUrineAnalysis());
    		newGynecology.setHemoglobin(gynecology.getHemoglobin());
    		newGynecology.setFetalHeartRatePattern(gynecology.getFetalHeartRatePattern());
    		newGynecology.setFetalHeartRate(gynecology.getFetalHeartRate());
    		newGynecology.setFundalHeight(gynecology.getFundalHeight());
    		newGynecology.setUltrasoundFindings(gynecology.getUltrasoundFindings());
    		newGynecology.setPregnancyComplications(gynecology.getPregnancyComplications());
    		newGynecology.setHighRiskPregnancy(gynecology.getHighRiskPregnancy());
    		healthCareGynecologyRepository.save(newGynecology);
    	});

    	// 15. Oncology
    	healthCareOncologyRepository.findByHealthCareVisitId(visitId).ifPresent(oncology -> {
    		String oncologyId = commonService.getNextSequenceValue("HEALTH_CARE_ONCOLOGY_ID");
    		HealthCareOncology newOncology = new HealthCareOncology();
    		newOncology.setHealthCareOncologyId(oncologyId);
    		newOncology.setHealthCareVisitId(newVisitId);
    		newOncology.setPartyId(newPatientId);
    		newOncology.setDoctorPartyId(doctorPartyId);
    		newOncology.setCancerType(oncology.getCancerType());
    		newOncology.setCancerSiteOrgan(oncology.getCancerSiteOrgan());
    		newOncology.setHistologicalType(oncology.getHistologicalType());
    		newOncology.setGrade(oncology.getGrade());
    		newOncology.setTnmTumor(oncology.getTnmTumor());
    		newOncology.setTnmNode(oncology.getTnmNode());
    		newOncology.setTnmMetastasis(oncology.getTnmMetastasis());
    		newOncology.setOverallStage(oncology.getOverallStage());
    		newOncology.setPerformanceStatus(oncology.getPerformanceStatus());
    		newOncology.setPainSeverity(oncology.getPainSeverity());
    		newOncology.setPainSite(oncology.getPainSite());
    		newOncology.setPainNature(oncology.getPainNature());
    		newOncology.setPainDuration(oncology.getPainDuration());
    		newOncology.setTherapiesReceived(oncology.getTherapiesReceived());
    		newOncology.setTreatmentDateStart(oncology.getTreatmentDateStart());
    		newOncology.setTreatmentDateEnd(oncology.getTreatmentDateEnd());
    		newOncology.setTreatmentResponse(oncology.getTreatmentResponse());
    		newOncology.setToxicitiesSideEffects(oncology.getToxicitiesSideEffects());
    		healthCareOncologyRepository.save(newOncology);
    	});
	}
    
}
