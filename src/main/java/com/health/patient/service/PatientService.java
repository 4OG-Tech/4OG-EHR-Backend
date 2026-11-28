package com.health.patient.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.health.common.dto.PostalAddressRequestDTO;
import com.health.common.repository.HealthCareAuditRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.external.repository.GeoRepository;
import com.health.external.service.SmsTemplateGeneratorService;
import com.health.medicalrecord.dto.ImportDTO;
import com.health.medicalrecord.service.HealthRecordImportService;
import com.health.model.entity.Party;
import com.health.model.entity.PartyProfileVisited;
import com.health.model.entity.PartyProfileVisitedIdCK;
import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PartyRelationshipType;
import com.health.model.entity.PartyRole;
import com.health.model.entity.PartyType;
import com.health.model.entity.Patient;
import com.health.model.entity.Person;
import com.health.model.entity.StatusItem;
import com.health.model.entity.UserLogin;
import com.health.model.entity.UserSetting;
import com.health.model.entity.UserSettingIdCK;
import com.health.patient.dto.CareTeamMemberDTO;
import com.health.patient.dto.DeletePatientDTO;
import com.health.patient.dto.ListPatientDTO;
import com.health.patient.dto.PatientContactDTO;
import com.health.patient.dto.PatientCsvDTO;
import com.health.patient.dto.PatientCsvImportDTO;
import com.health.patient.dto.PatientDTO;
import com.health.patient.dto.PatientProfileDTO;
import com.health.patient.dto.PatientProfileRequestDTO;
import com.health.patient.dto.PatientProfileResponseDTO;
import com.health.patient.dto.ReactivePatientDTO;
import com.health.patient.repository.PartyProfileVisitedRepository;
import com.health.patient.repository.PatientRepository;
import com.health.patient.repository.PatientSearchAndFilterRepository;
import com.health.users.dto.UserPhoneDTO;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {
	
	private final PatientSearchAndFilterRepository patientSearchAndFilterRepository;
	private final CommonService commonService;
    private final HealthCareAuditService auditService;
    private final SmsTemplateGeneratorService smsTemplateGeneratorService;
	
	private final PartyRepository partyRepo;
	private final PartyRoleRepository partyRoleRepo;
	private final PartyRelationshipRepository partyRelationshipRepo;
	private final UserLoginRepository userLoginRepo;
	private final UserSettingRepository userSettingRepo;
	private final PartyProfileVisitedRepository partyProfileVisitedRepo;
	private final PersonRepository personRepository;
	private final PatientRepository patientRepo;
    private final UserSettingRepository userSettingRepository;
    private final GeoRepository geoRepository;
    private final HealthCareAuditRepository healthCareAuditRepo;
    private final PatientProfileService patientProfileService;
    private final HealthRecordImportService healthRecordImportService;
    
    private static final String MODULE_NAME ="Patient";
	
    public Page<ListPatientDTO> getPatientListWithPagination(String search, String bloodGroup, String maritalStatus, String birthDate,
			String createdDate, String problems, String symptoms, String sort, Pageable pageable, List<String> gender, String archive, List<String> labels) {

		String dateFormat = CurrentUserUtils.getDateFormat();
		String partyId = CurrentUserUtils.getPartyId();
		String grandParentId = CurrentUserUtils.getGrandParentId();

		AtomicReference<String> searchRef = new AtomicReference<>(search);
		AtomicReference<String> birthDateRef = new AtomicReference<>(birthDate);
		AtomicReference<String> createdDateRef = new AtomicReference<>(createdDate);
		AtomicReference<List<String>> problemsICD = new AtomicReference<>();
		AtomicReference<List<String>> problemsSNOMED = new AtomicReference<>();
		AtomicReference<List<String>> problemsFreeText = new AtomicReference<>();
		AtomicReference<List<String>> symptomsICD = new AtomicReference<>();
		AtomicReference<List<String>> symptomsFreeText = new AtomicReference<>();

		processSearchAndFilter(searchRef, birthDateRef, createdDateRef, dateFormat, problems, symptoms, problemsICD,
				problemsSNOMED, problemsFreeText, symptomsICD, symptomsFreeText);

		// Pass the updated values
		return patientSearchAndFilterRepository.findAllPatientsWithPaginated(partyId, searchRef.get(), bloodGroup, maritalStatus,
				birthDateRef.get(), createdDateRef.get(), problemsICD.get(), problemsSNOMED.get(), problemsFreeText.get(),
				symptomsICD.get(), symptomsFreeText.get(), grandParentId, pageable, sort, gender, archive, labels)
				.map(obj -> mapToPatientDTO(obj, dateFormat));
	}
	
	public List<PatientCsvDTO> getPatientListWithoutPagination(String search, String bloodGroup, String maritalStatus, String birthDate,
			String createdDate, String problems, String symptoms, String sort, List<String> gender, String archive, List<String> labels) {

		String dateFormat = CurrentUserUtils.getDateFormat();
		String partyId = CurrentUserUtils.getPartyId();
		String grandParentId = CurrentUserUtils.getGrandParentId();

		AtomicReference<String> searchRef = new AtomicReference<>(search);
		AtomicReference<String> birthDateRef = new AtomicReference<>(birthDate);
		AtomicReference<String> createdDateRef = new AtomicReference<>(createdDate);
		AtomicReference<List<String>> problemsICD = new AtomicReference<>();
		AtomicReference<List<String>> problemsSNOMED = new AtomicReference<>();
		AtomicReference<List<String>> problemsFreeText = new AtomicReference<>();
		AtomicReference<List<String>> symptomsICD = new AtomicReference<>();
		AtomicReference<List<String>> symptomsFreeText = new AtomicReference<>();

		processSearchAndFilter(searchRef, birthDateRef, createdDateRef, dateFormat, problems, symptoms, problemsICD,
				problemsSNOMED, problemsFreeText, symptomsICD, symptomsFreeText);

		// Pass the updated values
		return patientSearchAndFilterRepository.findAllPatientsWithOutPaginated(partyId, searchRef.get(), bloodGroup, maritalStatus,
				birthDateRef.get(), createdDateRef.get(), problemsICD.get(), problemsSNOMED.get(), problemsFreeText.get(),
				symptomsICD.get(), symptomsFreeText.get(), grandParentId, sort, gender, archive, labels).stream()
	            .map(row -> mapToPatientCsvDTO(row, dateFormat)).toList();
	}
	
	private void processSearchAndFilter(AtomicReference<String> searchRef, AtomicReference<String> birthDate, 
			AtomicReference<String> createdDate, String dateFormat, String problems, String symptoms, AtomicReference<List<String>> problemsICD, 
			AtomicReference<List<String>> problemsSNOMED, AtomicReference<List<String>> problemsFreeText, AtomicReference<List<String>> symptomsICD, 
			AtomicReference<List<String>> symptomsFreeText) {
		if (!Utils.isEmpty(searchRef.get())) {
			searchRef.set(searchRef.get().replace("-", ""));
		}
		if (!Utils.isEmpty(createdDate.get())) {
			createdDate.set(Utils.convertDateToSQLDateFormat(createdDate.get(), dateFormat, String.class));
		}
		if (!Utils.isEmpty(birthDate.get())) {
			birthDate.set(Utils.convertDateToSQLDateFormat(birthDate.get(), dateFormat, String.class));
		}
		if (!Utils.isEmpty(problems)) {
			
			String[] arrOfStr = problems.split(",");
			List<String> snomed_diag = new ArrayList<String>();
			List<String> icd_diag = new ArrayList<String>();

			List<String> icd_diag_freetext = new ArrayList<String>();

	        for (String a : arrOfStr){

	        	String diag = a.replaceAll(",", "','");
	        	String [] parts  = diag.split("-");
	        	String part1 = parts[0]; 
	        	String part2 = ""; 
	        	
	        	if(part1.equals("ICD10")){
	        		    part2 = parts[1];
	        			icd_diag.add(part2);				        		
	        	  }
	        	if(part1.equals("SNOMED")){
        		        part2 = parts[1];
	        			snomed_diag.add(part2);			        				       
	        	}
	        	
	        	if(part1.equals("FTEXT")){
	        		part2 = parts[1];
			        icd_diag_freetext.add(part2);
	        	}
	  
	        }
	        
    		problemsICD.set(icd_diag);
    		problemsSNOMED.set(snomed_diag);
    		problemsFreeText.set(icd_diag_freetext);
		}

		if (!Utils.isEmpty(symptoms)) {
			String[] arrOfStr = symptoms.split(",");
			List<String> icd_sym = new ArrayList<String>();
			List<String> icd_sym1 = new ArrayList<String>();
			
		    ArrayList<String> icd_sym_freetext = new ArrayList<String>();

            for (String a : arrOfStr) {
                String sym = a.replaceAll(",", "','");
                String[] parts = sym.split("-");
                String part1 = parts[0];
                String part2 = "";

                if (part1.equals("ICD10")) {
                    part2 = parts[1];
                    icd_sym.add(part2);
                }
                if (part1.equals("FTEXT")) {
                    part2 = parts[1];
                    icd_sym1.add(part2);
                    icd_sym_freetext.add(part2);
                }
            }
			symptomsICD.set(icd_sym);
			symptomsFreeText.set(icd_sym_freetext);
		}
	}
	
	@Transactional
	public ResponseEntity<Map<String, String>> savePatient(PatientDTO dto, boolean status) {
	    String dateFormat = getDateFormat(dto, status);
	    String roleName = getRoleName(dto, status);
	    return createPatientEntity(dto, dateFormat, roleName, status);
	}

	@Transactional
	public ResponseEntity<Map<String, String>> savePatientForIntakeRequest(PatientDTO dto) {
//	    String dateFormat = "yyyy-MM-dd";
//	    String roleName = "HOSPITAL-OWNER";
		
		String dateFormat = null;
		//String roleName = partyRoleRepo.findRoleByPartyId(dto.getPartyId());
		String roleName = partyRelationshipRepo.findRoleByPartyId(dto.getPartyId());
	    return createPatientEntity(dto, dateFormat, roleName, false);
	}

	private String getDateFormat(PatientDTO dto, boolean status) {
	    return status 
	        ? userSettingRepo.findByPartyIdAndSettingTypeId(dto.getPartyId(), "date-format")
	        : CurrentUserUtils.getDateFormat();
	}

	private String getRoleName(PatientDTO dto, boolean status) {
	    return status 
	        ? partyRoleRepo.findRoleByPartyId(dto.getPartyId())
	        : CurrentUserUtils.getRole();
	}

	private ResponseEntity<Map<String, String>> createPatientEntity(PatientDTO dto, String dateFormat, String roleName, boolean sendActivationMail) {
	    if (!Utils.isEmpty(dto.getEmail())) {
	        dto.setEmail(dto.getEmail().trim().toLowerCase());
	    }
	    validatePatientDTO(dto, dateFormat);
	    String oldPartyId = checkPatientExist(dto);
	    if (!Utils.isEmpty(oldPartyId)) {
	        return ResponseEntity.ok(Map.of("reactive", "true", "message", "Please reactivate this patient", "patientPartyId", oldPartyId));
	    }

	    String patientPartyId = commonService.getNextSequenceValue("partyId");
	    Timestamp currentTimestamp = Utils.getSQLTimestamp();

	    // Create Party
//	    Party party = new Party();
//	    party.setPartyId(patientPartyId);
//	    PartyType partyType = new PartyType();
//	    partyType.setPartyTypeId("PERSON");
//	    party.setPartyType(partyType);
//        StatusItem status = new StatusItem();
//        status.setStatusId(AppConstants.PARTY_PENDING);
//        party.setStatus(status);
//	    party.setCreatedDate(currentTimestamp);
//	    partyRepo.save(party);
	    savePartyEntity(patientPartyId, currentTimestamp);

	    // Create UserLogin
//	    UserLogin userLogin = new UserLogin();
//	    Party partyObj = new Party();
//	    partyObj.setPartyId(patientPartyId);
//	    userLogin.setParty(partyObj);
//	    if (!Utils.isEmpty(dto.getPhone())) {
//	        Map<String, String> phoneDetails = Utils.getPhoneNumberDetails(dto.getCountryCode() + dto.getPhone(), dto.getCountryCode());
//	        userLogin.setPrimaryPhone(phoneDetails.get("countryCode") + phoneDetails.get("nationalNumber"));
//	        userLogin.setMobileNumber(phoneDetails.get("nationalNumber"));
//	        userLogin.setCountryCode(phoneDetails.get("countryCode"));
//	        userLogin.setMobileCountryCode(patientRepo.findCountryCodeByCode(dto.getMobileCountryCode()));
//		    userLogin.setIsSystem("1");
//	    }
//	    userLogin.setUserLoginId(Utils.isEmpty(dto.getEmail()) ? patientPartyId : dto.getEmail().toLowerCase());
//	    userLoginRepo.save(userLogin);
	    saveUserLoginEntity(patientPartyId, dto.getEmail(), dto.getPhone(), dto.getCountryCode(), dto.getMobileCountryCode());

	    // Create Person
//	    Person person = new Person();
//	    person.setPartyId(patientPartyId);
//	    person.setFirstName(dto.getFirstName().trim());
//	    person.setLastName(dto.getLastName().trim());
//	    person.setGender(dto.getGender().toUpperCase());
//	    person.setReminderSmsInterval("24");
//	    person.setReminderEmailInterval("24");
//	    person.setMemberId(patientPartyId);
//	    person.setEmailNotifications("Y");
//	    if (!Utils.isEmpty(dto.getBirthdate())) {
//	    	if(Utils.isEmpty(dateFormat)) {
//	    		 person.setBirthDate(Utils.convertDateToSQLDateFormat(dto.getBirthdate(), "MM/dd/yyyy", Date.class));
//	    	} else {
//	    		 person.setBirthDate(Utils.convertDateToSQLDateFormat(dto.getBirthdate(), dateFormat, Date.class));
//	    	}
//	    }
//	    personRepository.save(person);
	    savePersonEntity(null, dto.getFirstName(), null, dto.getLastName(), dto.getGender(), patientPartyId, dto.getBirthdate(), dateFormat);

	    // Create and save PartyRole
//	    PartyRole partyRole = new PartyRole();
//	    partyRole.setPartyId(patientPartyId);
//	    partyRole.setRoleTypeId(AppConstants.PATIENT_ROLE);
//	    partyRoleRepo.save(partyRole);
	    savePartyRoleEntity(patientPartyId);

	    // Create PartyRelationship
//	    PartyRelationship partyRelationship = new PartyRelationship();
//	    partyRelationship.setPartyIdFrom(dto.getPartyId());
//	    partyRelationship.setRoleTypeIdFrom(roleName);
//	    partyRelationship.setPartyIdTo(patientPartyId);
//	    partyRelationship.setRoleTypeIdTo(AppConstants.PATIENT_ROLE);
//	    partyRelationship.setFromDate(currentTimestamp);
//	    PartyRelationshipType partyRelationshipType = new PartyRelationshipType();
//	    partyRelationshipType.setPartyRelationshipTypeId("GROUP_ROLLUP");
//	    partyRelationship.setRelationshipType(partyRelationshipType);
//	    partyRelationshipRepo.save(partyRelationship);
	    savePartyRelationshipEntity(dto.getPartyId(), roleName, patientPartyId, currentTimestamp);

	    // Create UserSetting
//	    UserSetting userSetting = new UserSetting();
//	    userSetting.setId(new UserSettingIdCK(Utils.isEmpty(dto.getEmail()) ? patientPartyId : dto.getEmail(), "date-format"));
//	    userSetting.setPartyId(patientPartyId);
//	    userSetting.setValue1(dateFormat);
//	    userSettingRepo.save(userSetting);
	    saveUserSettingEntity(patientPartyId, dto.getEmail(), dateFormat);

	    // Create Patient
//	    Patient patient = new Patient();
//	    patient.setPartyId(patientPartyId);
//	    patient.setPartyIdFrom(dto.getPartyId());
//	    patient.setPatientType("OUT");
//	    patientRepo.save(patient);
	    savePatientEntity(patientPartyId, dto.getPartyId());

	    // Create PartyProfileVisited
//	    PartyProfileVisited visit = new PartyProfileVisited();
//	    visit.setId(new PartyProfileVisitedIdCK(patientPartyId, dto.getPartyId()));
//	    visit.setTimestamp(currentTimestamp);
//	    partyProfileVisitedRepo.save(visit);
	    savePartyProfileVisitedEntity(patientPartyId, dto.getPartyId(), currentTimestamp);

//	    if (!Utils.isEmpty(dto.getEmail())) {
//	    	Boolean isEmailSend = userSettingRepository.isPatientCreationEmail(CurrentUserUtils.getParentId());
//	        if(Boolean.TRUE.equals(isEmailSend)) {
//                commonService.triggerPatientActivationMail(dto.getPartyId(), patientPartyId, dto.getFirstName()
//                		+ " " + dto.getLastName(), dto.getEmail());
//	        }
//	    }
	    // Send activation email and SMS
	    sendActivationEmail(dto.getEmail(), dto.getPartyId(), patientPartyId, dto.getFirstName(), dto.getLastName());
	    
	    
	    String smsMessage="";
	    
	    if(sendActivationMail) {
	    	try {
	    	if (commonService.sentSMSCountryVerification(null)) {
        		Optional<UserPhoneDTO> result = userLoginRepo.findUserLoginAndPhoneDetails(patientPartyId);
	        	if(result.isPresent()) {
	        		UserPhoneDTO userLogin1 = result.get();
				    String primaryPhone = userLogin1.getPrimaryPhone();
				    String mobileCountryCode = userLogin1.getMobileCountryCode();
				    if ("IND".equals(mobileCountryCode) && !Utils.isEmpty(mobileCountryCode)) {
				    	smsTemplateGeneratorService.patientCreate(mobileCountryCode,primaryPhone,dto.getFirstName()+" "+dto.getLastName(), patientPartyId);
				    }
	            }
	        }
	    	}
	    	catch (Exception e) {
        		smsMessage = "SMS not sent as the limit has been reached";
			}
	    	
	    }

	    String description = "Patient Created ( UHID :"+patientPartyId+")"  ;
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Create", patientPartyId,patientPartyId, description);
	    return ResponseEntity.ok(Map.of("reactive", "false", "message", "Patient Created Successfully", "patientPartyId", patientPartyId,"smsMessage",smsMessage));
	}

    
//    @Transactional
//    public ResponseEntity<Map<String, String>> savePatient(PatientDTO patientDTO,boolean status) {
//
//    	String dateFormat ="";
//    	String roleName ="";
//    	if(status) {
//    		dateFormat = userSettingRepo.findByPartyIdAndSettingTypeId(patientDTO.getPartyId(), "date-format");
//    		roleName = partyRoleRepo.findRoleByPartyId(patientDTO.getPartyId());
//    	}
//    	else {
//    		dateFormat = CurrentUserUtils.getDateFormat();
//    		roleName = CurrentUserUtils.getRole();
//    	}
//    			
//    	validatePatientDTO(patientDTO, dateFormat);
//    	String oldPartyId = checkPatientExist(patientDTO);
//		if(!Utils.isEmpty(oldPartyId)) {
//			return ResponseEntity.ok(Map.of("reactive", "true", "message", "Please reactivate this patient", "patientPartyId", oldPartyId));
//		}
//    	String patientPartyId = commonService.getNextSequenceValue("partyId");
//        Timestamp currentTimestamp = Utils.getSQLTimestamp();
//        
//        // Create and save Party
//        Party party = new Party();
//        party.setPartyId(patientPartyId);
//        PartyType partyType = new PartyType();
//        partyType.setPartyTypeId("PERSON");
//        party.setPartyType(partyType);
//        party.setCreatedDate(currentTimestamp);
//        partyRepo.save(party);
//        
//
//        // Create and save UserLogin
//        UserLogin userLogin = new UserLogin();
//        Party partyObj = new Party();
//        partyObj.setPartyId(patientPartyId);
//        userLogin.setParty(partyObj);
//        if(!Utils.isEmpty(patientDTO.getPhone())) {
//        	// Extract phone details
//            Map<String, String> phoneDetails = Utils.getPhoneNumberDetails(patientDTO.getCountryCode() + patientDTO.getPhone(), patientDTO.getCountryCode());
//            userLogin.setPrimaryPhone(phoneDetails.get("countryCode") + phoneDetails.get("nationalNumber"));
//            userLogin.setMobileNumber(phoneDetails.get("nationalNumber"));
//            userLogin.setCountryCode(phoneDetails.get("countryCode"));
//            userLogin.setMobileCountryCode(patientRepo.findCountryCodeByCode(patientDTO.getMobileCountryCode()));
//        }
//        userLogin.setUserLoginId(Utils.isEmpty(patientDTO.getEmail()) ? patientPartyId : patientDTO.getEmail().toLowerCase());
//        userLoginRepo.save(userLogin);
//        
//        // Create and save Person
//        Person person = new Person();
//        person.setPartyId(patientPartyId);
//        person.setFirstName(patientDTO.getFirstName());
//        person.setLastName(patientDTO.getLastName());
//        person.setGender(patientDTO.getGender().toUpperCase());
//        person.setReminderSmsInterval("24");
//        person.setReminderEmailInterval("24");
//        person.setMemberId(patientPartyId);
//        person.setEmailNotifications("Y");
//        if(!Utils.isEmpty(patientDTO.getBirthdate())) {
//            person.setBirthDate(Utils.convertDateToSQLDateFormat(patientDTO.getBirthdate(), dateFormat, Date.class));
//        }
//        personRepository.save(person);
//        
//        // Create and save PartyRole
//        PartyRole partyRole = new PartyRole();
//        partyRole.setPartyId(patientPartyId);
//        partyRole.setRoleTypeId(AppConstants.PATIENT_ROLE);
//        partyRoleRepo.save(partyRole);
//        
//        // Create and save PartyRelationship
//        PartyRelationship partyRelationship = new PartyRelationship();
//        partyRelationship.setPartyIdFrom(patientDTO.getPartyId());
//        partyRelationship.setRoleTypeIdFrom(roleName);
//        partyRelationship.setPartyIdTo(patientPartyId);
//        partyRelationship.setRoleTypeIdTo(AppConstants.PATIENT_ROLE);
//        partyRelationship.setFromDate(currentTimestamp);
//        PartyRelationshipType partyRelationshipType = new PartyRelationshipType();
//        partyRelationshipType.setPartyRelationshipTypeId("GROUP_ROLLUP");
//        partyRelationship.setRelationshipType(partyRelationshipType);
//        partyRelationshipRepo.save(partyRelationship);
//        
//        // Create and save UserSetting
//        UserSetting userSetting = new UserSetting();
//        UserSettingIdCK userSettingId = new UserSettingIdCK(Utils.isEmpty(patientDTO.getEmail()) ? patientPartyId : patientDTO.getEmail(), "date-format");
//        userSetting.setId(userSettingId);
//        userSetting.setPartyId(patientPartyId);
//        userSetting.setValue1(dateFormat);
//        userSettingRepo.save(userSetting);
//        
//        // Create and save Patient
//        Patient patient = new Patient();
//        patient.setPartyId(patientPartyId);
//        patient.setPartyIdFrom(patientDTO.getPartyId());
//        patient.setPatientType("OUT");
//        patientRepo.save(patient);
//        
//        // Create and save PartyProfileVisited
//        PartyProfileVisited partyProfileVisited = new PartyProfileVisited();
//	    PartyProfileVisitedIdCK partyProfileVisitedId = new PartyProfileVisitedIdCK(patientPartyId, patientDTO.getPartyId());
//	    partyProfileVisited.setId(partyProfileVisitedId);
//        partyProfileVisited.setTimestamp(currentTimestamp);
//        partyProfileVisitedRepo.save(partyProfileVisited);
//        
//        if(!Utils.isEmpty(patientDTO.getEmail())) {
//        	if(Utils.isEmpty(!status)) {
//        		commonService.triggerPatientActivationMail(patientDTO.getPartyId(), patientPartyId, 
//            			patientDTO.getFirstName() + " " + patientDTO.getLastName(), patientDTO.getEmail());
//        	}
//        }
//        return ResponseEntity.ok(Map.of("reactive", "false", "message", "Patient Created Successfully", "patientPartyId", patientPartyId));
//    }
    
    
    @Transactional
    public ResponseEntity<Map<String, String>> deletePatients(DeletePatientDTO deletePatientDTO) {
        List<String> patientIds = deletePatientDTO.getPatientPartyIds();
        
        if (Utils.isEmpty(patientIds)) {
            return ResponseEntity.badRequest().body(Map.of("error", "No patients provided for deletion"));
        }

        try {
            partyRepo.bulkUpdateStatus(patientIds, "PARTY_CANCELLED");
//            for(String partyIdTo : patientIds) {
//            	String grandParentId = commonService.getGrandParentIdByPartyIdAndGrandParentId(partyIdTo,CurrentUserUtils.getGrandParentId());
//            	if(grandParentId.equals(CurrentUserUtils.getGrandParentId())) {
//            		partyRelationshipRepo.deleteByPartyIdFromAndPartyIdTo(CurrentUserUtils.getGrandParentId(), partyIdTo);
//            	}else {
//                String parentId = commonService.getGrandParentIdByPartyId(partyIdTo);
//                String partyIdFrom = commonService.getGrandParentIdByPartyId(parentId);
//	                if(partyIdFrom.equals(CurrentUserUtils.getGrandParentId())) {
//	                	partyRelationshipRepo.deleteByPartyIdFromAndPartyIdTo(parentId, partyIdTo);
//	                }
//            	}
//            	partyRelationshipRepo.findGrandParentIdByPartyId(CurrentUserUtils.getGrandParentId(), partyIdTo);
//            partyRelationshipRepo.deleteByPartyIdToIn(patientIds);
//            }
            partyRelationshipRepo.deleteByPartyIdToIn(patientIds);
            partyProfileVisitedRepo.deleteByVisitedPartyIdIn(patientIds);
            
            for (String patientPartyId : patientIds) {
            	 String description = "Patient deleted ( UHID :"+patientPartyId+")"  ;
                 auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Delete", patientPartyId,patientPartyId, description);
            }  	   

            return ResponseEntity.ok(Map.of("message", patientIds.size() > 1 ? "Patients Deleted Successfully" : "Patient Deleted Successfully"));
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.INTERNAL_SERVICE_ERROR);
        }
    }
    
    private void validatePatientDTO(PatientDTO patientDTO, String dateFormat) {
    	validatePatientEmail(patientDTO.getEmail());
        Utils.validateFirstName(patientDTO.getFirstName());
        Utils.validateLastName(patientDTO.getLastName());
        Utils.validateGender(patientDTO.getGender());
        if(!Utils.isEmpty(patientDTO.getBirthdate()))
            Utils.validateBirthdate(patientDTO.getBirthdate(), dateFormat);
//        if(!Utils.isEmpty(patientDTO.getPhone()))
//        	Utils.validPhoneNumber(patientDTO.getPhone(), patientDTO.getMobileCountryCode());
    }
    
    private String checkPatientExist(PatientDTO patientDTO) {
    	if(!Utils.isEmpty(patientDTO.getPhone())) {
//        	String phoneNumber = Utils.validPhoneNumber(patientDTO.getPhone(), patientDTO.getMobileCountryCode());
        	String phoneNumber = patientDTO.getPhone().replace("+", "");
        	String currentGrandParentId = CurrentUserUtils.getGrandParentId();

			List<Object[]> patientInfo = patientRepo.existsPatientByNameAndPhone(patientDTO.getFirstName(), patientDTO.getLastName(), phoneNumber);
			if(!Utils.isEmpty(patientInfo)) {
				for (Object[] objects : patientInfo) {
					String patientPartyId = objects[0].toString();
					String patientStatus = !Utils.isEmpty(objects[1]) ? objects[1].toString() : null;

					if("PARTY_CANCELLED".equals(patientStatus)) {
						if(healthCareAuditRepo.existsByParentIdAndPartyIdToAndTypeAndAction(currentGrandParentId,
								patientPartyId, MODULE_NAME, "Create")) {
							return patientPartyId;
						}
					} else {
						String patientGrandParentId = partyRelationshipRepo.findGrandParentIdByPartyId(patientPartyId, currentGrandParentId);
						if(!Utils.isEmpty(patientGrandParentId) && patientGrandParentId.equals(currentGrandParentId)) {
							throw new GlobalException(ResponseMessage.MOBILE_NUMBER_ALREADY_EXIST);
						}
					}
    			}
			}
        }
		return null;
    }

	private ListPatientDTO mapToPatientDTO(Object[] obj, String dateFormat) {
	    String fullName = (Utils.isEmpty(obj[0]) && Utils.isEmpty(obj[1])) ? null : obj[0].toString() + " " + obj[1].toString();
	    String gender = Utils.isEmpty(obj[2]) ? null : obj[2].toString();
	    String age = Utils.isEmpty(obj[3]) ? "0" : Utils.calculateAge(((Date) obj[3]).toLocalDate());
	    String partyId = Utils.isEmpty(obj[4]) ? null : obj[4].toString();
	    String countryCode = Utils.isEmpty(obj[5]) ? null : obj[5].toString();
	    // Get Primary Number
	    String phoneumber = Utils.isEmpty(obj[6]) ? null : Utils.getFormatedPhoneNumber(obj[6].toString(), countryCode);
	    if (Utils.isEmpty(phoneumber)) {
	        // Fetch secondary number if primary is not available
	        List<Object[]> secondaryNumbers = patientRepo.findSecondaryNumberByPartyId(partyId);
	        for (Object[] objects : secondaryNumbers) {
	            if (!Utils.isEmpty(objects) && objects.length >= 2) {
	            	phoneumber = Utils.getFormatedPhoneNumber(objects[0].toString(), objects[1].toString());
	                break; // Stop after getting the first valid number
	            }
	        }
	    }
	    // Convert timestamp to user-specific format
	    String lastVisit = Utils.isEmpty(obj[7]) 
	            ? null : Utils.convertIstToUserTimezone((Timestamp)obj[7], CurrentUserUtils.getTimeZone());
//	            : Utils.convertDateToUserFormat(obj[7].toString(), dateFormat, String.class);
	    String updatedLastVisit = Utils.isEmpty(lastVisit) ? null : lastVisit.split(" ")[0];
	    String formatedLastVisit = Utils.isEmpty(updatedLastVisit) ? null :  Utils.convertDateToUserFormat(updatedLastVisit, dateFormat, String.class);

	    String email = (Utils.isEmpty(obj[8]) || obj[8].toString().equals(partyId)) ? null : obj[8].toString();
	    String status = Utils.isEmpty(obj[9]) ? null : obj[9].toString();

	    return new ListPatientDTO(partyId, fullName, age, gender, phoneumber, email, formatedLastVisit, status);
	}
	
	@Transactional
	public ResponseEntity<Map<String, String>> reactivePatient(ReactivePatientDTO reactivePatientDTO) {
	    String patientStatus = partyRepo.getPartyStatusById(reactivePatientDTO.getPatientPartyId());
		
		if (!Utils.isEmpty(patientStatus) && !"PARTY_CANCELLED".equals(patientStatus)) {
	        return ResponseEntity.ok(Map.of("message", "This patient has already been activated.", "patientPartyId", reactivePatientDTO.getPatientPartyId()));
	    }

	    Timestamp currentTimestamp = Utils.getSQLTimestamp();
        
		String partyRoleType = CurrentUserUtils.getRole();

		//String partyRoleType = commonService.getRoleByPartyId(reactivePatientDTO.getPartyId());
		
	    // Create PartyRelationship and Save
	    PartyRelationship partyRelationship = new PartyRelationship();
	    partyRelationship.setPartyIdFrom(reactivePatientDTO.getPartyId());
	    partyRelationship.setRoleTypeIdFrom(partyRoleType);
	    partyRelationship.setPartyIdTo(reactivePatientDTO.getPatientPartyId());
	    partyRelationship.setRoleTypeIdTo(AppConstants.PATIENT_ROLE);
	    partyRelationship.setFromDate(currentTimestamp);
	    PartyRelationshipType partyRelationshipType = new PartyRelationshipType();
        partyRelationshipType.setPartyRelationshipTypeId("GROUP_ROLLUP");
        partyRelationship.setRelationshipType(partyRelationshipType);
	    
	    // Create PartyProfileVisited
	    PartyProfileVisited partyProfileVisited = new PartyProfileVisited();
	    partyProfileVisited.setId(new PartyProfileVisitedIdCK(reactivePatientDTO.getPatientPartyId(), reactivePatientDTO.getPartyId()));
	    partyProfileVisited.setTimestamp(currentTimestamp);

	    // Batch save
	    partyRelationshipRepo.save(partyRelationship);
	    partyRepo.reactivePatient(reactivePatientDTO.getPatientPartyId());
	    partyProfileVisitedRepo.save(partyProfileVisited);
	    
	    String description = "Patient Re-activated ( UHID :"+reactivePatientDTO.getPatientPartyId()+")"  ;
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", reactivePatientDTO.getPatientPartyId(),reactivePatientDTO.getPatientPartyId(), description);

	    return ResponseEntity.ok(Map.of("message", "The patient has been reactivated.", "patientPartyId", reactivePatientDTO.getPatientPartyId()));
	}
	
	public void downloadPatientsCsv(HttpServletResponse response, String search, String bloodGroup, String maritalStatus,
	        String birthDate, String createdDate, String problems, String symptoms, String sort, List<String> gender, 
	        String archive, List<String> labels) throws IOException {

	    response.setContentType("text/csv");
	    response.setHeader("Content-Disposition", "attachment; filename=patients.csv");

	    List<PatientCsvDTO> patients = getPatientListWithoutPagination(search, bloodGroup, maritalStatus, birthDate, createdDate, problems, symptoms, sort, gender, archive, labels);

	    try (PrintWriter writer = response.getWriter()) {
	    	writer.println("UHID,Name,Date Of Birth,Gender,Phone Number,Email,Address1,Address2,City,Country,State,PostalCode");

	        for (PatientCsvDTO p : patients) {
	            writer.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
	                    safeCsv(p.getUhid()),
	                    safeCsv(p.getName()),
	                    safeCsv(p.getDob()),
	                    safeCsv(p.getGender()),
	                    safeCsv(p.getPhone()),
	                    safeCsv(p.getEmail()),
	                    safeCsv(p.getAddress1()),
	                    safeCsv(p.getAddress2()),
	                    safeCsv(p.getCity()),
	                    safeCsv(p.getCountry()),
	                    safeCsv(p.getState()),
	                    safeCsv(p.getPostalCode())
	            );
	        }
	    }
	}

	private String safeCsv(Object value) {
	    if (value == null) return "";
	    String str = value.toString().replace("\"", "\"\"");
	    if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
	        return "\"" + str + "\"";
	    }
	    return str;
	}
	
	private PatientCsvDTO mapToPatientCsvDTO(Object[] obj, String dateFormat) {
	    String fullName = Utils.isEmpty(obj[0]) ? null : obj[0].toString();
	    String gender = null;
	    if (!Utils.isEmpty(obj[1])) {
	        String genderCode = obj[1].toString();
	        if ("M".equalsIgnoreCase(genderCode)) {
	            gender = "Male";
	        } else if ("F".equalsIgnoreCase(genderCode)) {
	            gender = "Female";
	        } else if ("O".equalsIgnoreCase(genderCode)) {
	            gender = "Other";
	        } else {
	            gender = genderCode;
	        }
	    }
	    String dob = Utils.isEmpty(obj[2]) ? null : Utils.convertDateToUserFormat(obj[2].toString(), dateFormat, String.class);
	    String partyId = Utils.isEmpty(obj[3]) ? null : obj[3].toString();
	    String countryCode = Utils.isEmpty(obj[4]) ? null : obj[4].toString();
	    // Get Primary Number
	    String phoneumber = Utils.isEmpty(obj[5]) ? null : Utils.getFormatedPhoneNumber(obj[5].toString(), countryCode);
	    if (Utils.isEmpty(phoneumber)) {
	        // Fetch secondary number if primary is not available
	        List<Object[]> secondaryNumbers = patientRepo.findSecondaryNumberByPartyId(partyId);
	        for (Object[] objects : secondaryNumbers) {
	            if (!Utils.isEmpty(objects) && objects.length >= 2) {
	            	phoneumber = Utils.getFormatedPhoneNumber(objects[0].toString(), objects[1].toString());
	                break; // Stop after getting the first valid number
	            }
	        }
	    }

	    String email = (Utils.isEmpty(obj[6]) || obj[6].toString().equals(partyId)) ? null : obj[6].toString();
	    String address1 = Utils.isEmpty(obj[7]) ? null : obj[7].toString();
	    String address2 = Utils.isEmpty(obj[8]) ? null : obj[8].toString();
	    String city = Utils.isEmpty(obj[9]) ? null : obj[9].toString();
	    String postalCode = Utils.isEmpty(obj[10]) ? null : obj[10].toString();
	    String country = Utils.isEmpty(obj[11]) ? null : obj[11].toString();
	    String state = Utils.isEmpty(obj[12]) ? null : obj[12].toString();

	    return new PatientCsvDTO(partyId, fullName, dob, gender, phoneumber, email, address1, address2, 
	            city, postalCode, state, country);
	}
	
	@Transactional
	public ResponseEntity<ResponseDTO<Object>> importPatient(MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        List<String> emails = new ArrayList<>();
        List<PatientCsvImportDTO> patients = new ArrayList<>();
        int lineNumber = 0;
		try {
            if (file.isEmpty()) {
                throw new GlobalException("Please select a CSV file to upload");
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
            	throw new GlobalException("Please upload a CSV file");
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
                String line = br.readLine();

                // Validate CSV header
                String headerValidationError = validateCsvHeader(line);
                if (!Utils.isEmpty(headerValidationError)) {
                    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, headerValidationError);
                }
                while ((line = br.readLine()) != null) {
                    // Skip completely empty lines
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] values = line.split(",", -1); // Keep trailing empty strings

                    // Check if row has only empty/whitespace values
                    boolean isEmptyRow = true;
                    for (String value : values) {
                        if (value != null && !value.trim().isEmpty()) {
                            isEmptyRow = false;
                            break;
                        }
                    }

                    // Skip rows that are completely empty
                    if (isEmptyRow) {
                        continue;
                    }

                    lineNumber++;

                    // Validate column count before accessing array
                    if (values.length < 13) {
                        throw new GlobalException(String.format("Invalid row at line %d. Expected 13 columns but found %d.", lineNumber + 1, values.length));
                    }

                    PatientCsvImportDTO patient = new PatientCsvImportDTO();
                    patient.setFirstName(cleanValue(values[0]));
                    patient.setLastName(cleanValue(values[1]));
                    patient.setMiddleName(cleanValue(values[2]));
                    patient.setTitle(cleanValue(values[3]));
                    patient.setGender(cleanValue(values[4]));
                    patient.setBirthday(cleanValue(values[5]));
                    String email = cleanValue(values[6]);
                    patient.setEmailAddress(Utils.isEmpty(email) ? email : email.trim().toLowerCase());
                    patient.setHomeStreet(cleanValue(values[7]));
                    patient.setHomeStreet2(cleanValue(values[8]));
                    patient.setHomeCity(cleanValue(values[9]));
                    patient.setHomeState(cleanValue(values[10]));
                    patient.setHomePostalCode(cleanValue(values[11]));
                    patient.setHomeCountry(cleanValue(values[12]));
//                      patient.setMobilePhone(cleanValue(values[7]));
                    validateImportPatientDTO(patient, emails);
                    patients.add(patient);
                }

                if (patients.isEmpty()) {
                    throw new GlobalException("CSV file contains only headers with no patient data.");
                }
                
                for (PatientCsvImportDTO patient : patients) {
                	String patientPartyId = commonService.getNextSequenceValue("partyId");
            	    Timestamp currentTimestamp = Utils.getSQLTimestamp();
            	    String partyId = CurrentUserUtils.getPartyId();
                	
					savePartyEntity(patientPartyId, currentTimestamp);
					saveUserLoginEntity(patientPartyId, patient.getEmailAddress(), null, null, null);
					savePersonEntity(patient.getTitle(), patient.getFirstName(), patient.getMiddleName(), patient.getLastName(), patient.getGender(), patientPartyId, patient.getBirthday(), "yyyy-MM-dd");
					savePartyRoleEntity(patientPartyId);
					savePartyRelationshipEntity(partyId, CurrentUserUtils.getRole(), patientPartyId, currentTimestamp);
					saveUserSettingEntity(patientPartyId, patient.getEmailAddress(), CurrentUserUtils.getDateFormat());
					savePatientEntity(patientPartyId, partyId);
					savePartyProfileVisitedEntity(patientPartyId, partyId, currentTimestamp);
					if(!Utils.isEmpty(patient.getHomeStreet()) || !Utils.isEmpty(patient.getHomeStreet2()) || !Utils.isEmpty(patient.getHomeCity()) || !Utils.isEmpty(patient.getHomeState()) || !Utils.isEmpty(patient.getHomePostalCode()) || !Utils.isEmpty(patient.getHomeCountry())) {
						savePostalAddress(patientPartyId, patient.getHomeStreet(), patient.getHomeStreet2(), patient.getHomeCity(), patient.getHomeState(), patient.getHomePostalCode(), patient.getHomeCountry());						
					}
					sendActivationEmail(patient.getEmailAddress(), partyId, patientPartyId, patient.getFirstName(), patient.getLastName());
				}

            }

            response.put("message", patients.size() + (patients.size() > 1 ? " patients" : " patient") + " imported successfully.");
            return ResponseEntity.ok(ResponseDTO.success(response, ResponseMessage.SAVE_SUCCESS));
        } catch (Exception e) {
            response.put("errorMsg", "Error processing CSV"+ ((patients.isEmpty()) ? "" : (" at patient " + lineNumber)) + ": " + e.getMessage() + (e.getMessage().endsWith(".") ? "" : "."));
            return ResponseEntity.ok(ResponseDTO.error(response, ResponseMessage.BAD_CLIENT_REQUEST));
        }
	}

    private String cleanValue(String value) {
        if (value == null) {
            return null;
        }
        value = value.trim();
        if (value.startsWith("'")) {
            value = value.substring(1);
        }
        if (value.endsWith("'")) {
            value = value.substring(0, value.length() - 1);
        }
        return value.isEmpty() ? null : value;
    }
    
    private void validateImportPatientDTO(PatientCsvImportDTO dto, List<String> emails) {
    	String email = dto.getEmailAddress();
    	String gender = dto.getGender();
		String title = dto.getTitle();
    	String state = dto.getHomeState();
    	String country = dto.getHomeCountry();
		String postalCode = dto.getHomePostalCode();
    	
    	Utils.validateName(dto.getFirstName(), "First name");
		Utils.validateName(dto.getLastName(), "Last name");
		if(!Utils.isEmpty(dto.getMiddleName()))
			Utils.validateName(dto.getMiddleName(), "Middle name");
		
		if(!Utils.isEmpty(title)) {
			String titleText = dto.getTitle().toLowerCase().trim();
			dto.setTitle(titleText.substring(0, 1).toUpperCase() + titleText.substring(1));
			if(!Set.of("Mr", "Mrs", "Miss", "Dr", "Capt", "Prof", "Col").contains(dto.getTitle())) {
				throw new GlobalException(ResponseMessage.INVALID_TITLE);
			}
		}
		if(Utils.isEmpty(gender)) {
			throw new GlobalException(ResponseMessage.INVALID_GENDER);
		} else {
			if (!Set.of("MALE", "FEMALE", "OTHERS").contains(gender.trim().toUpperCase())) {
	            throw new GlobalException(ResponseMessage.INVALID_GENDER);
	        }
		}
		if(!Utils.isEmpty(dto.getBirthday()))
			Utils.validateBirthdate(dto.getBirthday(), "yyyy-MM-dd");

		if(!Utils.isEmpty(email)) {
    		validatePatientEmail(email);
    		if(emails.contains(email)) {
				throw new GlobalException("Duplicate email in CSV: " + email);
			}
    		emails.add(email);
    	}
		
		if (!Utils.isEmpty(country)) {
			String countryId = geoRepository.findCountryGeoIdByGeoName(country);
			if (Utils.isEmpty(countryId)) {
				throw new GlobalException("Invalid country name: '" + country + "'. Please verify the country value in the CSV file.");
			}
			dto.setHomeCountry(countryId);

			if (!Utils.isEmpty(state)) {
				String stateId = geoRepository.findStateGeoIdByCountryGeoIdAndStateName(countryId, state);
				if (Utils.isEmpty(stateId)) {
					throw new GlobalException("Invalid state name: '" + state + "' for the specified country '" + country + "'. Please verify the values in the CSV file.");
				}
				dto.setHomeState(stateId);
			}
		} else if (!Utils.isEmpty(state)) {
			throw new GlobalException("State value '" + state + "' is provided without a country. Please specify a valid country in the CSV file.");
		}
		
		if (!Utils.isEmpty(postalCode) 
		    && !postalCode.trim().matches("^[A-Za-z0-9][A-Za-z0-9\\-\\s]{1,10}$")) {
		    throw new GlobalException("Invalid postal code.");
		}
//		if(!Utils.isEmpty(dto.getMobilePhone()))
//			Utils.validPhoneNumber(dto.getMobilePhone(), "IND");
	}
    
    private void savePartyEntity(String patientPartyId, Timestamp currentTimestamp) {
    	Party party = new Party();
	    party.setPartyId(patientPartyId);
	    PartyType partyType = new PartyType();
	    partyType.setPartyTypeId("PERSON");
	    party.setPartyType(partyType);
        StatusItem status = new StatusItem();
        status.setStatusId(AppConstants.PARTY_PENDING);
        party.setStatus(status);
	    party.setCreatedDate(currentTimestamp);
	    partyRepo.save(party);
    }
    
    private void saveUserLoginEntity(String patientPartyId, String email, String phone, String countryCode, String mobileCountryCode) {
    	UserLogin userLogin = new UserLogin();
	    Party partyObj = new Party();
	    partyObj.setPartyId(patientPartyId);
	    userLogin.setParty(partyObj);
	    if (!Utils.isEmpty(phone)) {
//  	    Map<String, String> phoneDetails = Utils.getPhoneNumberDetails(countryCode + phone, countryCode);
//	        userLogin.setPrimaryPhone(phoneDetails.get("countryCode") + phoneDetails.get("nationalNumber"));
//	        userLogin.setMobileNumber(phoneDetails.get("nationalNumber"));
//	        userLogin.setCountryCode(phoneDetails.get("countryCode"));
	    	userLogin.setPrimaryPhone(countryCode + phone);
	        userLogin.setMobileNumber(phone);
	        userLogin.setCountryCode(countryCode);
	        userLogin.setMobileCountryCode(patientRepo.findCountryCodeByCode(mobileCountryCode));
		    userLogin.setIsSystem("1");
	    }
	    userLogin.setUserLoginId(Utils.isEmpty(email) ? patientPartyId : email.trim().toLowerCase());
	    try {
	        // Flush now so a concurrent duplicate (e.g. double submit) surfaces here, not at a later query
	        userLoginRepo.saveAndFlush(userLogin);
	    } catch (DataIntegrityViolationException e) {
	        throw new GlobalException(ResponseMessage.PATIENT_ALREADY_EXIST);
	    }
	}
    
    private void savePersonEntity(String title, String firstName, String middleName, String lastName, String gender, String patientPartyId, String birthdate, String dateFormat) {
    	Person person = new Person();
	    person.setPartyId(patientPartyId);
	    person.setFirstName(firstName);
	    person.setLastName(lastName);
	    person.setMiddleName(middleName);
	    person.setPersonalTitle(title);
	    person.setGender((gender.trim().charAt(0) +"").toUpperCase());
	    person.setReminderSmsInterval("24");
	    person.setReminderEmailInterval("24");
	    person.setMemberId(patientPartyId);
	    person.setEmailNotifications("Y");
	    if (!Utils.isEmpty(birthdate)) {
	    	if(Utils.isEmpty(dateFormat)) {
	    		 person.setBirthDate(Utils.convertDateToSQLDateFormat(birthdate, "MM/dd/yyyy", Date.class));
	    	} else {
	    		 person.setBirthDate(Utils.convertDateToSQLDateFormat(birthdate, dateFormat, Date.class));
	    	}
	    }
	    personRepository.save(person);
	}
    
    private void savePatientEntity(String patientPartyId, String partyIdFrom) {
		Patient patient = new Patient();
	    patient.setPartyId(patientPartyId);
	    patient.setPartyIdFrom(partyIdFrom);
	    patient.setPatientType("OUT");
	    patientRepo.save(patient);
    }
    
    private void savePartyProfileVisitedEntity(String patientPartyId, String partyIdFrom, Timestamp currentTimestamp) {
    	PartyProfileVisited visit = new PartyProfileVisited();
	    visit.setId(new PartyProfileVisitedIdCK(patientPartyId, partyIdFrom));
	    visit.setTimestamp(currentTimestamp);
	    partyProfileVisitedRepo.save(visit);
    }
    
    private void savePartyRoleEntity(String patientPartyId) {
		PartyRole partyRole = new PartyRole();
	    partyRole.setPartyId(patientPartyId);
	    partyRole.setRoleTypeId(AppConstants.PATIENT_ROLE);
	    partyRoleRepo.save(partyRole);
	}
    
    private void savePartyRelationshipEntity(String partyIdFrom, String roleName, String patientPartyId, Timestamp currentTimestamp) {
    	PartyRelationship partyRelationship = new PartyRelationship();
	    partyRelationship.setPartyIdFrom(partyIdFrom);
	    partyRelationship.setRoleTypeIdFrom(roleName);
	    partyRelationship.setPartyIdTo(patientPartyId);
	    partyRelationship.setRoleTypeIdTo(AppConstants.PATIENT_ROLE);
	    partyRelationship.setFromDate(currentTimestamp);
	    PartyRelationshipType partyRelationshipType = new PartyRelationshipType();
	    partyRelationshipType.setPartyRelationshipTypeId("GROUP_ROLLUP");
	    partyRelationship.setRelationshipType(partyRelationshipType);
	    partyRelationshipRepo.save(partyRelationship);
    }
    
    private void saveUserSettingEntity(String patientPartyId, String email, String dateFormat) {
		UserSetting userSetting = new UserSetting();
	    userSetting.setId(new UserSettingIdCK(Utils.isEmpty(email) ? patientPartyId : email, "date-format"));
	    userSetting.setPartyId(patientPartyId);
	    userSetting.setValue1(dateFormat);
	    userSettingRepo.save(userSetting);
	}
    
    private void sendActivationEmail(String email, String partyId, String patientPartyId, String firstName, String lastName) {
	    if (!Utils.isEmpty(email)) {
	    	Boolean isEmailSend = userSettingRepository.isPatientCreationEmail(CurrentUserUtils.getParentId());
	        if(Boolean.TRUE.equals(isEmailSend)) {
                commonService.triggerPatientActivationMail(partyId, patientPartyId, firstName
                		+ " " + lastName, email);
	        }
	    }
    }
    
    private void savePostalAddress(String patientPartyId, String address1, String address2, String city, String state, String postalCode, String country) {
    	PostalAddressRequestDTO postalAddressRequestDTO = new PostalAddressRequestDTO();
    	postalAddressRequestDTO.setPartyId(patientPartyId);
    	postalAddressRequestDTO.setAddress1(address1);
        postalAddressRequestDTO.setAddress2(address2);
        postalAddressRequestDTO.setCity(city);
        postalAddressRequestDTO.setPostalCode(postalCode);
        postalAddressRequestDTO.setCountryGeoId(country);
        postalAddressRequestDTO.setStateProvinceGeoId(state);
    	commonService.savePostalAddress(postalAddressRequestDTO);
    }
    
    private void validatePatientEmail(String email) {
	    if (Utils.isEmpty(email)) return;
	    email = email.trim().toLowerCase();
	    Utils.validateEmail(email);
	    if (!userLoginRepo.existsByUserLoginId(email)) return;

	    String partyId = userLoginRepo.findOnlyPartyId(email);
	    if (Utils.isEmpty(partyId))
	        throw new GlobalException(ResponseMessage.PATIENT_ALREADY_EXIST);

	    String parentPartyId = commonService.getGrandParentIdByPartyId(partyId);
	    if (!Utils.isEmpty(parentPartyId) && !Objects.equals(parentPartyId, CurrentUserUtils.getGrandParentId())) {
	        throw new GlobalException(ResponseMessage.EMAIL_ALREADY_EXIST_ANOTHER_ACCOUNT);
	    }
	    throw new GlobalException(ResponseMessage.PATIENT_ALREADY_EXIST);
	}

    private String validateCsvHeader(String headerLine) {
        if (Utils.isEmpty(headerLine)) {
            return "CSV file is empty or missing header row.";
        }

        String[] headers = headerLine.split(",");

        // Define expected headers (case-insensitive comparison)
        String[] expectedHeaders = {
            "First Name",
            "Last Name",
            "Middle Name",
            "Title",
            "Gender",
            "Birthday(yyyy-MM-dd)",
            "E-mail Address",
            "Home Street",
            "Home Street 2",
            "Home City",
            "Home State",
            "Home Postal Code",
            "Home Country"
        };

        // Check if we have exactly 13 columns
        if (headers.length != expectedHeaders.length) {
            StringBuilder expectedHeadersList = new StringBuilder();
            for (int i = 0; i < expectedHeaders.length; i++) {
                expectedHeadersList.append((i + 1)).append(". ").append(expectedHeaders[i]);
                if (i < expectedHeaders.length - 1) {
                    expectedHeadersList.append(", ");
                }
            }
            return String.format("Invalid CSV header format. Expected %d columns but found %d. Required headers are: %s",
                expectedHeaders.length, headers.length, expectedHeadersList.toString());
        }

        // Validate each header
        for (int i = 0; i < expectedHeaders.length; i++) {
            String header = headers[i].trim();
            // Remove quotes if present
            if (header.startsWith("\"") && header.endsWith("\"")) {
                header = header.substring(1, header.length() - 1);
            }

            if (!header.equalsIgnoreCase(expectedHeaders[i])) {
                log.error("CSV header validation failed. Expected '{}' but found '{}' at column {}",
                    expectedHeaders[i], header, i + 1);
                return String.format("Invalid CSV header at column %d. Expected '%s' but found '%s'.",
                    i + 1, expectedHeaders[i], header);
            }
        }

        return null; // No errors, validation passed
    }
    
	@Transactional
    public ResponseEntity<Map<String, Object>> importPatientAndEHR(ImportDTO importDTO) {
    	importPatient(importDTO);
	    Map<String, Object> ehrInfo = healthRecordImportService.importEHRModules(importDTO);
	    return ResponseEntity.ok(Map.of("newSingleVisitId", Utils.isEmpty(ehrInfo) ? "" : ehrInfo.get("newSingleVisitId") , "message", "Patient & EHR imported Successfully", "patientPartyId", importDTO.getNewPatientId()));
    }
    
	public ResponseEntity<Map<String, String>> importPatient(ImportDTO importDTO) {
		updateImportedPatientEntity(importDTO.getPatientId(), CurrentUserUtils.getGrandParentId());
		PatientProfileResponseDTO responseDTO = patientProfileService.getPatientProfile(importDTO.getPatientId());
		String patientPartyId = commonService.getNextSequenceValue("partyId");
		importDTO.setNewPatientId(patientPartyId);
	    Timestamp currentTimestamp = Utils.getSQLTimestamp();
		PatientDTO dto=new PatientDTO();
	    String dateFormat = getDateFormat(dto, true);
	    dto.setFirstName(responseDTO.getPersonalInformation().getFirstName());
	    dto.setLastName(responseDTO.getPersonalInformation().getLastName());
	    dto.setGender(responseDTO.getPersonalInformation().getGender());
	    dto.setPartyId(CurrentUserUtils.getGrandParentId());
	    dto.setBirthdate(Utils.isEmpty(responseDTO.getPersonalInformation().getBirthDate()) ? null : responseDTO.getPersonalInformation().getBirthDate().toString());
	    dto.setCountryCode(responseDTO.getPersonalInformation().getCountryCode());
	    dto.setMobileCountryCode(responseDTO.getPersonalInformation().getMobileCountryCode());
	    dto.setPhone(responseDTO.getPersonalInformation().getPrimaryPhone());
//	    3fa
	    
	    
	    savePartyEntity(patientPartyId, currentTimestamp);
	    saveUserLoginEntity(patientPartyId, dto.getEmail(), dto.getPhone(), dto.getCountryCode(), dto.getMobileCountryCode());
	    savePartyRoleEntity(patientPartyId);
	    savePartyRelationshipEntity(dto.getPartyId(), CurrentUserUtils.getRole(), patientPartyId, currentTimestamp);
	    saveUserSettingEntity(patientPartyId, dto.getEmail(), dateFormat);
	    savePatientEntity(patientPartyId, dto.getPartyId());
	    savePartyProfileVisitedEntity(patientPartyId, dto.getPartyId(), currentTimestamp); 
	    Person person = new Person();
	    person.setPartyId(patientPartyId);
	    person.setFirstName(dto.getFirstName());
	    person.setLastName(dto.getLastName());
	    person.setMiddleName(null);
	    person.setPersonalTitle(null);
	    person.setGender((dto.getGender().trim().charAt(0) +"").toUpperCase());
	    person.setReminderSmsInterval("24");
	    person.setReminderEmailInterval("24");
	    person.setMemberId(patientPartyId);
	    person.setEmailNotifications("Y");
	    if (!Utils.isEmpty(dto.getBirthdate())) {
	    		 person.setBirthDate(Date.valueOf(dto.getBirthdate()));
	    }
	    personRepository.save(person);
	    
	    importPatientProfile(importDTO.getPatientId(), patientPartyId);
	    
//        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"IMPORT", patientPartyId,patientPartyId, description);
	    return ResponseEntity.ok(Map.of("message", "Patient created Successfully", "patientPartyId", patientPartyId));
	    
//	    return null;
	}
	
	private void updateImportedPatientEntity(String patientPartyId, String partyIdFrom) {
	    patientRepo.findById(patientPartyId).ifPresent(existingPatient -> {
	        List<String> importedByArray = Utils.isEmpty(existingPatient.getImportedBy())
	                ? new ArrayList<>()
	                : new ArrayList<>(Utils.convertStringToArray(existingPatient.getImportedBy()));
 
	        if (!importedByArray.contains(partyIdFrom)) {
	            importedByArray.add(partyIdFrom);
	        }
	        existingPatient.setImportedBy(Utils.convertArrayToString(importedByArray));
	        patientRepo.save(existingPatient);
	    });
	}
	
