package com.health.patient.service;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.common.dto.ContactDTO;
import com.health.common.dto.PostalAddressRequestDTO;
import com.health.common.dto.ProfileImgDTO;
import com.health.common.dto.ReadFileDTO;
import com.health.common.dto.TelecomRequestDTO;
import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.repository.ModuleLabelRepository;
import com.health.common.repository.PartyLabelRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.MongoDBService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.InsuranceInformationResponceDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.repository.InsuranceInformationRepository;
import com.health.model.entity.InsuranceInformation;
import com.health.medicalrecord.dto.ListAttachFileDTO;
import com.health.medicalrecord.repository.HealthCarePartyImageDataResourceRepository;
import com.health.medicalrecord.service.HealthCareAttachFileService;
import com.health.model.entity.CareTeamMember;
import com.health.model.entity.ModuleLabel;
import com.health.model.entity.ModuleLabelIdCK;
import com.health.model.entity.PartyLabel;
import com.health.model.entity.PartyLabelIdCK;
import com.health.model.entity.PartyProfileVisited;
import com.health.model.entity.PartyProfileVisitedIdCK;
import com.health.model.entity.Patient;
import com.health.model.entity.PatientAlternateContact;
import com.health.model.entity.Person;
import com.health.model.entity.PreferLanguage;
import com.health.model.entity.UserLogin;
import com.health.patient.dto.BloodGroupDTO;
import com.health.patient.dto.CareTeamMemberDTO;
import com.health.patient.dto.GenderSexualDTO;
import com.health.patient.dto.PatientContactDTO;
import com.health.patient.dto.PatientProfileDTO;
import com.health.patient.dto.PatientProfileRequestDTO;
import com.health.patient.dto.PatientProfileRequestDTO.AlternateContactInformation;
import com.health.patient.dto.PatientProfileRequestDTO.CareTeamMembers;
import com.health.patient.dto.PatientProfileRequestDTO.ContactInformation;
import com.health.patient.dto.PatientProfileRequestDTO.GeneralInformation;
import com.health.patient.dto.PatientProfileRequestDTO.MobileNumberInformation;
import com.health.patient.dto.PatientProfileRequestDTO.SecondaryMobiles;
import com.health.patient.dto.PatientProfileRequestDTO.UserLoginIdInformation;
import com.health.patient.dto.PatientProfileResponseDTO;
import com.health.patient.dto.PatientQuickInfoDTO;
import com.health.patient.dto.PatientUpcomingAppointmentsDTO;
import com.health.patient.dto.PatientsOrganizationContactDTO;
import com.health.patient.dto.RaceDTO;
import com.health.patient.repository.BloodGroupRepository;
import com.health.patient.repository.CareTeamMemberRepository;
import com.health.patient.repository.GenderSexualRepository;
import com.health.patient.repository.LanguageRepository;
import com.health.patient.repository.PartyProfileVisitedRepository;
import com.health.patient.repository.PatientAlternateContactRepository;
import com.health.patient.repository.PatientProfileRepository;
import com.health.patient.repository.PatientRepository;
import com.health.patient.repository.RaceRepository;
import com.health.patientIntake.dto.HealthcareDocumentProjection;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientProfileService {
	
    private final PatientProfileRepository patientProfileRepository;
    private final PatientRepository patientRepository;
    private final PersonRepository personRepository;
    private final UserLoginRepository userLoginRepository;
    private final CareTeamMemberRepository careTeamMemberRepository;
    private final PatientAlternateContactRepository patientAlternateContactRepository;
    private final GenderSexualRepository  genderSexualRepo;
	private final BloodGroupRepository bloodGroupRepo;
	private final RaceRepository raceRepository;
    private final LanguageRepository languageRepository;
    private final BloodGroupRepository bloodGroupRepository;
    private final HealthCarePartyImageDataResourceRepository healthCarePartyImageDataResourceRepository;
    private final InsuranceInformationRepository insuranceInformationRepository;

    private final PartyProfileVisitedRepository partyProfileVisitedRepository;    
    private final HealthCareVisitRepository healthCareVisitRepository;
    private final ModuleLabelRepository moduleLabelRepository;
    private final PartyLabelRepository partyLabelRepository;

    private final CommonService commonService;  
    private final MongoDBService mongoDBService;
    private final HealthCareAttachFileService healthCareAttachFileService;
    private final HealthCareAuditService auditService;
    private final UserLoginRepository userLoginRepo;
    private final PatientRepository patientRepo;
    private final UserSettingRepository userSettingRepository;
    
    private static final String MODULE_NAME ="Patient";
    private static final String PERSON_MODULE ="PERSON";

    public PatientProfileResponseDTO getPatientProfile(String partyId) {
        PatientProfileResponseDTO responseDTO = new PatientProfileResponseDTO();
        
        List<PatientProfileDTO> patientProfiles = getPatientProfileInfo(partyId);
        PatientProfileDTO personalInfo = patientProfiles.isEmpty() ? null : patientProfiles.get(0);
        responseDTO.setPersonalInformation(personalInfo);

        List<PatientContactDTO> contacts = getPatientContact(partyId);
        responseDTO.setContact(contacts.isEmpty() ? null : contacts.get(0));

        responseDTO.setCareTeamMembers(getCareTeamMembers(partyId));
        responseDTO.setUpcomingAppointments(getUpcomingAppointments(partyId));
        responseDTO.setOrganizationContacts(getOrganizationContacts(CurrentUserUtils.getGrandParentId()));
        
        //find the patient profile
        ProfileImgDTO imageResponse = mongoDBService.getImageById("healthProfileImage", partyId,140,140);
        if(!Utils.isEmpty(imageResponse)) {
        	responseDTO.setProfileImage(imageResponse);
        }

        List<Boolean> demographicsStatuses = insuranceInformationRepository.findDemographicsStatusByPartyId(partyId);
        Boolean demographicsStatus = demographicsStatuses.stream()
                .filter(s -> s != null)
                .findFirst()
                .orElse(false);
        responseDTO.setPatientDemographics(demographicsStatus.toString());

        List<InsuranceInformation> insuranceRecords = insuranceInformationRepository.findByPartyId(partyId);
        List<InsuranceInformationResponceDTO> insuranceDTOs = insuranceRecords.stream().map(ins -> {
            InsuranceInformationResponceDTO dto = new InsuranceInformationResponceDTO();
            dto.setInsuranceInformationId(ins.getInsuranceInformationId());
            dto.setPatientPartyId(ins.getPartyId());
            dto.setInsuranceType(ins.getInsuranceType());
            dto.setClaimType(ins.getClamType());
            dto.setPayerId(ins.getPayerId());
            dto.setPayerIdName(ins.getPayerIdName());
            dto.setHealthInsuranceProgram(ins.getHealthInsuranceProgram());
            dto.setInsuranceNumber(ins.getInsuranceNumber());
            dto.setGroupNumber(ins.getGroupNumber());
            dto.setPatientRelationshipToInsured(ins.getPatientRelationshipToInsured());
            dto.setStartDate(ins.getStartDate());
            dto.setEndDate(ins.getEndDate());
            dto.setCountryCode(ins.getCountryCode());
            dto.setMobileNumber(ins.getMobileNumber());
            dto.setFirstName(ins.getFirstName());
            dto.setLastName(ins.getLastName());
            dto.setGender(ins.getGender());
            dto.setBirthDate(ins.getBirthDate() != null ? ins.getBirthDate().toString() : null);
            dto.setAddressLine1(ins.getAddressLine1());
            dto.setAddressLine2(ins.getAddressLine2());
            dto.setCity(ins.getCity());
            dto.setPostalCode(ins.getPostalCode());
            dto.setStateProvinceGeoId(ins.getStateProvinceGeoId());
            dto.setCountryGeoId(ins.getCountryGeoId());
            dto.setDemographicsStatus(ins.getDemographicsStatus());
            return dto;
        }).collect(Collectors.toList());
        responseDTO.setInsuranceInformation(insuranceDTOs);

        return responseDTO;
    }
    
    
    private List<PatientUpcomingAppointmentsDTO> getUpcomingAppointments(String partyId) {
        List<Object[]> results = patientProfileRepository.findUpcomingAppointments(partyId);

        return results.stream().map(obj -> {
            PatientUpcomingAppointmentsDTO dto = new PatientUpcomingAppointmentsDTO();
            dto.setPartyId((String) obj[0]);
            dto.setFirstName((String) obj[1]);
            dto.setLastName((String) obj[2]);
            dto.setUserLoginId((String) obj[3]);
            dto.setHealthCareVisitId((String) obj[4]);
            dto.setAppointmentDate(((java.sql.Date) obj[5]).toLocalDate());
            dto.setAppointmentTime(((java.sql.Time) obj[6]).toLocalTime());
            dto.setTitle((String) obj[7]);
            dto.setCalendarId((String)obj[8]);
            dto.setPartyIdTo((String)obj[9]);
            return dto;
        }).toList();
    }
    
    
    public List<PatientContactDTO> getPatientContact(String partyId) {
        List<ContactDTO> contacts = commonService.getAddressAndSecondaryPhone(partyId);
        List<Object[]> alternateResults = patientProfileRepository.findLatestAlternateContactByPartyId(partyId);

        if (contacts.isEmpty() && (alternateResults == null || alternateResults.isEmpty())) {
            return List.of(); // Return empty list if no data found
        }

        if (!contacts.isEmpty()) {
            return contacts.stream().map(contact -> {
                PatientContactDTO dto = new PatientContactDTO();
                dto.setContactMechId(contact.getContactMechId());
                dto.setAddress1(contact.getAddress1());
                dto.setAddress2(contact.getAddress2());
                dto.setCity(contact.getCity());
                dto.setPostalCode(contact.getPostalCode());
                dto.setCountryGeoId(contact.getCountryGeoId());
                dto.setStateProvinceGeoId(contact.getStateProvinceGeoId());
                dto.setNotes(contact.getNotes());
                dto.setCountryCode(contact.getCountryCode());
                Map <String, String>  details1 =  commonService.extractPhoneDetails(contact.getSecondaryMobile(), null);
                dto.setSecondaryMobile(details1.get("phone"));

                // Set country and state names
                if (contact.getCountryGeoId() != null) {
                    dto.setCountry(commonService.getCountryOrStateName(contact.getCountryGeoId(), "COUNTRY"));
                }
                if (contact.getStateProvinceGeoId() != null) {
                    dto.setState(commonService.getCountryOrStateName(contact.getStateProvinceGeoId(), "STATE"));
                }

                // Alternate contact if available
                if (alternateResults != null && !alternateResults.isEmpty()) {
                    Object[] alt = alternateResults.get(0);
                    dto.setContactId(alt[0] != null ? alt[0].toString() : null);
                    dto.setPartyId(alt[1] != null ? alt[1].toString() : null);
                    dto.setAlternateContactName(alt[2] != null ? alt[2].toString() : null);
                    Map <String, String>  details =  commonService.extractPhoneDetails(alt[3].toString(), null);
                    dto.setAlternateContactNumber(alt[3] != null ? details.get("phone") : null);
                    dto.setAlternateCountryCode(details.get("mobileCountryCode"));
                    dto.setRelationship(alt[4] != null ? alt[4].toString() : null);
                }

                return dto;
            }).toList();
        }

        if (alternateResults != null && !alternateResults.isEmpty()) {
            Object[] alt = alternateResults.get(0);
            PatientContactDTO dto = new PatientContactDTO();
            dto.setContactId(alt[0] != null ? alt[0].toString() : null);
            dto.setPartyId(alt[1] != null ? alt[1].toString() : null);
            dto.setAlternateContactName(alt[2] != null ? alt[2].toString() : null);
            Map <String, String>  details =  commonService.extractPhoneDetails(alt[3].toString(), null);
            dto.setAlternateContactNumber(alt[3] != null ? details.get("phone") : null);
            dto.setAlternateCountryCode(details.get("mobileCountryCode"));
            dto.setRelationship(alt[4] != null ? alt[4].toString() : null);
            return List.of(dto);
        }

        return List.of(); // Nothing found
    }

    public List<PatientProfileDTO> getPatientProfileInfo(String partyId) {
        List<Object[]> results = patientProfileRepository.findPatientProfileByPartyId(partyId);
        String allergy = patientProfileRepository.getFirstAllergy(partyId);
        String recentEHR = healthCareVisitRepository.findLatestVisitIdByPatientId(partyId);
        
        List<Object[]> rows = insuranceInformationRepository.findInsuranceNoAndTypeByPartyId(partyId);

        List<PatientProfileDTO.InsuranceInfo> insuranceInfos = rows.stream()
                .map(obj -> new PatientProfileDTO.InsuranceInfo(
                        obj[0] != null ? obj[0].toString() : null, // insuranceNo
                        obj[1] != null ? obj[1].toString() : null  // insuranceType
                ))
                .collect(Collectors.toList());
        
        

        if (Utils.isEmpty(results)) {
            return List.of(); // Return empty list if no data found
        }
        
        // update PartyProfileVisited
        PartyProfileVisitedIdCK id = new PartyProfileVisitedIdCK(partyId, CurrentUserUtils.getPartyId());
        Optional<PartyProfileVisited> optionalVisited = partyProfileVisitedRepository.findById(id);
        if (optionalVisited.isPresent()) {
            PartyProfileVisited visited = optionalVisited.get();
            visited.setTimestamp(Utils.getSQLTimestamp()); // update the timestamp or any other field
            partyProfileVisitedRepository.save(visited);   // save the updated entity
        }
        else {
        	PartyProfileVisited visited = new PartyProfileVisited();
			visited.setId(id);
			visited.setTimestamp(Utils.getSQLTimestamp());
			partyProfileVisitedRepository.save(visited);   // save the new entity
        }
        
        List<String> labels = patientProfileRepository.findLabelsByPartyId(partyId);

        return results.stream().map(obj -> new PatientProfileDTO(
            Utils.isEmpty(obj[0]) ? null : obj[0].toString(),  // dateCreated
            Utils.isEmpty(obj[1]) ? null : obj[1].toString(),  // uHiD
            Utils.isEmpty(obj[2]) ? "OUT" : obj[2].toString(),  // patientType
            Utils.isEmpty(obj[3]) ? null : obj[3].toString(),  // maritalStatus
            Utils.isEmpty(obj[4]) ? null : Arrays.stream(obj[4].toString().split(",")).map(code -> getConceptCodeByConceptCode(code)).collect(Collectors.joining(",")),  
            Utils.isEmpty(obj[4]) ? null : obj[4].toString(),  
            Utils.isEmpty(obj[5]) ? null : getSexualOrientationNameByConceptCode(obj[5].toString()),
            Utils.isEmpty(obj[5]) ? null : obj[5].toString(),  
            Utils.isEmpty(obj[6]) ? null : (Date) obj[6],  // birthDate
            Utils.isEmpty(obj[6]) ? "0" : Utils.calculateAge(((Date) obj[6]).toLocalDate()),
            Utils.isEmpty(obj[7]) ? null : getLanguageByCode(obj[7].toString()), // preferLanguage
            Utils.isEmpty(obj[7]) ? null : obj[7].toString(), // LanguageCode
            Utils.isEmpty(obj[8]) ? null : obj[8].toString().trim(),  // insurance
            Utils.isEmpty(obj[9]) ? null : obj[9].toString().trim(),  // governmentId
            Utils.isEmpty(obj[10]) ? null : obj[10].toString(),  // lastName
            Utils.isEmpty(obj[11]) ? null : obj[11].toString(),  // firstName
            Utils.isEmpty(obj[24]) ? null : obj[24].toString(),  // title
            Utils.isEmpty(obj[12]) ? null : obj[12].toString(),  // gender
            Utils.isEmpty(obj[13]) ? null : Arrays.stream(obj[13].toString().split(",")).map(code -> getConceptCodeByConceptCode(code)).collect(Collectors.joining(",")),  // subRace
            Utils.isEmpty(obj[13]) ? null : obj[13].toString(),  
            Utils.isEmpty(obj[14]) ? null : Arrays.stream(obj[14].toString().split(",")).map(code -> getConceptCodeByConceptCode(code)).collect(Collectors.joining(",")),  // race
            Utils.isEmpty(obj[14]) ? null : obj[14].toString(),  
            Utils.isEmpty(obj[23]) ? null : getBloodGroupByBloodGroupId(obj[23].toString()),  // bloodGroupId
            Utils.isEmpty(obj[23]) ? null : obj[23].toString(),  
            Utils.isEmpty(obj[15]) ? null : obj[15].toString(),  // occupation
            Utils.isEmpty(obj[16]) ? null : obj[16].toString(),  // mobile
            Utils.isEmpty(obj[17]) ? null : obj[17].toString(),  // mobileCountryCode
            Utils.isEmpty(obj[18]) ? null : Utils.getFormatedPhoneNumber(obj[18].toString(), Utils.isEmpty(obj[19]) ? "US" : obj[19].toString()),  // primaryPhone
            Utils.isEmpty(obj[19]) ? null : obj[19].toString(),  // countryCode
            Utils.isEmpty(obj[20]) ? null : obj[20].toString(),  // email
            Utils.isEmpty(obj[21]) ? null : obj[21].toString(),  // dataResourceId
            Utils.isEmpty(obj[22]) ? null : obj[22].toString(),  // profileImageType
            allergy,
            recentEHR,
            insuranceInfos,
            Utils.isEmpty(obj[25]) ? null : obj[25].toString(),  // middleName
            Utils.isEmpty(obj[26]) ? null : obj[26].toString(),  // previousName
            Utils.isEmpty(obj[27]) ? null :  obj[27].toString(),  // deathDate
            Utils.isEmpty(obj[28]) ? null : obj[28].toString(),  // notes
            Utils.isEmpty(obj[29]) ? null : obj[29].toString(), // isArchived
            labels
        )).toList();
    }
    
    public List<CareTeamMemberDTO> getCareTeamMembers(String patientPartyId) {
        return patientProfileRepository.findCareTeamMembersByPatientPartyId(patientPartyId);
    }
    public String getSexualOrientationNameByConceptCode(String conceptCode) {
		return genderSexualRepo.findDisplayNameByConceptCode(conceptCode);
	}
	
	public String getBloodGroupByBloodGroupId (String bloodGroupId) {
		return bloodGroupRepo.findDescriptionByBloodGroupId(bloodGroupId);
	}
	
	public String getConceptCodeByConceptCode (String conceptCode) {
		return raceRepository.findConceptNameByCode(conceptCode);
	}
	
	public String getLanguageByCode (String langCode) {
		return languageRepository.getLanguageByCode(langCode);
	}
	//Patient's Organization detail and patient 1st Allergy for Id Card
	public List<PatientsOrganizationContactDTO> getOrganizationContacts(String partyId) {
	    var resultList = patientProfileRepository.getOrganizationContactRaw(partyId);
	    if (resultList.isEmpty()) {
	        return List.of(); 
	    }

	    return resultList.stream().map(obj -> {
	        PatientsOrganizationContactDTO dto = new PatientsOrganizationContactDTO();
	        
	        String mobileNumber = obj[6] != null ? obj[6].toString() : "";
	        String countryCode =  Utils.isEmpty(obj[7]) ? "US" : obj[7].toString();
	        String stateProvinceGeoId = Utils.isEmpty(obj[4]) ? " " : obj[4].toString();
	        String countryGeoId = Utils.isEmpty(obj[8]) ? " " : obj[8].toString();
	        
	        dto.setGroupName(obj[0] != null ? obj[0].toString() : "");
	        dto.setAddress1(obj[1] != null ? obj[1].toString() : "");
	        dto.setAddress2(obj[2] != null ? obj[2].toString() : "");
	        dto.setCity(obj[3] != null ? obj[3].toString() : "");
	        dto.setPostalCode(obj[5] != null ? obj[5].toString() : "");
            dto.setCountryCode(Utils.isEmpty(obj[7]) ? " " : obj[7].toString());
	        dto.setMobile(Utils.getFormatedPhoneNumber(mobileNumber, countryCode));
	      
	        if (!Utils.isEmpty(countryGeoId)) 
	            dto.setCountry(commonService.getCountryOrStateName(countryGeoId, "COUNTRY"));

	        if(!Utils.isEmpty(stateProvinceGeoId)) 
	            dto.setState(commonService.getCountryOrStateName(stateProvinceGeoId, "STATE"));

	        return dto;
	    }).collect(Collectors.toList());
	}

	
	@Transactional
	public ResponseDTO<Object> updatePatientProfile(PatientProfileRequestDTO patientProfileRequestDTO, boolean isImported) {

	    Optional<Patient> patient = patientRepository.findByPartyId(patientProfileRequestDTO.getPartyIdTo());
	    if (patient.isPresent()) {
	    	//save general information
		    if (patientProfileRequestDTO.getModifiedSections().contains("generalInformation") || isImported) {
		        updateGeneralInformation(patient.get().getPartyId(), patientProfileRequestDTO.getGeneralInformation(), isImported);
		    }
		    
		   //save userLoginId information
		    if (patientProfileRequestDTO.getModifiedSections().contains("userLoginIdInformation")) {
		    	updateUserLoginIdInformation(patient.get().getPartyId(), patientProfileRequestDTO.getUserLoginIdInformation(), CurrentUserUtils.getGrandParentId(), patientProfileRequestDTO.getPartyIdTo(), patientProfileRequestDTO.getGeneralInformation().getFirstName(), patientProfileRequestDTO.getGeneralInformation().getLastName());
		    }
		    
		   //save mobile number information
		    if (patientProfileRequestDTO.getModifiedSections().contains("mobileNumberInformation") || isImported) {
		        updateMobileNumberInformation(patient.get().getPartyId(), patientProfileRequestDTO.getMobileNumberInformation());
		    }
		    
		    //care team members information
		    if (patientProfileRequestDTO.getModifiedSections().contains("contactInformation") || isImported) {
		        updateContactInformation(patient.get().getPartyId(),patientProfileRequestDTO.getContactInformation());
		    }
		    
		    //contact information
		    if (patientProfileRequestDTO.getModifiedSections().contains("secondaryMobiles") || isImported) {
		        updateSecondaryMobiles(patient.get().getPartyId(),patientProfileRequestDTO.getSecondaryMobiles());
		    }
		    	
		  //Alternate contact information
		    if (patientProfileRequestDTO.getModifiedSections().contains("alternateContactInformation") || isImported) {
		        updateAlternateContactInformation(patient, patientProfileRequestDTO.getAlternateContactInformation());
		    }
		    
		    //careTeamMember
		    if (patientProfileRequestDTO.getModifiedSections().contains("careTeamMembers")) {
		       updateCareTeamMembers(patient.get().getPartyId(), patientProfileRequestDTO.getCareTeamMembers());
		    }
		    
		    if(isImported) {
		    }
		    
		    String description = "Patient profile edited ( UHID :"+patientProfileRequestDTO.getPartyIdTo()+")"  ;
            auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", patientProfileRequestDTO.getPartyIdTo(),patientProfileRequestDTO.getPartyIdTo(), description);
	    }
	    else {
	    	throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Patient profile not found for Party ID: " + patientProfileRequestDTO.getPartyIdTo());
	    }
	    
	    
	   return ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS);
	    
	}
	
	private void updateMobileNumberInformation(String partyId, MobileNumberInformation mobileNumberInformation) {
		
		// Update Mobile Number only if it is not empty and does not exist
		//if (!Utils.isEmpty(mobileNumberInformation.getMobileNumber()) && !Utils.isEmpty(mobileNumberInformation.getCountryCode())) {
		    String countryCode = Optional.ofNullable(mobileNumberInformation).map(m -> m.getCountryCode()).map(code -> code.replace("+", "")).orElse("");

		    String mobileNumber = mobileNumberInformation.getMobileNumber();
		    
		    if (!userLoginRepository.existsByMobileNumberAndCountryCode(countryCode, mobileNumber)) {
		        Optional<UserLogin> userLoginOptional = userLoginRepository.findByPartyId(partyId);
		        if (userLoginOptional.isPresent()) {
		            UserLogin userLogin = userLoginOptional.get();
		            userLogin.setMobileCountryCode(mobileNumberInformation.getMobileCountryCode());
		            userLogin.setCountryCode(countryCode);
		            userLogin.setMobileNumber(mobileNumber);
		            userLogin.setPrimaryPhone(countryCode + mobileNumber);
		            userLoginRepository.save(userLogin);
		        } else {
		            throw new GlobalException(ResponseMessage.MOBILE_NUMBER_ALREADY_EXIST,"The Mobile Number already exists");
		        }
		    }
		//}
		
	}


	private void updateUserLoginIdInformation(String partyId, UserLoginIdInformation userLoginIdInformation, String organizationPartyId, String patientPartyId, String firstName, String lastName) {
		// Update UserLoginId if it does not exist
			if (!userLoginRepository.existsByUserLoginId(userLoginIdInformation.getUserLoginId())) {
				Optional<UserLogin> userLogin = userLoginRepository.findByPartyId(patientPartyId);
				if(Utils.isEmpty( userLoginIdInformation.getUserLoginId())) {
					userLoginRepository.updateUserLoginIdByPartyId(partyId, partyId);
				}
				else {
					userLoginRepository.updateUserLoginIdByPartyId(userLoginIdInformation.getUserLoginId(), partyId);
				}
				if(userLoginIdInformation.getUserLoginId() != userLogin.get().getUserLoginId()) {
				    sendActivationEmail(userLoginIdInformation.getUserLoginId(), organizationPartyId, patientPartyId, firstName, lastName);
				}
			    
			} else {
			    throw new GlobalException(ResponseMessage.EMAIL_ALREADY_EXISTS,"The Email already exists");
			}
			
	}


	private void updateGeneralInformation(String partyId ,GeneralInformation generalInformation, boolean isImported) {

		// Fetch Person and UserLogin details
		Optional<Person> optionalPerson = personRepository.findById(partyId);
		if (optionalPerson.isPresent()) {
		    String dateFormat = CurrentUserUtils.getDateFormat();
		    Person person = optionalPerson.get();
	        person.setFirstName(generalInformation.getFirstName().trim());
	        person.setLastName(generalInformation.getLastName().trim());
	        person.setGender(generalInformation.getGender());
	        person.setPersonalTitle(generalInformation.getTitle());
	        if(isImported) {
	        	person.setBirthDate(generalInformation.getBirthdate()==null ? null : Utils.convertDateToSQLDateFormat(generalInformation.getBirthdate(), "yyyy-MM-dd", Date.class));
	        }
	        else {
	        person.setBirthDate(Utils.isEmpty(generalInformation.getBirthdate()) ? null : Utils.convertDateToSQLDateFormat(generalInformation.getBirthdate(), dateFormat, Date.class));
	        }
	        person.setRace(generalInformation.getRace());
	        person.setSubRace(generalInformation.getSubRace());
	        person.setEthnicity(generalInformation.getEthnicity());
	        person.setInsurance(generalInformation.getInsurance());
	        person.setNid(generalInformation.getGovernmentId());
	        person.setMaritalStatus(generalInformation.getMaritalStatus());
	        person.setPreferLanguage(generalInformation.getPreferredLanguage());
	        person.setSexualOrientation(generalInformation.getSexualOrientation());
	    	person.setOccupation(generalInformation.getOccupation());
	    	person.setMiddleName(generalInformation.getMiddleName());
	    	person.setPreviousName(generalInformation.getPreviousName());
	    	//person.setDeathDate(Utils.isEmpty(generalInformation.getDeathDate()) ? null : Utils.convertDateToSQLDateFormat(generalInformation.getDeathDate(), dateFormat, Date.class));
	    	Timestamp deathDate = null;
	    	if(isImported) {
	    		if(generalInformation.getDeathDate() != null) {
	    		person.setDeathDate(Timestamp.valueOf(generalInformation.getDeathDate()));
	    		}
	    	}else {
	    	if(!Utils.isEmpty(generalInformation.getDeathDate())) {
	    		String[] dateArr = generalInformation.getDeathDate().split(" ");
	    		String dateStr = Utils.convertDateToSQLDateFormat(dateArr[0], dateFormat, String.class);
	            String timeStr = dateArr[1];
	            LocalDate date = LocalDate.parse(dateStr);
	            LocalTime time = LocalTime.parse(timeStr);
	            LocalDateTime dateTime = LocalDateTime.of(date, time);
	            deathDate = Timestamp.valueOf(dateTime);
	    	}
	    	person.setDeathDate(deathDate);
	    	}
		    personRepository.save(person);
		}


		//update to patient blood group
		Optional<Patient> optionalPatient = patientRepository.findByPartyId(partyId);
		if (optionalPatient.isPresent()) {
		    Patient patient = optionalPatient.get();
		    patient.setPartyId(partyId);
		    patient.setBloodGroupId(generalInformation.getBloodGroup());
		    patientRepository.save(patient);
		}

		List<String> labels = generalInformation.getLabels();
		if(Utils.isEmpty(labels)) {
		    Set<String> labelIds = moduleLabelRepository.findLabelIdsByModuleIdAndType(partyId, PERSON_MODULE);
		    if(!labelIds.isEmpty()) {
			   moduleLabelRepository.deleteAllByLabelIds(labelIds, partyId, PERSON_MODULE);
			   moduleLabelRepository.flush(); // Force flush after delete
		    }
		} else {
			String organizationPartyId = CurrentUserUtils.getGrandParentId();
			Map<String, String> labelMap = new HashMap<>();
			Set<String> newLabels = new HashSet<>();

			// Update party labels inline
			Set<String> uniqueLabels = new HashSet<>(labels);
			for (String label : uniqueLabels) {
				boolean exists = partyLabelRepository.existsByPartyIdAndLabelInPerson(organizationPartyId, label);
				if(exists) {
					String foundLabelId = partyLabelRepository.findLabelIdByPartyIdAndLabelInPerson(organizationPartyId, label);
					labelMap.put(foundLabelId, label);
				} else {
					newLabels.add(label);
				}
			}

			if(!newLabels.isEmpty()) {
				List<PartyLabel> partyLabelList = new ArrayList<>();
				for (String label : newLabels) {
					String labelId = commonService.getNextSequenceValue("PARTY_LABEL");
					PartyLabel partyLabel = new PartyLabel();
					PartyLabelIdCK partyLabelIdCK= new PartyLabelIdCK();
					partyLabelIdCK.setPartyId(organizationPartyId);
					partyLabelIdCK.setLabelId(labelId);
					partyLabelIdCK.setModule(PERSON_MODULE);
					partyLabelIdCK.setLabel(label);
					partyLabel.setId(partyLabelIdCK);
					partyLabelList.add(partyLabel);
					labelMap.put(labelId, label);
				}
				partyLabelRepository.saveAll(partyLabelList);
				partyLabelRepository.flush(); // Force flush after save
			}

			// Update module labels inline
			if(!Utils.isEmpty(labelMap)) {
				Set<String> existingLabelIds = moduleLabelRepository.findLabelIdsByModuleIdAndType(partyId, PERSON_MODULE);
				if(!existingLabelIds.isEmpty()) {
					moduleLabelRepository.deleteAllByLabelIds(existingLabelIds, partyId, PERSON_MODULE);
					moduleLabelRepository.flush(); // Force flush after delete
				}

				List<ModuleLabel> moduleLabelList = new ArrayList<>();
				for(String labelId : labelMap.keySet()) {
					ModuleLabel moduleLabel = new ModuleLabel();
					ModuleLabelIdCK moduleLabelIdCK = new ModuleLabelIdCK();
					moduleLabelIdCK.setLabelId(labelId);
					moduleLabelIdCK.setModuleAssignId(partyId);
					moduleLabelIdCK.setModule(PERSON_MODULE);
					moduleLabel.setId(moduleLabelIdCK);
					moduleLabelList.add(moduleLabel);
				}
				if(!moduleLabelList.isEmpty()) {
					moduleLabelRepository.saveAll(moduleLabelList);
					moduleLabelRepository.flush(); // Force flush after save
				}
			}
		}
    }
    
	private void updateCareTeamMembers(String partyId, CareTeamMembers careTeamMembers) {
        List<String> newCareTeamPartyIds = careTeamMembers.getCareTeamAdd();

        // Fetch all existing care team member party IDs for the patient
        List<CareTeamMember> existingCareTeamMembers = careTeamMemberRepository.findByPatientPartyId(partyId);
        Set<String> existingIds = existingCareTeamMembers.stream()
            .map(CareTeamMember::getCareTeamMemberPartyId)
            .collect(Collectors.toSet());

        Set<String> newIds = new HashSet<>(newCareTeamPartyIds);

        // Add new care team members (those in newIds but not in existingIds)
        for (String newId : newIds) {
            if (!existingIds.contains(newId)) {
                String careTeamMemberId = commonService.getNextSequenceValue("CARE_TEAM_MEMBER_ID");
                CareTeamMember careTeamMember = new CareTeamMember();
                careTeamMember.setCareTeamMemberId(careTeamMemberId);
                careTeamMember.setPatientPartyId(partyId);
                careTeamMember.setCareTeamMemberPartyId(newId);
                careTeamMemberRepository.save(careTeamMember);
            }
        }

        // Delete removed care team members (those in existingIds but not in newIds)
        for (CareTeamMember existingMember : existingCareTeamMembers) {
            if (!newIds.contains(existingMember.getCareTeamMemberPartyId())) {
                careTeamMemberRepository.delete(existingMember);
            }
        }
	}


    
    private void updateContactInformation(String partyId ,ContactInformation contactInformation) {
    	
    	PostalAddressRequestDTO postalAddressRequestDTO = new PostalAddressRequestDTO();
    	postalAddressRequestDTO.setPartyId(partyId);
    	postalAddressRequestDTO.setAddress1(contactInformation.getAddress1());
    	postalAddressRequestDTO.setAddress2(contactInformation.getAddress2());
    	postalAddressRequestDTO.setCity(contactInformation.getCity());
    	postalAddressRequestDTO.setPostalCode(contactInformation.getPinCode());
    	postalAddressRequestDTO.setCountryGeoId(contactInformation.getCountry());
    	postalAddressRequestDTO.setStateProvinceGeoId(contactInformation.getState());
    	postalAddressRequestDTO.setContinentName(contactInformation.getCountry());
    	postalAddressRequestDTO.setNotes(contactInformation.getNotes());
    	commonService.savePostalAddress(postalAddressRequestDTO);
	           
    }
    
    private void updateSecondaryMobiles(String partyId, SecondaryMobiles secondaryMobiles) {
        TelecomRequestDTO telecomRequestDTO = new TelecomRequestDTO();
        telecomRequestDTO.setPartyId(partyId);

        String countryCode = !Utils.isEmpty(secondaryMobiles.getCountryCode()) 
            ? secondaryMobiles.getCountryCode().replace("+", "") 
            : "";

        String mobileNumber = !Utils.isEmpty(secondaryMobiles.getSecondaryMobile()) 
            ? secondaryMobiles.getSecondaryMobile() 
            : "";

        telecomRequestDTO.setCountryCode(countryCode);
        telecomRequestDTO.setMobileNumber(mobileNumber);
        telecomRequestDTO.setContactNumber(countryCode + mobileNumber);

        commonService.saveTeleComNumber(telecomRequestDTO);
    }
    
	private void updateAlternateContactInformation(Optional<Patient> patient,AlternateContactInformation alternateContactInformation) {
		
		Optional<PatientAlternateContact> optionalPatientAlternateContact = patientAlternateContactRepository.findById(patient.get().getPartyId());
		
		String countryCode = alternateContactInformation.getAlterCountryCode();
        String mobileNumber = alternateContactInformation.getAlterMobileNumber();
        String fullPhone = (!Utils.isEmpty(countryCode) ? countryCode.replace("+", "") : "") + (!Utils.isEmpty(mobileNumber) ? mobileNumber : "");
        
		if(optionalPatientAlternateContact.isEmpty()) {
			String alternateCantactId = commonService.getNextSequenceValue("PATIENT_ALTERNATE_CONTACT");
			PatientAlternateContact patientAlternateContact = new PatientAlternateContact();
			patientAlternateContact.setContactId(alternateCantactId);
			patientAlternateContact.setFullName(alternateContactInformation.getName());
			patientAlternateContact.setPatient(patient.get());
			patientAlternateContact.setPhone(fullPhone);
			patientAlternateContact.setRelationship(alternateContactInformation.getRelationship());
			patientAlternateContactRepository.save(patientAlternateContact);
		}
		else {
			PatientAlternateContact patientAlternateContact = optionalPatientAlternateContact.get();
			patientAlternateContact.setFullName(alternateContactInformation.getName());
			patientAlternateContact.setPatient(patient.get());
			patientAlternateContact.setPhone(fullPhone);
			patientAlternateContact.setRelationship(alternateContactInformation.getRelationship());
			patientAlternateContactRepository.save(patientAlternateContact);
		}
		
	}
	
	//get language 
	public List<PreferLanguage> searchLanguages(String search) {
        Pageable pageable = PageRequest.of(0, 20);
        return languageRepository.findByLanguagesContainingIgnoreCase(search, pageable);
    }
	
	//get race
	public List<RaceDTO> getRaceConcepts() {
        return patientProfileRepository.findRaceConcepts().stream().map(obj -> 
            new RaceDTO((String) obj[0], (String) obj[1])
        ).collect(Collectors.toList());
    }
	
	//get sub race
	public List<RaceDTO> getSubRaces(List<String> raceCodes) {
        return patientProfileRepository.findSubRaces(raceCodes).stream().map(obj -> 
            new RaceDTO((String) obj[0], (String) obj[1])
        ).collect(Collectors.toList());
    }
	
	//get gender
	public List<GenderSexualDTO> getGenderIdentities() {
        return patientProfileRepository.findGenderIdentities().stream().map(obj -> 
            new GenderSexualDTO((String) obj[0], (String) obj[1])
        ).collect(Collectors.toList());
    }
	
	//gender Sexual 
	public List<GenderSexualDTO> getSexualOrientations() {
        return patientProfileRepository.findSexualOrientations().stream().map(obj -> 
            new GenderSexualDTO((String) obj[0], (String) obj[1])
        ).collect(Collectors.toList());
    }
	
	//ethnicity
	public List<RaceDTO> getRaceEthnicity() {
        return patientProfileRepository.findRaceEthnicity().stream().map(obj -> 
            new RaceDTO((String) obj[0], (String) obj[1])
        ).collect(Collectors.toList());
    }
	
	//get blood Group
	public List<BloodGroupDTO> getAllBloodGroups() {
        return bloodGroupRepository.findAllBloodGroups();
    }
	
	//get all patient document
		public ResponseEntity<List<Map<String, Object>>> getListAttachFileWithPatientPartyId(String patientPartyId) {
			List<ListAttachFileDTO> list =  healthCarePartyImageDataResourceRepository.findAllAttachFileByPatientPartyId(patientPartyId);
			return healthCareAttachFileService.getListAttachFile(list);
	    }
	
		
		public Page<HealthcareDocumentProjection> getDocuments(//getDocuments
	            String patientPartyId, 
	            String searchTerm, 
	            LocalDate searchDate, 
	            int page, 
	            int size) {
	        
	        Pageable pageable = PageRequest.of(page, size); //, Sort.by("fromDate").descending());
	        
	        return patientProfileRepository.findDocumentsByPartyId(
	        	patientPartyId,
	            searchTerm,
	            searchDate,
	            pageable
	        );
	    }
		
		public ResponseEntity<List<Map<String, Object>>> getCollectionDouments(String collectionName, String resourceId) {
		    List<Map<String, Object>> response = new ArrayList<>();
		    List<ReadFileDTO> fileList = null;  // Declare fileList here to avoid scope issues

		    if (resourceId == null || resourceId.trim().isEmpty()) {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Resource ID is empty or null.");
		    }
		    
		    if (collectionName == null || collectionName.trim().isEmpty()) {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "collectionName is empty or null.");
		    }

		    // Fetch the file list from MongoDB service based on collection type
		    if (collectionName.equals("attchFile")) {
		        fileList = mongoDBService.getFiles(AppConstants.MONGO_DB_ATTACH_FILE, List.of(resourceId));
		    } else if (collectionName.equals("physical")) {
		        fileList = mongoDBService.getFiles(AppConstants.MONGO_DB_PHY_EXAM, List.of(resourceId));
		    } else if (collectionName.equals("lab")) {
		        fileList = mongoDBService.getFiles(AppConstants.MONGO_DB_LAB, List.of(resourceId));
		    } else {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid file type. Allowed types:"+collectionName);
		    }

		    // Process files and build the response if files are found
		    if (fileList != null && !fileList.isEmpty()) {
		        for (ReadFileDTO fileDTO : fileList) {
		            if (fileDTO != null) {
		                Map<String, Object> item = new HashMap<>();
		                item.put("fileName", fileDTO.getFileName());
		                item.put("fileContent", fileDTO.getFileContent()); // optional
		                item.put("contentType", fileDTO.getContentType());
		                item.put("fileSize", fileDTO.getFileSize());
		                response.add(item);
		            }
		        }
		    }

		    return ResponseEntity.ok(response);
		}
		
	    public PatientQuickInfoDTO getPatientQuickInfo(String partyId) {
        List<Object[]> results = patientRepository.findPatientQuickInfoByPartyId(partyId);
        if (results == null || results.isEmpty() || results.get(0) == null || results.get(0).length < 5) {
            return null;
        }
        Object[] result = results.get(0);
        PatientQuickInfoDTO dto = new PatientQuickInfoDTO();
        dto.setDateCreated(result[0] != null ? result[0].toString() : null);
        dto.setUHiD(result[1] != null ? result[1].toString() : null);
        if(result[2] != null) {
        	java.sql.Date sqlDate = (java.sql.Date) result[2];
         	LocalDate localDate = sqlDate!=null ? sqlDate.toLocalDate() : null;
         	dto.setBirthDate(java.sql.Date.valueOf(localDate)); // keeps only date, avoids offset
        }else {
        	dto.setBirthDate(null);
        }
        dto.setGender(result[3] != null ? result[3].toString() : null);
        dto.setBloodGroupId(result[4] != null ? result[4].toString() : null);
        if (dto.getBirthDate() != null) {
            dto.setAge(Utils.calculateAge(((java.sql.Date) result[2]).toLocalDate()));
        }
        return dto;
    }

	public ResponseEntity<ResponseDTO<Object>> archivePatient(boolean isArchive, String partyId) {
		personRepository.findById(partyId).ifPresentOrElse(person -> {
			person.setArchivePatient(isArchive ? "1" : "0");
			personRepository.save(person);
		}, () -> {
			throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Patient not found: " + partyId);
		});
		return ResponseEntity.ok(ResponseDTO.success(null, isArchive ? ResponseMessage.PATIENT_ARCHIVED : ResponseMessage.PATIENT_UNARCHIVED));
	}
	
	
	
	public Map<String, Object> getPatientIdByVisitId(String patientId) {
	    Map<String, Object> response = new HashMap<>();
	    boolean alreadyImported = false;

	    Optional<Patient> patientObject = patientRepo.findById(patientId);
	    if(patientObject.isPresent()) {
	    	List<String> importedByArray = Utils.isEmpty(patientObject.get().getImportedBy()) ? new ArrayList<>(): Utils.convertStringToArray(patientObject.get().getImportedBy());
			if (importedByArray.contains(CurrentUserUtils.getGrandParentId())) {
				alreadyImported = true;
				response.put("isSameOrganization", true);
		    	response.put("patientId", patientId);
				response.put("alreadyImported", alreadyImported);
				return response;
			}
	    }
	    
        String grandParentId = commonService.getGrandParentIdByPartyIdAndGrandParentId(patientId,CurrentUserUtils.getGrandParentId());
	    if(grandParentId != null && grandParentId.equals(CurrentUserUtils.getGrandParentId())) {
	    	response.put("grandParentId", grandParentId);
	    	response.put("isSameOrganization", true);
	    	response.put("patientId", patientId);
	    }else {
	    	String patientParentId = commonService.getIsSameOrganization(patientId);
	    	if(patientParentId != null) {
	    		grandParentId = commonService.getGrandParentIdByPartyId(patientParentId);
	    		String ownerGrandParentId = commonService.getGrandParentIdByPartyId(grandParentId);
	    		if(ownerGrandParentId.equals(CurrentUserUtils.getGrandParentId())) {
	    			response.put("isSameOrganization", true);
			    	response.put("patientId", patientId);
	    		}else {
			    	response.put("isSameOrganization", false);
			    	response.put("patientId", patientId);
			    }
	    	}else {
		    	response.put("isSameOrganization", false);
		    	response.put("patientId", patientId);
	    	}
	    }

	return response;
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
}