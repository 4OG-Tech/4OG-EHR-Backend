package com.health.common.service;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.health.billing.repository.HealthCareVisitBillingRepository;
import com.health.calendar.repository.CalendarRepository;
import com.health.calendar.repository.HealthCareVisitFollowUpRepository;
import com.health.common.dto.ContactDTO;
import com.health.common.dto.ProfileImgDTO;
import com.health.common.dto.VisitCompleteDTO;
import com.health.common.dto.VisitSummaryDTO;
import com.health.common.repository.HealthCareVisitReasonRepository;
import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.repository.HealthCareVisitStatusRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRelationshipTypeRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.RoleTypeRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.repository.VisitRepository;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.external.repository.EprescribingFormRepository;
import com.health.external.repository.LabOrderFormRepository;
import com.health.external.service.SmsTemplateGeneratorService;
import com.health.medicalrecord.repository.*;
import com.health.medicalrecord.service.HealthCareAttachFileCleanerService;
import com.health.messages.dto.SendMessageDTO;
import com.health.messages.service.MessagesService;
import com.health.model.entity.EprescribingForm;
import com.health.model.entity.HealthCareCalendar;
import com.health.model.entity.HealthCareDelivery;
import com.health.model.entity.HealthCareVisit;
import com.health.model.entity.HealthCareVisitReason;
import com.health.model.entity.HealthCareVisitStatus;
import com.health.model.entity.HealthCareVisitStatusIdCK;
import com.health.model.entity.InpatientAdmissionTrack;
import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PartyRelationshipType;
import com.health.model.entity.PartyRole;
import com.health.model.entity.Patient;
import com.health.model.entity.Person;
import com.health.model.entity.RoleType;
import com.health.model.entity.UserLogin;
import com.health.model.entity.Visit;
import com.health.patient.dto.PatientProfileResponseDTO;
import com.health.patient.repository.InpatientAdmissionRepository;
import com.health.patient.repository.InpatientAdmissionTrackRepository;
import com.health.patient.repository.PatientRepository;
import com.health.users.dto.UserPhoneDTO;
import com.health.users.dto.UserSettingDTO;
import com.health.users.repository.UserLoginRepository;
import com.health.users.repository.UserRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareVisitService {

	private final PersonRepository personRepository;
	private final UserLoginRepository userLoginRepository;
	private final HealthCareVisitRepository healthCareVisitRepository;
	private final HealthCareVisitStatusRepository healthCareVisitStatusRepository;
	private final HealthCareVisitReasonRepository healthCareVisitReasonRepository;
	private final HealthCareDeliveryRepository healthCareDeliveryRepository;
	private final HealthCareResultsRepository healthCareResultsRepository;
	private final CalendarRepository calendarRepository;
	private final UserRepository userRepo;
	private final VisitRepository visitRepository;
	private final HealthCareDiagnosisRepository healthCareDiagnosisRepository;
	private final HealthCareSymptomRepository healthCareSymptomRepository;
	private final HealthCareGoalsRepository healthCareGoalsRepository;
	private final HealthCareImplantableDevicesRepository healthCareImplantableDevicesRepository;
	private final HealthCareDrugRepository healthCareDrugRepository;
	private final HealthCareDrugOrderTransactionRepository healthCareDrugOrderTransactionRepository;
	private final HealthCareProcedureRepository healthCareProcedureRepository;
	private final HealthCareReferRepository healthCareReferRepository;
	private final HealthCarePhysicalExaminationRepository healthCarePhysicalExaminationRepository;
	private final HealthCareLaboratoryRepository healthCareLaboratoryRepository;
	private final HealthCareVaccineRepository healthCareVaccineRepository;
	private final HealthCareAllergyRepository healthCareAllergyRepository;
	private final HealthCareFamilyRepository healthCareFamilyRepository;
	private final HealthCareSocialRepository healthCareSocialRepository;
	private final HealthCareVisitFollowUpRepository healthCareVisitFollowUpRepository;
	private final HealthCareVisitBillingRepository healthCareVisitBillingRepository;
	private final PartyRelationshipRepository partyRelationshipRepository;
	private final LabOrderFormRepository labOrderFormRepository;
	private final HealthCareClinicalHistoryRepository healthCareClinicalHistoryRepository;
	private final UserSettingRepository userSettingRepository;
	private final EprescribingFormRepository eprescribingFormRepository;
	private final HealthCareDrugOrderRepository healthCareDrugOrderRepository;
	private final HealthCareLabTestOrderRepository healthCareLabTestOrderRepository;

	private final HealthCareCardiologyRepository healthCareCardiologyRepository;
	private final HealthCareDiabetesRepository healthCareDiabetesRepository;
	private final HealthCareOphthalmologyRepository healthCareOphthalmologyRepository;
	private final HealthCareOtalaryngologyRepository healthCareOtalaryngologyRepository;
	private final HealthCareNeurologyRepository healthCareNeurologyRepository;
	private final HealthCareDermatologyRepository healthCareDermatologyRepository;
	private final HealthCareOrthopedicsRepository healthCareOrthopedicsRepository;
	private final HealthCarePediatricsRepository healthCarePediatricsRepository;
	private final HealthCareDentalRepository healthCareDentalRepository;
	private final HealthCareGynecologyRepository healthCareGynecologyRepository;
	private final HealthCareOncologyRepository healthCareOncologyRepository;
	private final HealthCarePulmonologyRepository healthCarePulmonologyRepository;
	private final HealthCareUrologyRepository healthCareUrologyRepository;
	private final HealthCareGastroenterologyRepository healthCareGastroenterologyRepository;
	private final HealthCarePhysiotherapyRepository healthcarephysiotherapyRepository;
	private final CommonService commonService;
	private final MongoDBService mongoDBService;
	private final UserSettingService userSettingService;
	private final HealthCareAuditService auditService;
	private final MessagesService messagesService;
	private final HealthCareAttachFileCleanerService healthCareAttachFileCleanerService;
	private final PartyRelationshipTypeRepository partyRelationshipTypeRepository;
	private final RoleTypeRepository roleTypeRepository;
	private final PartyRoleRepository partyRoleRepository;
	private final UserLoginRepository userLoginRepo;
	private final PatientRepository patientRepo;
	private final InpatientAdmissionRepository inpatientAdmissionRepository;
	private final InpatientAdmissionTrackRepository inpatientAdmissionTrackRepository;
	private final SmsTemplateGeneratorService smsTemplateGeneratorService;

	@Transactional
	public boolean isFirstLoginAndUpdateVisit() {
		String partyId = CurrentUserUtils.getPartyId();
		int loginCount = visitRepository.countFirstLoginByPartyId(partyId);

		boolean isFirstLogin = loginCount < 2;

		if (loginCount == 1) {
			Set<String> enabledKeys = new HashSet<>(Arrays.asList("vital", "allergy", "social-history", "family-health",
					"visit-reason", "diagnosis", "test-order", "drug", "symptom", "procedure", "delivery-note",
					"physical-examination", "custom-form", "vaccine", "attachFile", "inpatient", "directives",
					"amendment", "diabetes", "dermatology", "cardiology", "alert", "physiotherapy", "orthopedics",
					"neurology", "ophthalmology", "dental", "pastClinicalHistory", "otolaryngology", "urology",
					"gynecology", "pulmonology", "pediatrics", "oncology", "gastroenterology", "ros"));

			List<String> allKeys = Arrays.asList("vital", "allergy", "social-history", "family-health", "visit-reason",
					"diagnosis", "test-order", "drug", "symptom", "procedure", "delivery-note", "physical-examination",
					"custom-form", "vaccine", "attachFile", "inpatient", "refer", "goals", "implantable-devices",
					"directives", "amendment", "alert", "status-module", "diabetes", "dermatology", "cardiology",
					"physiotherapy", "orthopedics", "neurology", "ophthalmology", "dental", "pastClinicalHistory",
					"otolaryngology", "urology", "gynecology", "pulmonology", "pediatrics", "oncology",
					"gastroenterology", "ros");

			Map<String, String> defaultSettings = new HashMap<>();
			for (String key : allKeys) {
				defaultSettings.put(key, enabledKeys.contains(key) ? "1" : "0");
			}

			userSettingService.saveOrUpdateSettings(defaultSettings);
		}

		return isFirstLogin;
	}

	@Transactional
	public String saveOrUpdateVisit(String visitId, String partyId, String UserLoginId, String role) {
		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
				.getRequest();

		String clientIp = request.getRemoteAddr();
		String serverHost = request.getServerName();

		Visit visit;

		if (Utils.isEmpty(visitId) || visitRepository.findById(visitId).isEmpty()) {
			visit = new Visit();
			visit.setFromDate(Utils.getSQLTimestamp());

			String newVisitId = commonService.getNextSequenceValue("visitor_id");
			visit.setVisitId(newVisitId);
			visitId = newVisitId;
		} else {
			visit = visitRepository.findById(visitId).get();
			visit.setThruDate(Utils.getSQLTimestamp());
		}

		visit.setParty(commonService.fetchPartyId(partyId));
		visit.setUserLoginId(UserLoginId);
		visit.setClientIpAddress(clientIp);
		visit.setServerHostName(serverHost);

		RoleType roleType = new RoleType();
		roleType.setRoleTypeId(role);
		visit.setRoleType(roleType);

		visitRepository.save(visit);

		return visitId;
	}

	public Page<Map<String, Object>> getVisitData(String patientPartyId, String doctorPartyId, Date fromDate, Date toDate, 
			String appointmentType, String appointmentStatus, String patientType, String admissionId, String diagnosisValue, 
			String symptomsValue,String singleTime, String startTime, String endTime, Pageable pageable) {

		List<String> allowedDoctorIds = doctorPartyId != null ? List.of(doctorPartyId)
				: partyRelationshipRepository.findPartyIdToByPartyIdAndRoleTypeNot(CurrentUserUtils.getParentId(),
						AppConstants.PATIENT_ROLE);

		List<String> allowedAllDoctorIds = new ArrayList<>();

		if ((patientPartyId != null && !patientPartyId.trim().isEmpty())
				&& (doctorPartyId == null || doctorPartyId.trim().isEmpty())) {
			List<String> partyIdFrom = partyRelationshipRepository
					.findPartyIdFromByPartyIdToAndRoleTypeIdTo(patientPartyId, AppConstants.PATIENT_ROLE);
			if (partyIdFrom.size() > 1) {
				for (String partyId : partyIdFrom) {
					if (!partyId.equals(CurrentUserUtils.getParentId())) {
						allowedAllDoctorIds.addAll(allowedDoctorIds);
						allowedAllDoctorIds.addAll(partyRelationshipRepository
								.findPartyIdToByPartyIdAndRoleTypeNot(partyId, AppConstants.PATIENT_ROLE));
					}
				}
				allowedDoctorIds = null;
			}
		}

		if (doctorPartyId == null || doctorPartyId.trim().isEmpty()) {
			doctorPartyId = null;
		}

		if (patientPartyId == null || patientPartyId.trim().isEmpty()) {
			patientPartyId = null;
		}

		if (appointmentType == null || appointmentType.trim().isEmpty()) {
			appointmentType = null;
		}

		if (appointmentStatus == null || appointmentStatus.trim().isEmpty()) {
			appointmentStatus = null;
		}
		
		if(!Utils.isEmpty(patientType) && !Set.of("IP", "OP", "PIP").contains(patientType)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid patient type.");
		}

		if (singleTime != null && !singleTime.isEmpty()) {
			startTime = null;
			endTime = null;
		} else if (startTime != null && endTime != null) {
			singleTime = null;
		} else {
			singleTime = null;
			startTime = null;
			endTime = null;
		}

		String parsedDiagnosisValue = parseDiagnosisDescription(diagnosisValue);
		String parsedSymptomsValue = parseSymptomsDescription(symptomsValue);
		
		return healthCareVisitRepository.findVisitsWithFilters(
				(allowedDoctorIds != null && !allowedDoctorIds.isEmpty()) ? allowedDoctorIds : allowedAllDoctorIds,
				patientPartyId, fromDate, toDate, appointmentType, appointmentStatus, patientType, admissionId, parsedDiagnosisValue,
				parsedSymptomsValue, singleTime, startTime, endTime, pageable);

	}

	private String parseDiagnosisDescription(String diagnosisValue) {
		if (diagnosisValue == null || diagnosisValue.trim().isEmpty()) {
			return null;
		}

		String value = diagnosisValue.trim();
		String[] parts;

		if (value.startsWith("F-TEXT:")) {
			parts = value.replace("F-TEXT:", "").split("-", 2);
		} else if (value.startsWith("SNOMED:")) {
			parts = value.replace("SNOMED:", "").split("-", 2);
		} else if (value.startsWith("ICD10:")) {
			parts = value.replace("ICD10:", "").split("-", 2);
		} else {
			return null;
		}

		return (parts.length > 1) ? parts[1].trim() : null;
	}

	private String parseSymptomsDescription(String symptomsValue) {
		if (symptomsValue == null || symptomsValue.trim().isEmpty()) {
			return null;
		}

		String value = symptomsValue.trim();
		String[] parts;

		if (value.startsWith("F-TEXT:")) {
			parts = value.replace("F-TEXT:", "").split("-", 2);
		} else if (value.startsWith("ICD10:")) {
			parts = value.replace("ICD10:", "").split("-", 2);
		} else {
			return null;
		}

		return (parts.length > 1) ? parts[1].trim() : null;
	}

	// Multiple Search
//	List<String> icd10List = new ArrayList<>();
//	List<String> snomedList = new ArrayList<>();
//	List<String> shortDescList = new ArrayList<>();
//
//	if (diagnosisValues != null) {
//	    for (String diag : diagnosisValues) {
//	        if (diag.startsWith("F-TEXT:")) {
//	            String[] parts = diag.replace("F-TEXT:", "").split("-", 2);
//	            if (parts.length > 1) shortDescList.add(parts[1].trim());
//	        } else if (diag.startsWith("SNOMED:")) {
//	            String[] parts = diag.replace("SNOMED:", "").split("-", 2);
//	            snomedList.add(parts[0].trim());
//	        } else if (diag.startsWith("ICD10:")) {
//	            String[] parts = diag.replace("ICD10:", "").split("-", 2);
//	            icd10List.add(parts[0].trim());
//	        }
//	    }
//	}

	public Map<String, Object> getPatientPersonalInfo(String patientPartyId, String visitId) {
		Map<String, Object> result = new HashMap<>();

		Patient patient = patientRepo.findByPartyId(patientPartyId)
				.orElseThrow(() -> new RuntimeException("Patient not found"));

		Person person = personRepository.findById(patientPartyId)
				.orElseThrow(() -> new RuntimeException("Patient not found"));

		UserLogin userLogin = userLoginRepository.findByPartyId(patientPartyId)
				.orElseThrow(() -> new RuntimeException("User login not found"));

		String BirthDate = Optional.ofNullable(person.getBirthDate())
				.map(date -> new SimpleDateFormat("yyyy-MM-dd").format(date)).orElse("");

		String Age = "";

		if (!Utils.isEmpty(BirthDate)) {
			DateTimeFormatter dobFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			LocalDate birthDateObj = LocalDate.parse(BirthDate, dobFormatter);
			Age = Utils.calculateAge(birthDateObj);
		}

		String UserLoginId = userLogin.getUserLoginId().equals(person.getPartyId()) ? "" : userLogin.getUserLoginId();

		result.put("patientName", person.getFirstName() + " " + person.getLastName());
		result.put("firstName", person.getFirstName());
		result.put("lastName", person.getLastName());
		result.put("birthDate", BirthDate);
		result.put("Age", Age);
		result.put("patientPartyId", person.getPartyId());
		result.put("patientType", patient.getPatientType());
		result.put("gender", person.getGender());
		result.put("patientUserLoginId", UserLoginId);
		result.put("primaryPhone",
				Utils.getFormatedPhoneNumber(userLogin.getPrimaryPhone(), userLogin.getCountryCode()));
		result.put("doctorUserLoginId", CurrentUserUtils.getUserLoginId());
		String grandParentId = commonService.getGrandParentIdByPartyIdAndGrandParentId(patientPartyId,
				CurrentUserUtils.getGrandParentId());
		if (grandParentId != null && grandParentId.equals(CurrentUserUtils.getGrandParentId())) {
			result.put("grandParentId", grandParentId);
			result.put("isSameOrganization", true);
		} else {
			result.put("isSameOrganization", false);
		}

		List<ContactDTO> contacts = commonService.getAddressAndSecondaryPhone(person.getPartyId());
		if (contacts != null && !contacts.isEmpty()) {
			result.put("contact", contacts.get(0));
		} else {
			result.put("contact", "");
		}

		Optional<EprescribingForm> optionalForm = eprescribingFormRepository
				.findByPartyId(CurrentUserUtils.getPartyId());
		String formStatus = "";
		if (optionalForm.isPresent()) {
			EprescribingForm form = optionalForm.get();
			formStatus = form.getEPrescribingStatus();
		} else {
			formStatus = "Not_Submitted";
		}
		result.put("ePrescribingFormStatus", formStatus);

		String statusFromDb = labOrderFormRepository.findLabOrderStatusByPartyIdTo(CurrentUserUtils.getPartyId());
		result.put("eLabFormStatus", Utils.isEmpty(statusFromDb) ? "Not_Submitted" : statusFromDb);

		// Add visit data only if visitId is provided
		if (visitId != null && !visitId.isEmpty()) {
			HealthCareVisit visit = healthCareVisitRepository.findById(visitId)
					.orElseThrow(() -> new RuntimeException("Visit not found"));

			String createdDoctorPartyId = visit.getCreatedDoctorPartyId();
			String doctorPartyId = visit.getDoctorPartyId();

			List<String> fromSpecialties = userRepo.findAllSpecialtyNamesByPartyId(createdDoctorPartyId);
			String createdBySpec = fromSpecialties.isEmpty() ? null : fromSpecialties.get(fromSpecialties.size() - 1);
			
			List<String> toSpecialties = userRepo.findAllSpecialtyNamesByPartyId(doctorPartyId);
			String updatedBySpec = toSpecialties.isEmpty() ? null : toSpecialties.get(toSpecialties.size() - 1);

			String createdBy = commonService.getFullNameWithTitleByPartyId(createdDoctorPartyId);
			String updatedBy = commonService.getFullNameWithTitleByPartyId(doctorPartyId);

			result.put("visitId", visit.getHealthCareVisitId());

			String userTimezone = CurrentUserUtils.getTimeZone();
			
		    if (calendarRepository.existsByHealthCareVisitId(visit.getHealthCareVisitId())) {
	             DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	             result.put("createdOn", visit.getFromDate() != null ?
	             visit.getFromDate().toLocalDateTime().format(formatter) : null);
	             result.put("updatedOn", visit.getThruDate() != null ?
	             visit.getThruDate().toLocalDateTime().format(formatter) : null);
		    }else {
		          result.put("createdOn", Utils.convertIstToUserTimezone(visit.getFromDate(), userTimezone));
		          result.put("updatedOn", Utils.convertIstToUserTimezone(visit.getThruDate(), userTimezone));
		    }

			// result.put("createdOn", visit.getFromDate() != null ?
			// visit.getFromDate().toLocalDateTime().format(formatter) : null);
			// result.put("updatedOn", visit.getThruDate() != null ?
			// visit.getThruDate().toLocalDateTime().format(formatter) : null);
			result.put("doctorPartyId", doctorPartyId);
			result.put("createdBySpec", createdBySpec);
			result.put("updatedBySpec", updatedBySpec);
			result.put("createdBy", createdBy);
			result.put("updatedBy", updatedBy);
			result.put("followUp", calendarRepository.findFollowUpByVisitId(visitId));
			String admissionId = inpatientAdmissionTrackRepository.findAdmissionIdByHealthCareVisitId(visitId);
			String getVisitStatus = healthCareVisitStatusRepository.findStatusIdByVisitId(visitId);
			String invoiceId = healthCareVisitBillingRepository.findByVisitId(visitId);
			String isCompleted = getVisitStatus.equals("HC_VISIT_COMPLETED") ? "true" : "false";
			result.put("isCompleted", isCompleted);
			result.put("invoiceId", invoiceId);
			result.put("visitStatus", getVisitStatus);
			result.put("admissionId", admissionId);
		} else {
			String doctorPartyId = CurrentUserUtils.getPartyId();
			if (!Utils.isEmpty(doctorPartyId)) {
				List<UserSettingDTO> userSettings = commonService.getUserSettingsByLoginId(doctorPartyId);

				Map<String, Object> settingsMap = new HashMap<>();
				for (UserSettingDTO setting : userSettings) {
					settingsMap.put(setting.getSettingTypeId(), setting.getValue1());
				}
			}
		}

		PatientProfileResponseDTO responseDTO = new PatientProfileResponseDTO();
		ProfileImgDTO imageResponse = mongoDBService.getImageById("healthProfileImage", person.getPartyId(), 140, 140);
		if (!Utils.isEmpty(imageResponse)) {
			responseDTO.setProfileImage(imageResponse);
		}

		result.put("profileImage", responseDTO.getProfileImage());

		return result;
	}

	public Map<String, Object> getUserSetting() {
		List<UserSettingDTO> userSettings = commonService.getUserSettingsByLoginId(CurrentUserUtils.getPartyId());
		Map<String, Object> settingsMap = new HashMap<>();
		for (UserSettingDTO setting : userSettings) {
			settingsMap.put(setting.getSettingTypeId(), setting.getValue1());
		}
		return settingsMap;
	}

	@Transactional
	public String createVisit(String patientPartyId, String doctorPartyId, LocalDateTime fromDate) {

		// Generate unique visit ID
		String visitId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT");

		Timestamp fromTimestamp = null;
		if (fromDate != null) {
			fromTimestamp = Timestamp.valueOf(fromDate);
		}

		// Create and save HealthCareVisit
		HealthCareVisit visit = new HealthCareVisit();
		visit.setHealthCareVisitId(visitId);
		visit.setPatientId(patientPartyId);
		visit.setDoctorPartyId(!Utils.isEmpty(doctorPartyId) ? doctorPartyId : CurrentUserUtils.getPartyId());
		visit.setFromDate(fromDate != null ? fromTimestamp : Utils.getSQLTimestamp());
		visit.setCreatedDoctorPartyId(!Utils.isEmpty(doctorPartyId) ? doctorPartyId : CurrentUserUtils.getPartyId());
		visit.setThruDate(fromDate != null ? null : Utils.getSQLTimestamp());

		healthCareVisitRepository.save(visit); // Save visit
		inpatientEntry(patientPartyId, visitId);
		String description = "EHR Created  EHR ID:" + visitId + ".";
		auditService.ehrAuditLog("EHR", "Create", visitId, patientPartyId, visitId, description);

		return visitId;
	}

	@Transactional
	public void createVisitStatus(String visitId, String statusId) {

		// Create and save HealthCareVisitStatus
		HealthCareVisitStatusIdCK visitStatusId = new HealthCareVisitStatusIdCK(visitId, statusId,
				Utils.getSQLTimestamp());

		HealthCareVisitStatus visitStatus = new HealthCareVisitStatus();
		visitStatus.setId(visitStatusId);

		healthCareVisitStatusRepository.save(visitStatus);

	}

	@Transactional
	public void CreateAndUpdateVisitStatus(String visitId, String statusId) {

		HealthCareVisitStatusIdCK visitStatusId = new HealthCareVisitStatusIdCK(visitId, statusId,
				Utils.getSQLTimestamp());

		// Try to find an existing entry
		Optional<HealthCareVisitStatus> existingStatusOpt = healthCareVisitStatusRepository.findById(visitStatusId);

		if (existingStatusOpt.isPresent()) {
			HealthCareVisitStatus existingStatus = existingStatusOpt.get();
			existingStatus.setId(visitStatusId); // if you want to update the timestamp
			// update more fields if needed here
			healthCareVisitStatusRepository.save(existingStatus);
		} else {
			// If not found, create new
			HealthCareVisitStatus visitStatus = new HealthCareVisitStatus();
			visitStatus.setId(visitStatusId);
			healthCareVisitStatusRepository.save(visitStatus);
		}
	}

	@Transactional
	public void createVisitReason(String visitId, String description, String appointmentType, String appointmentFlag,
			String appointmentDescription) {

		// Save data in visit reason table
		appointmentType = (appointmentType != null && !appointmentType.isEmpty()) ? appointmentType : null;
		appointmentFlag = (appointmentFlag != null && !appointmentFlag.isEmpty()) ? appointmentFlag : null;
		HealthCareVisitReason healthCareVisitReason = new HealthCareVisitReason();
		String visitReasonId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON");
		healthCareVisitReason.setId(visitReasonId);
		HealthCareVisit visit = new HealthCareVisit();
		visit.setHealthCareVisitId(visitId);
		healthCareVisitReason.setVisit(visit);
		healthCareVisitReason.setDescription(description);
		healthCareVisitReason.setTriage(appointmentType);
		if (appointmentType.equalsIgnoreCase("Custom")) {
			healthCareVisitReason.setTriageDesc(appointmentDescription);
		}
		healthCareVisitReason.setAppointmentFlag(appointmentFlag);
		healthCareVisitReasonRepository.save(healthCareVisitReason);

	}

	@Transactional
	public void createVisitReason(String visitId, String description) {
		createVisitReason(visitId, description, null, null, null);
	}

	@Transactional
	public ResponseEntity<Map<String, String>> updateVisit(String visitId) {

		// Fetch visit
		Optional<HealthCareVisit> visitOptional = healthCareVisitRepository.findById(visitId);
		if (visitOptional.isEmpty()) {
			return ResponseEntity.badRequest().body(Map.of("status", "error", "message", "Visit not found"));
		}

		HealthCareVisit visit = visitOptional.get();
		visit.setDoctorPartyId(CurrentUserUtils.getPartyId());
		visit.setThruDate(Utils.getSQLTimestamp());
		healthCareVisitRepository.save(visit);

		// Update or insert visit status
		healthCareVisitStatusRepository.updateStatusByVisitId(visitId, "HC_VISIT_IN_PROGRESS", Utils.getSQLTimestamp());
		updateQueueStatus(visitId);

		return ResponseEntity.ok(Map.of("status", "success", "message", "Visit updated successfully"));
	}

	@Transactional
	public void updateVisitStatus(String visitId) {
		healthCareVisitStatusRepository.updateStatusByVisitId(visitId, "HC_VISIT_SIGNED_IN", Utils.getSQLTimestamp());
	}

	@Transactional
	public ResponseEntity<Map<String, Object>> completeEHRVisit(VisitCompleteDTO request) {
		Map<String, Object> response = new HashMap<>();

		if (request.getVisitId() == null || request.getVisitId().trim().isEmpty()) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
		}

		if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
		}

		return userLoginRepository.findUserLoginCredentials(request.getUserLoginId())
				.<ResponseEntity<Map<String, Object>>>map(credentials -> {
					if (!credentials.getCurrentPassword().equals(request.getPassword())) {
						throw new GlobalException(ResponseMessage.INCORRECT_PASSWORD);
					}

					Optional<HealthCareVisit> optionalVisit = healthCareVisitRepository.findById(request.getVisitId());
					if (optionalVisit.isPresent()) {
						HealthCareVisit visit = optionalVisit.get();
						// visit.setFromDate(request.getVisitDate());
						// visit.setThruDate(new Timestamp(System.currentTimeMillis()));

						Timestamp currentSqlTime = Utils.getSQLTimestamp();
						LocalDate date = request.getVisitDate().toLocalDateTime().toLocalDate();
						LocalTime currentTime = currentSqlTime.toLocalDateTime().toLocalTime();
						LocalDateTime combined = LocalDateTime.of(date, currentTime);
						visit.setFromDate(Timestamp.valueOf(combined));

						visit.setThruDate(Utils.getSQLTimestamp());
						healthCareVisitRepository.save(visit);

						healthCareVisitStatusRepository.updateStatusByVisitId(request.getVisitId(),
								"HC_VISIT_COMPLETED", Utils.getSQLTimestamp()

				);
						calendarRepository.findByVisitId(request.getVisitId()).ifPresent(calendar -> {
							calendar.setQueueStatus("Completed");
							calendarRepository.save(calendar);
						});

						String patientName = commonService.getFullNameWithTitleByPartyId(visit.getPatientId());

						String description = "EHR Completed EHR ID:" + request.getVisitId() + " for the patient - "
								+ patientName + "(" + visit.getPatientId() + ").";
						auditService.ehrAuditLog("EHR", "Complete", request.getVisitId(), visit.getPatientId(),
								request.getVisitId(), description);

						String msg = personRepository.findMessageNotification(CurrentUserUtils.getParentId());
						String messPref = userSettingRepository
								.findByPartyIdAndSettingTypeId(CurrentUserUtils.getParentId(), "messPref:");

						if (!Utils.isEmpty(msg) && msg.equals("Y")) {
							if (messPref != null && !messPref.isBlank()) {
								Map<Integer, Boolean> resultMap = Arrays.stream(messPref.split(" "))
										.map(s -> s.split(":")).filter(a -> a.length == 2).collect(Collectors
												.toMap(a -> Integer.parseInt(a[0]), a -> Boolean.parseBoolean(a[1])));

								if (Boolean.TRUE.equals(resultMap.get(0))) {
									// EHR completed message sent to patient internal message
									SendMessageDTO dto = new SendMessageDTO();
									dto.setPartyIdFrom(CurrentUserUtils.getPartyId());
									dto.setPartyIdTo(visit.getPatientId());
									dto.setSubject("EHR Completed");
									dto.setMessage(description);
									messagesService.saveMessage(dto);
								}
								if (Boolean.TRUE.equals(resultMap.get(2))) {
									// EHR completed message sent to doctor/user internal message
									SendMessageDTO dto = new SendMessageDTO();
									dto.setPartyIdFrom(CurrentUserUtils.getPartyId());
									dto.setPartyIdTo(visit.getCreatedDoctorPartyId());
									dto.setSubject("EHR Completed");
									dto.setMessage(description);
									messagesService.saveMessage(dto);
								}
							}
						}

						String status = userSettingRepository
								.findEhrCompleteStatusByPartyId(CurrentUserUtils.getPartyId());
						if (!Utils.isEmpty(status) && status.equalsIgnoreCase("true")) {
							String users = userSettingRepository
									.findEhrCompleteUserListByPartyId(CurrentUserUtils.getPartyId());
							List<String> usersList = Utils.convertStringToArray(users);
							if (usersList != null && !usersList.isEmpty()) {
								for (String userId : usersList) {
									if (!visit.getCreatedDoctorPartyId().equals(userId)) {
										SendMessageDTO dto = new SendMessageDTO();
										dto.setPartyIdFrom(CurrentUserUtils.getPartyId());
										dto.setPartyIdTo(userId);
										dto.setSubject("EHR Completed");
										dto.setMessage(description);
										messagesService.saveMessage(dto);
									}
								}
							}
						}

						response.put("message", "This visit has been completed.");
						response.put("status", true);
						return ResponseEntity.ok(response);
					} else {
						throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND);
					}
				}).orElseGet(() -> {
					throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND);

				});
	}

	public ResponseDTO<Object> deleteEHR(String visitId) {

		if (Utils.isEmpty(visitId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
		}

		List<HealthCareVisitStatus> visitStatusList = healthCareVisitStatusRepository.findByVisitId(visitId);
		String patientPartyId = healthCareVisitRepository.findPatientIdByVisitId(visitId);

		if (visitStatusList != null && !Utils.isEmpty(visitStatusList)) {
			HealthCareVisitStatus status = visitStatusList.get(0);

			String VisitStatus = status.getStatusItem().getStatusId().toString() != null
					? status.getStatusItem().getStatusId().toString()
					: "";
			if (VisitStatus.equals("HC_VISIT_COMPLETED")) {
				throw new GlobalException(ResponseMessage.SERVER_UNAVAILABLE);
			} else {

				List<HealthCareVisitReason> reasons = healthCareVisitReasonRepository
						.findAllByVisit_HealthCareVisitId(visitId);
				List<HealthCareDelivery> deliveries = healthCareDeliveryRepository.findByHealthCareVisitId(visitId);

				// Remove Image Files
				healthCareAttachFileCleanerService.deleteAllAttachmentsByVisitId(visitId);

				healthCareVisitReasonRepository.deleteByVisitId(visitId);

				if (!Utils.isEmpty(reasons)) {
					for (HealthCareVisitReason reason : reasons) {
						if (reason.getDiagnosis() != null) {
							healthCareDiagnosisRepository.deleteById(reason.getDiagnosis().getHealthCareDiagnosisId());
						}
						if (reason.getSymptom() != null) {
							healthCareSymptomRepository.deleteById(reason.getSymptom().getHealthCareSymptomId());
						}
						if (reason.getGoal() != null) {
							healthCareGoalsRepository.deleteById(reason.getGoal().getHealthCareGoalId());
						}
						if (reason.getDevice() != null) {
							healthCareImplantableDevicesRepository
									.deleteById(reason.getDevice().getHealthCareDeviceId());
						}
					}
				}

				if (!Utils.isEmpty(deliveries)) {
					for (HealthCareDelivery delivery : deliveries) {
						if (delivery.getHealthCareVisitId() != null) {
							healthCareDrugRepository.deleteByDeliveryId(delivery.getId());
							healthCareDrugOrderTransactionRepository.deleteByDeliveryId(delivery.getId());
							healthCareProcedureRepository.deleteByDeliveryId(delivery.getId());
						}
					}
				}

				healthCareDeliveryRepository.deleteByVisitId(visitId);

				List<String> drugOrderIdsToDelete = healthCareDrugOrderRepository
						.findAllDrugIdsByhealthCareVisitId(visitId);
				if (!Utils.isEmpty(drugOrderIdsToDelete)) {
					healthCareDrugOrderRepository.deleteAllById(drugOrderIdsToDelete);
				}

				// Update HEALTH_CARE_CALENDAR table and the value HEALTH_CARE_VISIT_ID is NULL
				updateQueueStatusOnVisitDelete(visitId);

				healthCareVisitStatusRepository.deleteByVisitId(visitId);

				healthCareReferRepository.deleteByVisitId(visitId);

				healthCarePhysicalExaminationRepository.deleteByVisitId(visitId);

				healthCareResultsRepository.deleteByVisitId(visitId);
				healthCareLaboratoryRepository.deleteByVisitId(visitId);
				healthCareLabTestOrderRepository.deleteByVisitId(visitId);
				healthCareVaccineRepository.deleteByVisitId(visitId);
				healthCareVisitStatusRepository.deleteByVisitId(visitId);
				healthCareAllergyRepository.deleteByVisitId(visitId);

				healthCareFamilyRepository.deleteByVisitId(visitId);
				healthCareSocialRepository.deleteByVisitId(visitId);
				healthCareVisitFollowUpRepository.deleteByVisitId(visitId);
				healthCareClinicalHistoryRepository.deleteByVisitId(visitId);

				// delete to specialty module
				healthCareCardiologyRepository.deleteByVisitId(visitId);
				healthCareDiabetesRepository.deleteByVisitId(visitId);
				healthCareOphthalmologyRepository.deleteByVisitId(visitId);
				healthCareOtalaryngologyRepository.deleteByVisitId(visitId);
				healthCareNeurologyRepository.deleteByVisitId(visitId);
				healthCarePediatricsRepository.deleteByVisitId(visitId);
				healthCareDermatologyRepository.deleteByVisitId(visitId);
				healthCareOrthopedicsRepository.deleteByVisitId(visitId);
				healthCareDentalRepository.deleteByVisitId(visitId);
				healthCareGynecologyRepository.deleteByVisitId(visitId);
				healthCareDrugRepository.deleteByDeliveryId(visitId);
				healthCareOncologyRepository.deleteByVisitId(visitId);
				healthCarePulmonologyRepository.deleteByVisitId(visitId);
				healthCareUrologyRepository.deleteByVisitId(visitId);
				healthCareGastroenterologyRepository.deleteByVisitId(visitId);
				healthcarephysiotherapyRepository.deleteByVisitId(visitId);
				// healthCareDrugOrderRepository.deleteByVisitId(visitId);

				healthCareVisitRepository.deleteById(visitId);

				String description = "EHR deleted  EHR ID:" + visitId + ".";
				auditService.ehrAuditLog("EHR", "Delete", visitId, patientPartyId, visitId, description);
			}
		}

		return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);

	}

	@Transactional
	public String createHealthRecord(String patientPartyId) {
		String visitId = createVisit(patientPartyId, CurrentUserUtils.getPartyId(), null);
		createVisitStatus(visitId, AppConstants.VISIT_IN_PROGRESS);
		return visitId;
	}

	@Transactional
	public String updateHealthRecord(String visitId) {
		healthCareVisitRepository.findById(visitId).ifPresentOrElse(visit -> {
			visit.setDoctorPartyId(
					!Utils.isEmpty(visit.getPatientId()) && visit.getPatientId().equals(CurrentUserUtils.getPartyId())
							? CurrentUserUtils.getGrandParentId()
							: CurrentUserUtils.getPartyId());
			visit.setThruDate(Utils.getSQLTimestamp());
			healthCareVisitRepository.save(visit);
			healthCareVisitStatusRepository.updateStatusByVisitId(visitId, AppConstants.VISIT_IN_PROGRESS,
					Utils.getSQLTimestamp());
			updateQueueStatus(visitId);
		}, () -> {
			throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Visit not found" + visitId);
		});
		return visitId;
	}

	public ResponseEntity<List<Object[]>> getVisitSummaries(String patientPartyId) {
		List<Object[]> visitSummaries = healthCareVisitRepository.findVisitSummariesByPartyId(patientPartyId);
		if (visitSummaries.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(visitSummaries);
	}

	@Transactional
	public void updateQueueStatus(String visitId) {
		calendarRepository.findByVisitId(visitId).ifPresent(calendar -> {
			String partyId = calendar.getPartyId();
			LocalDate date = calendar.getDate();
			List<HealthCareCalendar> inProgressCalendars = calendarRepository
					.findByPartyIdAndDateAndQueueStatus(partyId, date, "inProgress");
			for (HealthCareCalendar inProgress : inProgressCalendars) {
				if (!inProgress.getHealthCareVisitId().equals(visitId)) {
					inProgress.setQueueStatus("Complete");
					calendarRepository.save(inProgress);
				}
			}
			calendar.setQueueStatus("inProgress");
			calendarRepository.save(calendar);
		});
	}

	@Transactional
	public void completePreviousInProgressAppointments(String partyId) {
		LocalDate today = LocalDate.now();
		List<HealthCareCalendar> inProgressAppointments = calendarRepository.findByPartyIdAndDateAndQueueStatus(partyId,
				today, "inProgress");
		for (HealthCareCalendar calendar : inProgressAppointments) {
			calendar.setQueueStatus("Complete");
		}
		calendarRepository.saveAll(inProgressAppointments);
	}

	private void updateQueueStatusOnVisitDelete(String visitId) {
		List<HealthCareCalendar> calendarList = calendarRepository.findByHealthCareVisitId(visitId);
		if (!Utils.isEmpty(calendarList)) {
			for (HealthCareCalendar calendar : calendarList) {
				calendar.setQueueStatus("Complete");
			}
			calendarRepository.saveAll(calendarList);
		}
	}

	public List<VisitSummaryDTO> getVisitsByPartyId(String patientPartyId) {
		List<Object[]> results = healthCareVisitRepository.findLastFiveVisitsByPartyId(patientPartyId);

		return results.stream().map(row -> new VisitSummaryDTO(row[0] != null ? row[0].toString() : null, // visitId
				row[1] != null ? row[1].toString() : null, // createdOn
				row[2] != null ? row[2].toString() : null, // updatedOn
				row[3] != null ? row[3].toString() : null, // doctorName
				row[4] != null ? row[4].toString() : null, // visitDescription
				row[5] != null ? row[5].toString() : null // visitStatus
		)).toList();
	}

	public ResponseEntity<String> importNewHealthRecord(String patientId) {
		Optional<PartyRelationshipType> relationshipType = partyRelationshipTypeRepository
				.findByPartyRelationshipTypeId("GROUP_ROLLUP");
		if (relationshipType.isPresent()) {

			// Ensure party_role entry exists for 'HOSPITAL'
			Optional<RoleType> partyRoleFrom = roleTypeRepository.findByRoleTypeId(AppConstants.OWNER_ROLE);
			if (partyRoleFrom.isPresent()) {
				PartyRole newPartyRoleFrom = new PartyRole();
				newPartyRoleFrom.setPartyId(CurrentUserUtils.getGrandParentId());
				newPartyRoleFrom.setRoleTypeId(partyRoleFrom.get().getRoleTypeId());
				partyRoleRepository.save(newPartyRoleFrom);

				// Create the party relationship
				PartyRelationship partyRelationship = new PartyRelationship();
				partyRelationship.setPartyIdFrom(CurrentUserUtils.getGrandParentId());
				partyRelationship.setPartyIdTo(patientId);
				partyRelationship.setRoleTypeIdFrom(partyRoleFrom.get().getRoleTypeId());
				partyRelationship.setRoleTypeIdTo("PATIENT");
				partyRelationship.setFromDate(Utils.getSQLTimestamp());
				partyRelationship.setRelationshipType(relationshipType.get());
				// Save the relationship
				partyRelationshipRepository.save(partyRelationship);
			}
		}
		return ResponseEntity.ok(patientId);

	}

	public Map<String, Object> getPatientIdByVisitId(String visitId) {
		Map<String, Object> response = new HashMap<>();
		String primaryPhone;
		String mobileCountryCode;
		String patientId = healthCareVisitRepository.findPatientIdByVisitId(visitId);
		String doctorId = healthCareVisitRepository.findDoctorIdByVisitId(visitId);
		String ownerParentId = commonService.getGrandParentIdByPartyId(doctorId);
		boolean isNotOwnerOrganization = false;
		if (patientId != null) {
			response.put("patientId", patientId);
		}
		String grandParentId = commonService.getGrandParentIdByPartyIdAndGrandParentId(patientId,
				CurrentUserUtils.getGrandParentId());
		boolean isSameOrganization = false;
		if (grandParentId != null && grandParentId.equals(CurrentUserUtils.getGrandParentId())) {
			isSameOrganization = true;
			response.put("grandParentId", grandParentId);
			response.put("isSameOrganization", true);
		} else {
			String patientParentId = commonService.getIsSameOrganization(patientId);
			if (patientParentId != null) {
				grandParentId = commonService.getGrandParentIdByPartyId(patientParentId);
				String ownerGrandParentId = commonService.getGrandParentIdByPartyId(grandParentId);
				if (ownerGrandParentId.equals(CurrentUserUtils.getGrandParentId())) {
					response.put("isSameOrganization", true);
					isSameOrganization = true;
				} else {
					response.put("isSameOrganization", false);
					isSameOrganization = false;
				}
			} else {
				response.put("isSameOrganization", false);
				isSameOrganization = false;
			}
		}
		String createdDoctorId = healthCareVisitRepository.findCreatedDoctorIdByVisitId(visitId);
		boolean isCreatedBySameOrganization = false;
		String createdParentId = commonService.getParentIdByPartyId(createdDoctorId);
		if (createdParentId.equals(CurrentUserUtils.getGrandParentId())) {
			isCreatedBySameOrganization = true;
			response.put("isCreatedBySameOrganization", isCreatedBySameOrganization);
		} else {
			isCreatedBySameOrganization = false;
			response.put("isCreatedBySameOrganization", isCreatedBySameOrganization);
		}
		if (ownerParentId.equals(CurrentUserUtils.getGrandParentId())) {
			isNotOwnerOrganization = false;
			response.put("isNotOwnerOrganization", isNotOwnerOrganization);
		} else {
			isNotOwnerOrganization = true;
			response.put("isNotOwnerOrganization", isNotOwnerOrganization);
		}

		if (!isSameOrganization) {
			Optional<UserPhoneDTO> result = userLoginRepo.findUserLoginAndPhoneDetails(patientId);

			if (result.isPresent()) {
				UserPhoneDTO userLogin = result.get();
				primaryPhone = userLogin.getPrimaryPhone();
				mobileCountryCode = userLogin.getMobileCountryCode();
				response.put("primaryPhone", primaryPhone);
				response.put("mobileCountryCode", mobileCountryCode);
			} else {
				throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Mobile number not found this patient");
			}
		}
		return response;
	}

	public Map<String, Object> getMobileNumberByPatientId(String patientId) {
		Map<String, Object> response = new HashMap<>();
		String primaryPhone;
		String mobileCountryCode;
		Optional<UserPhoneDTO> result = userLoginRepo.findUserLoginAndPhoneDetails(patientId);

		if (result.isPresent()) {
			UserPhoneDTO userLogin = result.get();
			primaryPhone = userLogin.getPrimaryPhone();
			mobileCountryCode = userLogin.getMobileCountryCode();
			response.put("primaryPhone", primaryPhone);
			response.put("mobileCountryCode", mobileCountryCode);
		} else {
			return null;
		}
		return response;
	}

	public Map<String, Object> saveAndGetOTP(String patientId) {
		Map<String, Object> response = new HashMap<>();
		Optional<Patient> patientdto = patientRepo.findByPartyId(patientId);
		if (patientdto.isPresent()) {
			long nowEpoch = System.currentTimeMillis() / 1000;
//		        String today = Long.toString(nowEpoch / 86400); // number of days since epoch

			int todayCount = 0;

			if (patientdto.get().getLastUpdatedStamp() != null) {
				LocalDate lastUpdatedDate = patientdto.get().getLastUpdatedStamp().toLocalDate();
				LocalDate currentDate = LocalDate.now();

				if (lastUpdatedDate.isBefore(currentDate)) {
					// Reset OTP count because it's a new day
					todayCount = 0;
				} else if (patientdto.get().getOtpCount() != null) {
					todayCount = Integer.parseInt(patientdto.get().getOtpCount());
				}
			}

			if (todayCount >= 1000) {
				throw new RuntimeException("Daily OTP limit reached for this number.");
			} else {
				todayCount++;
			}

			// generate 6 digit OTP
			String otp = String.format("%06d", new Random().nextInt(999999));
			long expiryEpoch = nowEpoch + (10 * 60); // valid for 10 minutes
			patientdto.get().setOtp(otp);
			patientdto.get().setOtpExpiry(Long.toString(expiryEpoch));
			patientdto.get().setOtpCount(Integer.toString(todayCount));
			Patient patientresult = patientRepo.save(patientdto.get());
			response.put("receviedOTP", patientresult.getOtp());
			response.put("expiryOTPTime", patientresult.getOtpExpiry());
			response.put("OTPCount", patientresult.getOtpCount());
			UserLogin userLogin = userLoginRepository.findByPartyId(patientId)
					.orElseThrow(() -> new RuntimeException("User login not found"));
			
			smsTemplateGeneratorService.importPatientRecord(userLogin.getMobileCountryCode(), userLogin.getPrimaryPhone(), otp, userLogin.getPartyId());
		}
		return response;
	}

	public List<String> getAllVisitIds(String patientId) {
		return healthCareVisitRepository.findAllVisitIdsByPatientId(patientId);
	}

	private void inpatientEntry(String patientPartyId, String visitId) {

		String patientType = patientRepo.findPatientTypeByPartyId(patientPartyId);
		boolean isInpatient = !Utils.isEmpty(patientType) && patientType.equals("IN");

		if (isInpatient && CurrentUserUtils.getPlan().contains(AppConstants.ENTERPRISE)) {
			List<Object[]> results = inpatientAdmissionRepository.getRoomAndBedByPatientId(patientPartyId);

			if (!Utils.isEmpty(results)) {
				Object[] row = results.get(0);
				String admissionId = row[0] != null ? row[0].toString() : null;
				String roomNo = row[1] != null ? row[1].toString() : null;
				String bedNo = row[2] != null ? row[2].toString() : null;
				Date date = Utils.getCurrentDate();

				InpatientAdmissionTrack track = new InpatientAdmissionTrack();
				track.setTrackId(commonService.getNextSequenceValue("INPATIENT_ADMISSION_TRACK_ID"));
				track.setHealthCareVisitId(visitId);
				if (admissionId != null) {
					inpatientAdmissionRepository.findById(admissionId).ifPresent(track::setInpatientAdmission);
				}
				track.setBedNo(bedNo);
				track.setRoomNo(roomNo);
				track.setCreatedTimestamp(date);
				track.setUpdatedTimestamp(date);
				inpatientAdmissionTrackRepository.save(track);
			}
		}
	}

}