//	public ResponseEntity<Map<String, String>> importPatientProfile(String patientId,String newId) {
//		PatientProfileResponseDTO patientProfileResponse = patientProfileService.getPatientProfile(patientId);
//		PatientProfileRequestDTO patientProfileRequestDTO = new PatientProfileRequestDTO();
//		ResponseDTO<Object> updatedProfile = patientProfileService.updatePatientProfile(patientProfileRequestDTO);
//		return null;
//	}
	
	public ResponseEntity<Map<String, String>> importPatientProfile(String patientId, String newId) {

	    PatientProfileResponseDTO response = patientProfileService.getPatientProfile(patientId);

	    PatientProfileRequestDTO req = new PatientProfileRequestDTO();

	    // ---------- General Information ----------
	    PatientProfileRequestDTO.GeneralInformation gi = new PatientProfileRequestDTO.GeneralInformation();
	    PatientProfileDTO p = response.getPersonalInformation();

	    if (p != null) {
	        gi.setFirstName(p.getFirstName());
	        gi.setLastName(p.getLastName());
	        gi.setMiddleName(p.getMiddleName());
	        gi.setPreviousName(p.getPreviousName());
	        gi.setTitle(p.getTitle());
	        gi.setGender(p.getGender());
	        gi.setBirthdate(p.getBirthDate() != null ? p.getBirthDate().toString() : null);
	        String bloodGroupId = null;
	        String bloodGroupDesc = p.getBloodGroup();
	        if (bloodGroupDesc != null && !bloodGroupDesc.isBlank()) {
	            bloodGroupId = BLOOD_GROUP_MAP.get(bloodGroupDesc.trim());
	        }
	        gi.setBloodGroup(bloodGroupId);
	        gi.setRace(p.getRace());
	        gi.setSubRace(p.getSubRace());
	    gi.setEthnicity(p.getEthnicity());
	        gi.setGovernmentId(p.getGovernmentId());
	        gi.setInsurance(p.getInsurance());
	        gi.setMaritalStatus(p.getMaritalStatus());
	        gi.setOccupation(p.getOccupation());
	        gi.setPreferredLanguage(p.getPreferLanguage());
	        gi.setSexualOrientation(p.getSexualOrientation());
	        gi.setDeathDate(p.getDeathDate());
	        gi.setLabels(p.getLabels());
	    }

	    req.setGeneralInformation(gi);

	    // ---------- Contact Information ----------
	    PatientContactDTO contact = response.getContact();
	    PatientProfileRequestDTO.ContactInformation ci = new PatientProfileRequestDTO.ContactInformation();

	    if (contact != null) {
	        ci.setAddress1(contact.getAddress1());
	        ci.setAddress2(contact.getAddress2());
	        ci.setCity(contact.getCity());
	        ci.setState(contact.getState());
	        ci.setCountry(contact.getCountry());
	        ci.setPinCode(contact.getPostalCode());
	        ci.setNotes(contact.getNotes());
	    }

	    req.setContactInformation(ci);

	    // ---------- Alternate Contact Information ----------
	    PatientProfileRequestDTO.AlternateContactInformation aci = new PatientProfileRequestDTO.AlternateContactInformation();

	    if (contact != null) {
	        aci.setName(contact.getAlternateContactName());
	        aci.setRelationship(contact.getRelationship());
	        aci.setAlterCountryCode(contact.getAlternateCountryCode());
	        aci.setAlterMobileNumber(contact.getAlternateContactNumber());
	    }

	    req.setAlternateContactInformation(aci);

	    // ---------- Mobile Number Information ----------
	    PatientProfileRequestDTO.MobileNumberInformation mni = new PatientProfileRequestDTO.MobileNumberInformation();

	    if (p != null) {
	        mni.setMobileCountryCode(p.getMobileCountryCode());
	        mni.setCountryCode(p.getCountryCode());
	        mni.setMobileNumber(p.getMobile());
	    }

	    req.setMobileNumberInformation(mni);

	    // ---------- Secondary Mobile ----------
	    PatientProfileRequestDTO.SecondaryMobiles sm = new PatientProfileRequestDTO.SecondaryMobiles();

	    if (contact != null) {
	        sm.setCountryCode(contact.getCountryCode());
	        sm.setSecondaryMobile(contact.getSecondaryMobile());
	    }

	    req.setSecondaryMobiles(sm);

	    // ---------- User Login ID Info ----------
	    PatientProfileRequestDTO.UserLoginIdInformation uli = new PatientProfileRequestDTO.UserLoginIdInformation();
	    if (response.getPersonalInformation() != null) {
	        uli.setUserLoginId(response.getPersonalInformation().getUHiD()); // OR userLoginId if available
	    }
	    req.setUserLoginIdInformation(uli);

	    // ---------- Care Team Members ----------
	    PatientProfileRequestDTO.CareTeamMembers ctm = new PatientProfileRequestDTO.CareTeamMembers();
	    List<String> careTeamAdd = new ArrayList<>();

	    if (response.getCareTeamMembers() != null) {
	        for (CareTeamMemberDTO team : response.getCareTeamMembers()) {
	            careTeamAdd.add(team.getPartyId());
	        }
	    }

	    ctm.setCareTeamAdd(careTeamAdd);
	    ctm.setCareTeamDelete(Collections.emptyList());
	    req.setCareTeamMembers(ctm);

	    // ---------- Set Mandatory Fields ----------
	    req.setPartyIdForm(patientId);
	    req.setPartyIdTo(newId);
	    req.setModifiedSections(List.of("ALL")); // Or specific sections

	    // ---------- Update Call ----------
	    ResponseDTO<Object> updatedProfile = patientProfileService.updatePatientProfile(req,true);

	    return ResponseEntity.ok(Map.of("status", "success"));
	}
	
    private static final Map<String, String> BLOOD_GROUP_MAP = Map.of(
            "AB Negative", "ABN",
            "AB Positive", "ABP",
            "A Negative",  "AN",
            "A Positive",  "AP",
            "B Negative",  "BN",
            "B Positive",  "BP",
            "O Negative",  "ON",
            "O Positive",  "OP"
    );


}
