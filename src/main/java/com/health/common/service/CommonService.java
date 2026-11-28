package com.health.common.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.health.common.dto.AuditLogSummaryDTO;
import com.health.common.dto.AuxiliaryUserDTO;
import com.health.common.dto.ContactDTO;
import com.health.common.dto.ListPatientDTO;
import com.health.common.dto.PostalAddressRequestDTO;
import com.health.common.dto.ReadFileDTO;
import com.health.common.dto.SmsLimitDTO;
import com.health.common.dto.TelecomRequestDTO;
import com.health.common.dto.UserDropdownListDTO;
import com.health.common.repository.AuthorizationRepository;
import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.common.repository.ContactMechRepository;
import com.health.common.repository.DoctorUserListRepository;
import com.health.common.repository.HealthCareAuditRepository;
import com.health.common.repository.HealthCarePartySmsCountryRepository;
import com.health.common.repository.HealthCareSmsCountRepository;
import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.repository.ModuleLabelRepository;
import com.health.common.repository.PartyContactMechRepository;
import com.health.common.repository.PartyImageDataResourceRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.PartySpecialtyRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.PostalAddressRepository;
import com.health.common.repository.SequenceValueItemRepository;
import com.health.common.repository.TelecomNumberRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ActivationMailDTO;
import com.health.external.dto.MailDetailsDTO;
import com.health.external.repository.GeoRepository;
import com.health.external.service.SendMailAsync;
import com.health.laborder.repository.HealthCareLabDataResourceRepository;
import com.health.medicalrecord.dto.MedicalCodeDTO;
import com.health.medicalrecord.repository.HealthCarePartyImageDataResourceRepository;
import com.health.medicalrecord.repository.HealthCarePhysicalExaminationRepository;
import com.health.model.entity.ContactMech;
import com.health.model.entity.ContactMechType;
import com.health.model.entity.Doctor;
import com.health.model.entity.HealthCareSmsCount;
import com.health.model.entity.HealthCareVisit;
import com.health.model.entity.Party;
import com.health.model.entity.PartyContactMech;
import com.health.model.entity.PartyContactMechIdCK;
import com.health.model.entity.PartyFeaturePrice;
import com.health.model.entity.Patient;
import com.health.model.entity.Person;
import com.health.model.entity.PostalAddress;
import com.health.model.entity.SequenceValueItem;
import com.health.model.entity.StatusItem;
import com.health.model.entity.TelecomNumber;
import com.health.model.entity.UserLogin;
import com.health.patient.repository.PatientRepository;
import com.health.patient.repository.PatientSearchAndFilterRepository;
import com.health.patient.repository.RaceRepository;
import com.health.subscription.repository.PartyFeaturePriceRepository;
import com.health.subscription.repository.PartySubscriptionPlanRepository;
import com.health.users.dto.ListSpecialtyDTO;
import com.health.users.dto.UserSettingDTO;
import com.health.users.repository.DoctorRepository;
import com.health.users.repository.StatusItemRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.users.repository.UserRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommonService {

	private final SequenceValueItemRepository sequenceValueItemRepository;
	private final PartyRelationshipRepository partyRelationshipRepo;
	private final PartyFeaturePriceRepository partyFeaturePriceRepo;
	private final PartyRoleRepository partyRoleRepo;
	private final UserSettingRepository userSettingRepo;
	private final RaceRepository raceRepository;
	private final PartySpecialtyRepository partySpecialtyRepository;	
	private final PartyContactMechRepository partyContactMechRepository;
	private final ContactMechRepository contactMechRepository;
	private final PostalAddressRepository postalAddressRepository;
	private final TelecomNumberRepository telecomNumberRepository;
    private final DoctorUserListRepository doctorUserListRepository;
    private final PartyImageDataResourceRepository partyImageDataResourceRepository;
    private final PartyRepository partyRepository;
    private final StatusItemRepository statusItemRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final HealthCareVisitRepository healthCareVisitRepository;
    private final UserRepository userRepository;
    private final UserLoginRepository userLoginRepository;
	private final UserSettingRepository userSettingRepository;
    private final GeoRepository geoRepository;
    private final PersonRepository personRepository;
    private final HealthCareAuditRepository healthCareAuditRepository;
    private final HealthCarePhysicalExaminationRepository physicalExaminationRepository;
    private final HealthCarePartyImageDataResourceRepository healthCarePartyImageDataResourceRepository;
    private final HealthCarePartySmsCountryRepository healthCarePartySmsCountryRepository;
    private final HealthCareSmsCountRepository healthCareSmsCountRepository;
    private final PartySubscriptionPlanRepository partySubscriptionPlanRepository;
    private final AuthorizationRepository authorizationRepository;  
	private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepository;
	private final HealthCareLabDataResourceRepository healthCareLabDataResourceRepository; 
    private final ModuleLabelRepository moduleLabelRepository;
	
	private final PatientSearchAndFilterRepository patientSearchAndFilterRepository;
    private final SendMailAsync sendMailAsync;
    private final MongoDBService mongoDBService;
    
   
	@Value("${linkExpiryTimeInMilliseconds}")
	private long linkExpiryTimeInMilliseconds;
	
	private static final long DEFAULT_START_VALUE = 3004567;

    @Transactional
    public synchronized String getNextSequenceValue(String sequenceName) {
        Optional<SequenceValueItem> sequenceItem = sequenceValueItemRepository.findBySeqNameForUpdate(sequenceName);

        long nextId;
        if (sequenceItem.isPresent()) {
            SequenceValueItem item = sequenceItem.get();
            nextId = item.getSeqId() + 1;
            item.setSeqId(nextId);
            item.setLastUpdatedStamp(LocalDateTime.now());
            sequenceValueItemRepository.save(item);
        } else {
            nextId = DEFAULT_START_VALUE;
            SequenceValueItem newItem = new SequenceValueItem();
            newItem.setSeqName(sequenceName);
            newItem.setSeqId(nextId);
            newItem.setCreatedStamp(LocalDateTime.now());
            newItem.setLastUpdatedStamp(LocalDateTime.now());
            sequenceValueItemRepository.save(newItem);
        }

        return String.valueOf(nextId);
    }
	
    public String getParentIdByPartyId(String partyId) {
    	return partyRelationshipRepo.findParentIdByPartyId(partyId);
    }
    
    public String getGrandParentIdByPartyId(String partyId) {
    	return partyRelationshipRepo.findParentIdByPartyId(partyRelationshipRepo.findParentIdByPartyId(partyId));
    }
    
    public String getGrandParentIdByPartyIdAndGrandParentId(String patientId, String grandParentId) {
    	return partyRelationshipRepo.findGrandParentIdByPartyId(patientId,grandParentId);
    }
    
    public String getIsSameOrganization(String patientId) {
    	return partyRelationshipRepo.findIsSameOrganizationParent(patientId);
    }
    
    public String getParentEmailByPartyId(String partyId) {
    	return userLoginRepository.findParentEmailByPartyId(partyId);
    }
    
    public String getRoleByPartyId(String partyId) {
    	return partyRoleRepo.findRoleByPartyId(partyId);
    }

    public String getDateFormatByPartyId(String partyId) {
    	return userSettingRepo.findDateFormatByPartyId(partyId);
    }

    //searchType = ehr,calendar,billing,report,refer
	public List<UserDropdownListDTO> getUserListForDropdown( String searchType, String searchTerm,
			String type) {
		//String currentUserRole = getRoleByPartyId(partyIdFrom);
		//partyIdFrom = CurrentUserUtils.getGrandParentId();
		List<String> partyIdFrom;
		if (Set.of(AppConstants.PHARMACY_ROLE, AppConstants.LAB_ROLE).contains(CurrentUserUtils.getRole())) {
			partyIdFrom = auxiliaryUserLoginRepository.getFindAllParentIdsByPartyId(CurrentUserUtils.getPartyId());
		} else {
			partyIdFrom = List.of(CurrentUserUtils.getGrandParentId());
	    }
		String currentUserRole = CurrentUserUtils.getRole();

		Boolean isSelf = false;
		boolean isExclude = false; //exclude current login user
		String allowedRolesSqlStr = null;
		String sanitizedSearchTerm = sanitizeSearchTerm(searchTerm);
	    List<Object[]> rawResults = new ArrayList<>();

		Set<String> allowedRolesSet = getAllowedRolesForModule(searchType, currentUserRole);
		  if (!allowedRolesSet.isEmpty()) {
			    allowedRolesSqlStr = String.join(",", allowedRolesSet);
		  } else {
		        isSelf = true;
		        partyIdFrom =  List.of(CurrentUserUtils.getPartyId()) ;
		        sanitizedSearchTerm = null; 
		  }
		  if ("refer".equalsIgnoreCase(searchType)) {
		        isExclude = true; 
		    }
		  
          rawResults.addAll(doctorUserListRepository.getUserDropdownList(partyIdFrom, sanitizedSearchTerm,isSelf, allowedRolesSqlStr,isExclude,CurrentUserUtils.getPartyId()));

		  if ("message".equalsIgnoreCase(searchType) && !Set.of(AppConstants.PHARMACY_ROLE, AppConstants.LAB_ROLE).contains(CurrentUserUtils.getRole())) {
		          rawResults.addAll(doctorUserListRepository.getPatientDropdownList(CurrentUserUtils.getGrandParentId(), sanitizedSearchTerm));
		  }
	    List<UserDropdownListDTO> userDataList = mapToUserDropdownListDTO(rawResults);

		return processUserDropdownResults(userDataList, type);
	}

	private String sanitizeSearchTerm(String searchTerm) {
		if (Utils.isEmpty(searchTerm)) {
			return null;
		}
		return searchTerm.replaceAll("[^a-zA-Z0-9@\\-.]", "");
	}

//	private boolean shouldEnableSelfLookup(String currentUserRole) {
//		return !Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.FRONT_OFFICE_ROLE)
//				.contains(currentUserRole);
//	}

	private Set<String> getAllowedRolesForModule(String searchType, String currentUserRole) {
		if (searchType == null) {
			return Collections.emptySet();
		}

		switch (searchType) {
		case "ehr": // Health Record Module
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE);

		case "calendar":// Calendar/Queue/Visit Module//intake 
			if (AppConstants.DOCTOR_ROLE.equals(currentUserRole)) {
				return Collections.emptySet(); 
			}
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE);

		case "billing": // Billing Module
			if (AppConstants.DOCTOR_ROLE.equals(currentUserRole)) {
				return Collections.emptySet(); 
			}
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE);

		case "report": // Report Module
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE);
			
		case "careTeam": // Patient Profile
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE);
			
		case "refer": // ehr refer
	        return Set.of(AppConstants.OWNER_ROLE, AppConstants.DOCTOR_ROLE,AppConstants.ADMIN_ROLE,AppConstants.USER_ROLE);
	    
		case "message":  // message 
			if (AppConstants.LAB_ROLE.equals(currentUserRole)) {
				return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
						      AppConstants.FRONT_OFFICE_ROLE, AppConstants.LAB_ROLE);
			} else if(AppConstants.PHARMACY_ROLE.equals(currentUserRole)) {
				return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
						      AppConstants.FRONT_OFFICE_ROLE,AppConstants.PHARMACY_ROLE);
			} else if(AppConstants.PATIENT_ROLE.equals(currentUserRole) || AppConstants.USER_ROLE.equals(currentUserRole)) {
				return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					          AppConstants.FRONT_OFFICE_ROLE,AppConstants.USER_ROLE);
			}
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE, AppConstants.FRONT_OFFICE_ROLE, AppConstants.LAB_ROLE,
					AppConstants.PHARMACY_ROLE);
		case "audit" : 
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE, AppConstants.FRONT_OFFICE_ROLE);
		case "inPatient" : 
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE);
		case "labOrder" : 
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE, AppConstants.FRONT_OFFICE_ROLE, AppConstants.LAB_ROLE,
					AppConstants.PHARMACY_ROLE);

		default:
			return Set.of(AppConstants.OWNER_ROLE, AppConstants.ADMIN_ROLE, AppConstants.DOCTOR_ROLE,
					AppConstants.USER_ROLE, AppConstants.FRONT_OFFICE_ROLE, AppConstants.LAB_ROLE,
					AppConstants.PHARMACY_ROLE,AppConstants.PATIENT_ROLE);
		}
	}

	private List<UserDropdownListDTO> processUserDropdownResults(List<UserDropdownListDTO> users, String type) {
		if (users == null || users.isEmpty()) {
			return Collections.emptyList();
		}

		return users.stream().peek(user -> {
			user.setMobileCountryCode(getGeoCodeByGeoId(user.getMobileCountryCode()));

			if (AppConstants.SPECIALTY.equalsIgnoreCase(type)) {
				List<String> specialties = userRepository.findAllSpecialtyNamesByPartyId(user.getPartyId());
				user.setSpecialtyNames(specialties);
			}
		}).collect(Collectors.toList());
	}
	
	private List<UserDropdownListDTO> mapToUserDropdownListDTO(List<Object[]> rawList) {
	    List<UserDropdownListDTO> dtoList = new ArrayList<>();
	    for (Object[] row : rawList) {
	        UserDropdownListDTO dto = new UserDropdownListDTO();
	        String partyId = (String) row[0];
	        String roleTypeId = (String) row[1];
	        
	        dto.setPartyId((String) row[0]);
	        dto.setRoleTypeId((String) row[1]);
	        dto.setFirstName((String) row[2]);
	        dto.setMiddleName((String) row[3]);
	        dto.setLastName((String) row[4]);
	        dto.setUserLoginId((String) row[5]);
	        dto.setPrimaryPhone((String) row[6]);
	        dto.setCountryCode((String) row[7]);
	        dto.setMobileCountryCode((String) row[8]);
	        dto.setMobileNumber((String) row[9]);
	        dto.setPersonalTitle((String) row[10]);
	        
//	        if (AppConstants.LAB_ROLE.equals(roleTypeId) || AppConstants.PHARMACY_ROLE.equals(roleTypeId)) {
//	            String altUserLoginId = auxiliaryUserLoginRepository.findUserLoginIdByPartyId(partyId);
//	            if (altUserLoginId != null) {
//	                dto.setUserLoginId(altUserLoginId);
//	            }
//	        }
	        dtoList.add(dto);
	    }
	    return dtoList;
	}

	
	public String getConceptCodeByConceptCode (String conceptCode) {
		return raceRepository.findConceptNameByCode(conceptCode);
	}
	
	public String getPlanByPartyId(String partyId) {
		return partyFeaturePriceRepo.findPlanByPartyId(partyId);
	}
	
	public List<ListSpecialtyDTO> getAllSpecialtyList() {
		return partySpecialtyRepository.findAllSpecialty();
	}
	
	public void updatePartyStatus(String partyId, String statusId) {
	    Optional<Party> existingParty = partyRepository.findById(partyId);
	    if (existingParty.isPresent()) {
	        Party party = existingParty.get();
	        Optional<StatusItem> statusData = statusItemRepository.findByStatusId(statusId);
	        statusData.ifPresent(party::setStatus);
	        partyRepository.save(party);  // Preserves createdStamp and updates updatedStamp
	    }
	}
	
	public List<ContactDTO> getAddressAndSecondaryPhone(String partyId) {
		List<Object[]> addressResults = postalAddressRepository.findAddressByPartyId(partyId);
	    List<Object[]> telecomResults = telecomNumberRepository.findLatestTelecomByPartyId(partyId);

		if (Utils.isEmpty(addressResults) && Utils.isEmpty(telecomResults))  {
	            return List.of(); // Return empty list if no data found
	        }
		 ContactDTO contact = new ContactDTO(); // Correct variable name

		    // Process Address Data (if available)
		    if (!Utils.isEmpty(addressResults)) {
		        Object[] addressData = addressResults.get(0);
		        contact.setContactMechId(Utils.isEmpty(addressData[0]) ? null : addressData[0].toString());
		        contact.setAddress1(Utils.isEmpty(addressData[1]) ? null : addressData[1].toString());
		        contact.setAddress2(Utils.isEmpty(addressData[2]) ? null : addressData[2].toString());
		        contact.setCity(Utils.isEmpty(addressData[3]) ? null : addressData[3].toString());
		        contact.setPostalCode(Utils.isEmpty(addressData[4]) ? null : addressData[4].toString());
		        contact.setCountryGeoId(Utils.isEmpty(addressData[5]) ? null : addressData[5].toString());
		        contact.setStateProvinceGeoId(Utils.isEmpty(addressData[6]) ? null : addressData[6].toString());
		        contact.setNotes(Utils.isEmpty(addressData[7]) ? null : addressData[7].toString());
		        contact.setState(Utils.isEmpty(addressData[8]) ? null : addressData[8].toString());
		        contact.setCountry(Utils.isEmpty(addressData[9]) ? null : addressData[9].toString());
		    }

		    // Process Telecom Data (if available)
		    if (!Utils.isEmpty(telecomResults)) {
		        Object[] telecomData = telecomResults.get(0);
		        String countryCode = Utils.isEmpty(telecomData[0]) ? "" : telecomData[0].toString();
		        contact.setCountryCode(countryCode);
		        Map <String, String>  details =  extractPhoneDetails(telecomData[1] == null ? null : telecomData[1].toString(), null);
		        contact.setSecondaryMobile(details.get("phone"));
		    }

		    // Return a list containing only the single DTO (or empty if no data exists)
		    return (!Utils.isEmpty(contact.getContactMechId())  ||  !Utils.isEmpty(contact.getSecondaryMobile())) ? List.of(contact) : List.of();
	}
	
	@Transactional
	public void savePostalAddress(PostalAddressRequestDTO postalAddressRequestDTO) {
		
		String contactMechId = partyContactMechRepository.findByPostalAddressPartyContactMechId(postalAddressRequestDTO.getPartyId());
		
		if(Utils.isEmpty(contactMechId)) { //save postal Address
		   String generatedContactMechId = getNextSequenceValue("contactMechId");
		   ContactMechType contactMechType = new ContactMechType();
       	   contactMechType.setContactMechTypeId("POSTAL_ADDRESS");
           //First, insert into `contact_mech`
           ContactMech contactMech = new ContactMech();
           contactMech.setContactMechId(generatedContactMechId);
           contactMech.setContactMechType(contactMechType); 
           contactMechRepository.save(contactMech);  

           //Now insert into `party_contact_mech`
           PartyContactMech partyContactMech = new PartyContactMech();
           PartyContactMechIdCK partyContactMechIdCK = new PartyContactMechIdCK();
           partyContactMechIdCK.setPartyId(postalAddressRequestDTO.getPartyId());
           partyContactMechIdCK.setContactMechId(generatedContactMechId);
           partyContactMechIdCK.setFromDate(Utils.getSQLTimestamp());

           partyContactMech.setId(partyContactMechIdCK);
           partyContactMechRepository.save(partyContactMech); 

           //Now insert into `postal_address`
           PostalAddress postalAddress1 = new PostalAddress();
           postalAddress1.setContactMechId(generatedContactMechId);
           postalAddress1.setAddress1(postalAddressRequestDTO.getAddress1());
           postalAddress1.setAddress2(postalAddressRequestDTO.getAddress2());
           postalAddress1.setCity(postalAddressRequestDTO.getCity());
           postalAddress1.setPostalCode(postalAddressRequestDTO.getPostalCode());
           postalAddress1.setCountryGeoId(postalAddressRequestDTO.getCountryGeoId());
           postalAddress1.setStateProvinceGeoId(postalAddressRequestDTO.getStateProvinceGeoId());
           postalAddress1.setContinentName(postalAddressRequestDTO.getContinentName());
           postalAddress1.setNotes(postalAddressRequestDTO.getNotes());
           postalAddressRepository.save(postalAddress1);
		}
		else {//update the postal Address
		   Optional<PostalAddress> optionalPostalAddress = postalAddressRepository.findById(contactMechId);
		   if(optionalPostalAddress.isPresent()) {
			   PostalAddress postalAddress1 = optionalPostalAddress.get();
	           postalAddress1.setAddress1(postalAddressRequestDTO.getAddress1());
	           postalAddress1.setAddress2(postalAddressRequestDTO.getAddress2());
	           postalAddress1.setCity(postalAddressRequestDTO.getCity());
	           postalAddress1.setPostalCode(postalAddressRequestDTO.getPostalCode());
	           postalAddress1.setCountryGeoId(postalAddressRequestDTO.getCountryGeoId());
	           postalAddress1.setStateProvinceGeoId(postalAddressRequestDTO.getStateProvinceGeoId());
	           postalAddress1.setContinentName(postalAddressRequestDTO.getContinentName());
	           postalAddress1.setNotes(postalAddressRequestDTO.getNotes());
	           postalAddressRepository.save(postalAddress1);
		   }
		   
		}
	}
	
	@Transactional
	public void saveTeleComNumber(TelecomRequestDTO telecomRequestDTO) {
		
		String contactMechId = partyContactMechRepository.findByTeleComPartyContactMechId(telecomRequestDTO.getPartyId());
		
		if(Utils.isEmpty(contactMechId)) { //save postal Address
		   String generatedContactMechId = getNextSequenceValue("contactMechId");
		   ContactMechType contactMechType = new ContactMechType();
       	   contactMechType.setContactMechTypeId("TELECOM_NUMBER");
           //First, insert into `contact_mech`
           ContactMech contactMech = new ContactMech();
           contactMech.setContactMechId(generatedContactMechId);
           contactMech.setContactMechType(contactMechType); 
           contactMechRepository.save(contactMech); 
           
         //Now insert into `party_contact_mech`
           PartyContactMech partyContactMech = new PartyContactMech();
           PartyContactMechIdCK partyContactMechIdCK = new PartyContactMechIdCK();
           partyContactMechIdCK.setPartyId(telecomRequestDTO.getPartyId());
           partyContactMechIdCK.setContactMechId(generatedContactMechId);
           partyContactMechIdCK.setFromDate(Utils.getSQLTimestamp());

           partyContactMech.setId(partyContactMechIdCK);
           partyContactMechRepository.save(partyContactMech); 
           
           TelecomNumber telecomNumber = new TelecomNumber();
           telecomNumber.setContactMechId(generatedContactMechId);
           telecomNumber.setCountryCode(telecomRequestDTO.getCountryCode());
           telecomNumber.setMobileNumber(telecomRequestDTO.getMobileNumber());
           telecomNumber.setContactNumber(telecomRequestDTO.getContactNumber());
           telecomNumberRepository.save(telecomNumber);
		}
		else {
			Optional <TelecomNumber> optionalTelecomNumber = telecomNumberRepository.findById(contactMechId);
			if(optionalTelecomNumber.isPresent()) {
				TelecomNumber telecomNumber = optionalTelecomNumber.get();
		        telecomNumber.setCountryCode(telecomRequestDTO.getCountryCode());
		        telecomNumber.setMobileNumber(telecomRequestDTO.getMobileNumber());
		        telecomNumber.setContactNumber(telecomRequestDTO.getContactNumber());
		        telecomNumberRepository.save(telecomNumber);
			}
			
		}
	}
		
	public String getDataResourceIdByPartyId(String partyId) {
	    return partyImageDataResourceRepository.findDataResourceIdByPartyId(partyId);
	}

	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendActivationMail(MailDetailsDTO mailDetailsDTO) {
    	saveExpiredEmail(mailDetailsDTO);
    	switch (mailDetailsDTO.getType()) {
            case "USER_CREATE", "COM_USER_CREATE":
            	sendMailAsync.sendCreateUserMailAsync(mailDetailsDTO);
                break;
            case "PATIENT_CREATE":
            	sendMailAsync.sendCreatePatientMailAsync(mailDetailsDTO);
            	break;
            default:
                break;
        }
    }

    private void saveExpiredEmail(MailDetailsDTO mailDetailsDTO) {
    	userLoginRepository.findByUserLoginId(mailDetailsDTO.getType().equalsIgnoreCase("COM_USER_CREATE") ? mailDetailsDTO.getPartyIdTo() : mailDetailsDTO.getToEmail()).ifPresent(userLogin -> {
            userLogin.setPasswordExpiredTime(String.valueOf(Utils.currentTimeNow() + linkExpiryTimeInMilliseconds));
            userLogin.setPasswordSetted("false");
            userLoginRepository.save(userLogin);
            userLoginRepository.flush();
        });
    }
    
	// Helper methods
	public Patient fetchPatient(String patientPartyId) {
	    return patientRepository.findById(patientPartyId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Patient not found: " + patientPartyId));
	}

	public Doctor fetchDoctor(String doctorPartyId) {
	    return doctorRepository.findById(doctorPartyId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Doctor not found: " + doctorPartyId));
	}
	
	public HealthCareVisit fetchHealthCareVisit(String visitId) {
	    return healthCareVisitRepository.findById(visitId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Health Care Visit not found: " + visitId));
	}
	
	public Party fetchPartyId(String partyId) {
	    return partyRepository.findById(partyId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"partyId not found: " + partyId));
	}
	
	public String getCountryOrStateName(String geoId, String geoType) {
	    return geoRepository.findCountryAndStateByGeoIdAndGeoType(geoId, geoType);
	}


	public List<ListPatientDTO> getListPatient(String partyId, String search) {
		String parentId = getParentIdByPartyId(partyId);
		return patientSearchAndFilterRepository.findAllPatients(partyId, !Utils.isEmpty(search) ? search.replace("-", "") : search, parentId).stream()
				        .map(this::mapToPatientDTO)
				        .toList();
	}
	
	private ListPatientDTO mapToPatientDTO(Object[] obj) {
	    String fullName = Utils.isEmpty(obj[0]) ? null : obj[0].toString();
	    String email = Utils.isEmpty(obj[1]) ? null : obj[1].toString();
	    String partyId = Utils.isEmpty(obj[2]) ? null : obj[2].toString();
	    return new ListPatientDTO(partyId, fullName, email);
	}
	
	public void triggerPatientActivationMail(String partyId, String patientPartyId, String patientName, String email) {
	    if (Utils.isEmpty(patientName)) {
	        List<Object[]> patientNameArr = personRepository.findPersonNameByPartyId(patientPartyId);
	        patientName = patientNameArr.stream()
	                .map(objects -> objects[0] + " " + objects[1])
	                .collect(Collectors.joining(" "));
	    }
	    sendActivationMailToPatient(partyId, patientPartyId, patientName, email);
	}
	
	private void sendActivationMailToPatient(String partyId, String patientPartyId, String patientName, String patientEmail) {
		List<Object[]> doctorNameArr = personRepository.findPersonNameByPartyId(partyId);
        String doctorName = doctorNameArr.stream()
            .map(objects -> Utils.isEmpty(objects[2]) ? "Dr" : objects[2] + "." + objects[0] + " " + objects[1])
            .collect(Collectors.joining());
        //Send mail
        MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
        mailDetailsDTO.setPartyIdFrom(partyId);
        mailDetailsDTO.setPartyIdTo(patientPartyId);
    	mailDetailsDTO.setToEmail(patientEmail);
        mailDetailsDTO.setDoctorName(doctorName);
        mailDetailsDTO.setPatientName(patientName);
    	mailDetailsDTO.setType("PATIENT_CREATE");
        sendActivationMail(mailDetailsDTO);
	}
	
	public void triggerUserActivationMail(String partyId, String userPartyId, String email, String userType, String name) {
	    if (Utils.isEmpty(name)) {
	        List<Object[]> userNameArr = personRepository.findPersonNameByPartyId(userPartyId);
	        name = userNameArr.stream()
	                .map(objects -> objects[0] + " " + objects[1])
	                .collect(Collectors.joining(" "));
	    }
	    if(Utils.isEmpty(email)) {
	    	email = userLoginRepository.findOnlyUserLoginId(userPartyId);
	    }
	    sendActivationMailToUser(partyId, userPartyId, name, email, userType);
	}

	// Keep this private
	private void sendActivationMailToUser(String partyId, String userPartyId, String name, String email, String userType) {
	    MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
	    mailDetailsDTO.setPartyIdFrom(partyId);
	    mailDetailsDTO.setPartyIdTo(userPartyId);
	    mailDetailsDTO.setToEmail(email);
	    mailDetailsDTO.setDoctorName(name);
	    mailDetailsDTO.setType(userType);
	    sendActivationMail(mailDetailsDTO);
	}

	public ResponseEntity<Map<String, String>> triggerActivationMail(ActivationMailDTO activationMailDTO) {
	    if (Utils.isEmpty(activationMailDTO.getType())) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid activation mail type");
	    }
	    String type = activationMailDTO.getType().toLowerCase();
	    String partyId = CurrentUserUtils.getPartyId();
	    List<String> partyIdToList = activationMailDTO.getPartyIdTo();
	    String email = activationMailDTO.getEmail();

	    if ("patient".equalsIgnoreCase(type)) {
	    	for (String partyIdTo : partyIdToList) {
		        triggerPatientActivationMail(partyId, partyIdTo, null, email);
			}
	    } else if ("user".equalsIgnoreCase(type)) {
	    	for (String partyIdTo : partyIdToList) {
		        String role = partyRoleRepo.findRoleByPartyId(partyIdTo);
		        String template = Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(role) 
		        		? "COM_USER_CREATE" 
		                : "USER_CREATE";
		        triggerUserActivationMail(partyId, partyIdTo, email, template, null);
	    	}
	    }
	    return ResponseEntity.ok(Map.of("message", "The activation mail has been sent."));
	}
	
    public String getFullNameByPartyId(String partyId) {
        List<Object[]> personData = personRepository.findPersonNameByPartyId(partyId);
        return personData.isEmpty() ? null : personData.get(0)[0].toString() + " " + personData.get(0)[1].toString();
    }
    
    public String getFullNameWithTitleByPartyId(String partyId) {
        List<Object[]> personData = personRepository.findPersonNameByPartyId(partyId);
        return personData.isEmpty() ? null : Utils.isEmpty(personData.get(0)[2]) ? personData.get(0)[0].toString() + " " + personData.get(0)[1].toString() : personData.get(0)[2].toString() + ". " + personData.get(0)[0].toString() + " " + personData.get(0)[1].toString();
    }
    
    // Retrieve User settings 
    public List<UserSettingDTO> getUserSettingsByLoginId(String doctorPartyId) {
        List<UserSettingDTO> settingList = new ArrayList<>();

        if (doctorPartyId == null || doctorPartyId.isEmpty()) {
            return settingList;
        }

        return userSettingRepository.findSettingTypeIdAndValue1ByPatientPartyId(doctorPartyId);

    }

    // Retrieve the Audit Logs
    public Page<AuditLogSummaryDTO> getAuditLogs(String visitId, Pageable pageable) {

        Page<AuditLogSummaryDTO> auditLogPage = healthCareAuditRepository.findByProductId(visitId, pageable);

        // Format dates and enrich data
        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy hh:mm a");

        auditLogPage.forEach(log -> {
            String doctorName = getFullNameByPartyId(log.getPartyIdFrom());
            String patientName = getFullNameByPartyId(log.getPartyIdTo());

            log.setDoctorName(doctorName);
            log.setPatientName(patientName);

            if (log.getTimeStamp() != null) {
                log.setCreatedDate(formatter.format(log.getTimeStamp()));
            }
        });

        return auditLogPage;
    }
    
    public String getUserType(String role) {
        if (Utils.isEmpty(role)) {
            return "O"; 
        }
        
        switch (role.toUpperCase()) {
            case AppConstants.OWNER_ROLE, AppConstants.DOCTOR_ROLE -> {
                return "D";
            }
            case AppConstants.USER_ROLE -> {
                return "U";
            }
            default -> {
                return "O";
            }
        }
    }
    
    public List<Map<String, Object>> medicalCodeResponseMapping(List<? extends MedicalCodeDTO> codes, boolean includeCodePointId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (MedicalCodeDTO code : codes) {
            Map<String, Object> map = new HashMap<>();
            map.put("codeType", code.getCodeType());
            map.put("codeId", code.getCodeId());
            map.put("description", code.getDescription());
            map.put("price", code.getPrice());
            if (includeCodePointId && code.getProcedureCode() != null) {
                map.put("procedureCode", code.getProcedureCode());
            }
            if(includeCodePointId && code.getCtr() != null) {
            	map.put("units", code.getUnits());
            	map.put("ctr", code.getCtr());
            }
            if(includeCodePointId && ("medication".equalsIgnoreCase(code.getType()))) {
                map.put("Strength", code.getStrength());
                map.put("SigCode", code.getSigCode());
                map.put("DispQuantity", code.getDispQuantity());
            }
            result.add(map);
        }
        return result;
    }
    
    public <T> void validateExistence(String id, Function<String, Optional<T>> finder) {
        finder.apply(id).orElseThrow(() -> new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST));
    }
    
    public ResponseEntity<byte[]> patientDocumentDownload(String patientPartyId, List<String> resourceIds) {
//      List<String> resourceIds = request.getResourceIds();
//      String patientPartyId = request.getPatientPartyId();

        if (Utils.isEmpty(resourceIds) || Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Resource ID or Patient Party ID is missing or invalid.");
        }

        // If only one file, return it directly
        if (resourceIds.size() == 1) {
            String resourceId = resourceIds.get(0);

            if (!physicalExaminationRepository.findByDataResourceId(resourceId).isEmpty()) {
                return mongoDBService.prepareDownloadFileResponse(AppConstants.MONGO_DB_PHY_EXAM, resourceId);
            } else if (!healthCarePartyImageDataResourceRepository.findByDataResourceId(resourceId).isEmpty()) {
                return mongoDBService.prepareDownloadFileResponse(AppConstants.MONGO_DB_ATTACH_FILE, resourceId);
            } else if (!healthCareLabDataResourceRepository.findByHealthCareLabDataResourceId(resourceId).isEmpty()) {
                return mongoDBService.prepareDownloadFileResponse(AppConstants.MONGO_DB_LAB, resourceId);
            } else {
                throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Resource ID not found in any document source.");
            }
        }

        // If multiple, collect files from both sources
        List<ReadFileDTO> allFiles = new ArrayList<>();

        for (String resourceId : resourceIds) {
            if (!physicalExaminationRepository.findByDataResourceId(resourceId).isEmpty()) {
                List<ReadFileDTO> files = mongoDBService.getFiles(AppConstants.MONGO_DB_PHY_EXAM, List.of(resourceId));
                allFiles.addAll(files);
            } else if (!healthCarePartyImageDataResourceRepository.findByDataResourceId(resourceId).isEmpty()) {
                List<ReadFileDTO> files = mongoDBService.getFiles(AppConstants.MONGO_DB_ATTACH_FILE, List.of(resourceId));
                allFiles.addAll(files);
            } else if (!healthCareLabDataResourceRepository.findByHealthCareLabDataResourceId(resourceId).isEmpty()) {
            	List<ReadFileDTO> files = mongoDBService.getFiles(AppConstants.MONGO_DB_LAB, List.of(resourceId));
                allFiles.addAll(files);
            }
        }

        if (allFiles.isEmpty()) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No valid files found to download.");
        }

        byte[] zipBytes = createZipWithMultipleFiles(allFiles);
        List <Object[]> patientNames =personRepository.findPersonNameByPartyId(patientPartyId);

        String patientName = patientNames.stream()
                .map(objects -> objects[0] + "_" + objects[1])
                .collect(Collectors.joining(" "));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(patientName+"_"+ Utils.getCurrentTimestamp() + ".zip")
                .build());
        headers.setContentLength(zipBytes.length);

        return new ResponseEntity<>(zipBytes, headers, HttpStatus.OK);
    }

    
    public ResponseEntity<byte[]> downloadEHRFiles(HttpServletRequest request, String resourceId, String visitId) {
    	String path = request.getRequestURL().toString();

	    if (Utils.isEmpty(resourceId) && Utils.isEmpty(visitId)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	    }

	    // Single file download
	    if (!Utils.isEmpty(resourceId)) {
	        if (path.contains("physical-examination")) {
	            return mongoDBService.prepareDownloadFileResponse(AppConstants.MONGO_DB_PHY_EXAM, resourceId);
	        } else if (path.contains("attach-file")) {
	            return mongoDBService.prepareDownloadFileResponse(AppConstants.MONGO_DB_ATTACH_FILE, resourceId);
	        }
	    } else if(!Utils.isEmpty(visitId)) {
	    	List<ReadFileDTO> files;
	        String zipName;
	        if (path.contains("physical-examination")) {
	        	List<String> resourceIds = physicalExaminationRepository.findAllResourceIdByVisitId(visitId);
	        	if(resourceIds == null || resourceIds.isEmpty() || resourceIds.stream().allMatch(Objects::isNull)) {
	            	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "There are no files to download");
	            }
	            files = mongoDBService.getFiles(AppConstants.MONGO_DB_PHY_EXAM, resourceIds);
	            zipName = "Physical-examination ";
	        } else if (path.contains("attach-file")) {
		        List<String> resourceIds = healthCarePartyImageDataResourceRepository.findAllResourceIdByVisitId(visitId);
		        if(resourceIds == null || resourceIds.isEmpty() || resourceIds.stream().allMatch(Objects::isNull)) {
	            	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "There are no files to download");
	            }
		        files = mongoDBService.getFiles(AppConstants.MONGO_DB_ATTACH_FILE, resourceIds);
	            zipName = "Attach-file ";
	        } else {
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid download path");
	        }

	        byte[] zipBytes = createZipWithMultipleFiles(files);

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
	        headers.setContentDisposition(ContentDisposition.attachment()
	                .filename(zipName + Utils.getCurrentTimestamp() + ".zip")
	                .build());
	        headers.setContentLength(zipBytes.length);

	        return new ResponseEntity<>(zipBytes, headers, HttpStatus.OK);
	    }
	    return ResponseEntity.noContent().build();
    }
    
    private byte[] createZipWithMultipleFiles(List<ReadFileDTO> files) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {

            Set<String> fileNameTracker = new HashSet<>();

            for (ReadFileDTO file : files) {
                String originalFileName = !Utils.isEmpty(file.getFileName()) ? file.getFileName() : UUID.randomUUID().toString();
                String finalFileName = originalFileName;

                int counter = 1;
                // Ensure unique filenames inside the zip
                while (fileNameTracker.contains(finalFileName)) {
                    int dotIndex = originalFileName.lastIndexOf(".");
                    if (dotIndex != -1) {
                        String nameWithoutExtension = originalFileName.substring(0, dotIndex);
                        String extension = originalFileName.substring(dotIndex);
                        finalFileName = nameWithoutExtension + "(" + counter + ")" + extension;
                    } else {
                        finalFileName = originalFileName + "(" + counter + ")";
                    }
                    counter++;
                }

                fileNameTracker.add(finalFileName);

                ZipEntry zipEntry = new ZipEntry(finalFileName);
                zos.putNextEntry(zipEntry);
                zos.write(file.getFileContent());
                zos.closeEntry();
            }

            zos.finish();
            return baos.toByteArray();

        } catch (IOException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Failed to create ZIP file.");
        }
    }
    
    public String formatFullName(Object[] personInfo) {
        if (personInfo == null || personInfo.length < 3) return "";

        String title = personInfo[2] != null ? personInfo[2].toString().trim() : "";
        String firstName = personInfo[0] != null ? personInfo[0].toString().trim() : "";
        String lastName = personInfo[1] != null ? personInfo[1].toString().trim() : "";

        return (!title.isEmpty() ? title + ". " : "") + firstName + " " + lastName;
    }
    
    
    @Transactional
    public void updateSmsCount(long oldTimeStamp, long newTimeStamp,String orgId) {

    	String partyId;
    	if(Utils.isEmpty(orgId)) {
        partyId = CurrentUserUtils.getParentId();
    	}else {
    	partyId=orgId;
    	}
        
        List <Object[]> partySubscriptionPlan = partySubscriptionPlanRepository.findSubStatusAndCycleEndByPartyId(partyId);
    
        if (partySubscriptionPlan.isEmpty()) {
            return;
        }

        Object[] firstRecord = partySubscriptionPlan.get(0);
        String status = (String) firstRecord[0]; // assuming status is the first element

        if (!"active".equalsIgnoreCase(status)) {
            return;
        }
        
        Optional<PartyFeaturePrice> optionalFeature = partyFeaturePriceRepo.findByPartyIdTo(partyId);

        if (optionalFeature.isPresent()) {
            PartyFeaturePrice feature = optionalFeature.get();

            // Skip BASIC plan
            if (!"BASIC".equalsIgnoreCase(feature.getFeatureService())) {

                // Fetch country for this party
                //Optional<String> countryOpt = partyContactMechRepository.findCountryGeoIdByPartyId(partyId);
                //if (countryOpt.isEmpty()) return;

                //String countryCode = countryOpt.get();
                
                String countryCode = feature.getId().getCountryGeoId();
                String planCode = feature.getId().getFeatureId(); // Assuming this is the subscription plan
                
                String basePlan = Utils.formatSubscriptionPlan(planCode);

                // If you want to convert any planCode to a default *monthly* version:
                   if("PREMIUM_PLUS".equals(basePlan)) {
                   	basePlan =  "PREMIUM_MONTHLY_PLUS";
                   }
                   else {
                   	basePlan = basePlan + "_MONTHLY";
                   }

                // Fetch SMS limit from country + plan
                Optional<String> smsLimitOpt = healthCarePartySmsCountryRepository.findSmsLimitByCountryCodeAndSubscriptionPlan(countryCode, basePlan);

                if (smsLimitOpt.isPresent()) {
                    
                    Optional<HealthCareSmsCount> existing = healthCareSmsCountRepository.findByPartyIdFrom(partyId);

                    // Convert timestamps if needed
                    if (oldTimeStamp < newTimeStamp) {
                    	
                    	int userCount = Integer.parseInt(partyFeaturePriceRepo.countByPartyIdFrom(partyId));
                        int smsLimit = Integer.parseInt(smsLimitOpt.get()) * userCount;

                        // Multiply by 12 if plan is YEARLY
                        if (planCode.endsWith("YEARLY")) {
                            smsLimit *= 12;
                        }
                        
                        HealthCareSmsCount existingRecord = existing.orElseGet(() -> {
                            HealthCareSmsCount newRecord = new HealthCareSmsCount();
                            newRecord.setPartyIdFrom(partyId);
                            return newRecord;
                        });

                        existingRecord.setSubscriptionPlan(planCode);
                        existingRecord.setSmsCount("0");
                        existingRecord.setSmsLimit(String.valueOf(smsLimit));

                        healthCareSmsCountRepository.save(existingRecord);
                    }
                } else {
                    // No SMS limit configured for this country + plan, so there is nothing to compute or update
                    log.warn("No SMS limit found for partyId={}, country={}, plan={}; skipping SMS count update",
                            partyId, countryCode, basePlan);
                }
            }
        }
    }

    
    public void setSMSLimit(String orgId) {
    	String partyId;
    	if(Utils.isEmpty(orgId)) {
        partyId = CurrentUserUtils.getParentId();
    	}else {
    	partyId=orgId;
    	}
        
        List <Object[]> partySubscriptionPlan = partySubscriptionPlanRepository.findSubStatusAndCycleEndByPartyId(partyId);
    
        if (partySubscriptionPlan.isEmpty()) {
            return;
        }

        Object[] firstRecord = partySubscriptionPlan.get(0);
        String status = (String) firstRecord[0]; // assuming status is the first element

        if (!"active".equalsIgnoreCase(status)) {
            return;
        }

        Optional<PartyFeaturePrice> optionalFeature = partyFeaturePriceRepo.findByPartyIdTo(partyId);
        if (optionalFeature.isEmpty()) return;

        PartyFeaturePrice feature = optionalFeature.get();
        if (!"BASIC".equalsIgnoreCase(feature.getFeatureService())) {

            //Optional<String> countryOpt = partyContactMechRepository.findCountryGeoIdByPartyId(partyId);
            //if (countryOpt.isEmpty()) return;

            //String countryCode = countryOpt.get();
            
            String countryCode = feature.getId().getCountryGeoId();
            String planCode = feature.getId().getFeatureId();

            String basePlan = Utils.formatSubscriptionPlan(planCode);

         // If you want to convert any planCode to a default *monthly* version:
            if("PREMIUM_PLUS".equals(basePlan)) {
            	basePlan =  "PREMIUM_MONTHLY_PLUS";
            }
            else {
            	basePlan = basePlan + "_MONTHLY";
            }
            
            Optional<String> smsLimitOpt = healthCarePartySmsCountryRepository.findSmsLimitByCountryCodeAndSubscriptionPlan(countryCode, basePlan);
            if (smsLimitOpt.isEmpty()) return;

            int userCount = Integer.parseInt(partyFeaturePriceRepo.countByPartyIdFrom(partyId));
            int smsLimit = Integer.parseInt(smsLimitOpt.get()) * userCount;

            Optional<HealthCareSmsCount> optionalSmsCount = healthCareSmsCountRepository.findById(partyId);
            HealthCareSmsCount record;

            if (optionalSmsCount.isPresent()) {
                record = optionalSmsCount.get();
            } else {
                record = new HealthCareSmsCount();
                record.setPartyIdFrom(partyId);
//                Optional<Party> partyOptional = partyRepository.findById(partyId);
//                if (partyOptional.isEmpty()) return;
//                record.setParty(partyOptional.get());
            }
            
            if (planCode.endsWith("YEARLY")) {
                smsLimit *= 12;
            }
            record.setSubscriptionPlan(planCode);
            record.setSmsLimit(String.valueOf(smsLimit));

            healthCareSmsCountRepository.save(record);
        }
    }
    
    public SmsLimitDTO getSMSUsage() {
    	Optional <HealthCareSmsCount>  optionalSmsCount =  healthCareSmsCountRepository.findByPartyIdFrom(CurrentUserUtils.getParentId());
    	SmsLimitDTO dto = new SmsLimitDTO();
    	if(optionalSmsCount.isPresent()) {
    		dto.setSmsCount(optionalSmsCount.get().getSmsCount());
    		dto.setSmsLimit(optionalSmsCount.get().getSmsLimit());
    	}
    	
    	return dto;
    }
    
    public boolean sentSMSCountryVerification(String partyId) throws Exception {
        partyId = partyId == null ? CurrentUserUtils.getParentId() : partyId;
        
        String smsStatus = personRepository.findSmsNotification(partyId);
        if(Utils.isEmpty(smsStatus) || smsStatus.equals("N")) {
        	return false;
        }
        
        // Check subscription plan status
        List<Object[]> partySubscriptionPlan = partySubscriptionPlanRepository.findSubStatusAndCycleEndByPartyId(partyId);
        if (partySubscriptionPlan.isEmpty() || partySubscriptionPlan.get(0) == null || 
            !"active".equalsIgnoreCase(String.valueOf(partySubscriptionPlan.get(0)[0]))) {
            return false; // Not an active subscription
        }

        // Check if the feature is BASIC (which doesn't require SMS limit check)
        Optional<PartyFeaturePrice> optionalFeature = partyFeaturePriceRepo.findByPartyIdTo(partyId);
        if (optionalFeature.isEmpty()) {
            return false; // No feature config found
        }

        PartyFeaturePrice feature = optionalFeature.get();
        if ("BASIC".equalsIgnoreCase(feature.getFeatureService())) {
            return true; // BASIC plan doesn't require SMS count check
        }

        // Check SMS count and limit
        Optional<HealthCareSmsCount> smsCountOpt = healthCareSmsCountRepository.findByPartyIdFrom(partyId);
        if (smsCountOpt.isPresent()) {
            HealthCareSmsCount smsCount = smsCountOpt.get();
            int count = 0;
            if(!Utils.isEmpty(smsCount.getSmsCount())) {
            	count = Integer.parseInt(smsCount.getSmsCount());
            }
            
            int limit = Integer.parseInt(smsCount.getSmsLimit());

            if (count < limit) {
                return true; // SMS can be sent
            } else {
                // Disable text notifications for users under this party
                List<Object> userList = partyFeaturePriceRepo.findByPartyIdForm(partyId);
                for (Object user : userList) {
                    Optional<Person> optionalPerson = personRepository.findById(user.toString());
                    optionalPerson.ifPresent(person -> {
                        person.setTextNotifications("N");
                        personRepository.save(person);
                    });
                }

                // Optionally: throw an exception or return false
                throw new Exception("SMS not sent as the limit has been reached");
            }
        }

        return false; // Default fallback
    }
    
    public List<Map<String, Object>> getPatientProblems(String search) {
		return getCode(patientSearchAndFilterRepository.findAllProblems(search, CurrentUserUtils.getGrandParentId()), false);
    }

    public List<Map<String, Object>> getPatientSymptoms(String search) {
		return getCode(patientSearchAndFilterRepository.findAllSymptoms(search, CurrentUserUtils.getGrandParentId()), true);
    }

    private List<Map<String, Object>> getCode(List<Object[]> data, boolean isSymptom) {
    	List<Map<String, Object>> result = new ArrayList<>();
    	for (Object[] obj : data) {
    		Map<String, Object> map = new HashMap<>();
    		map.put("shortDescription", Utils.isEmpty(obj[0]) ? null : obj[0].toString().trim());    		
    		map.put("icdCode", obj[1]); 
    		if(isSymptom) {
        		map.put("codeType", "ICD10");
        		if(obj.length > 2) {
            		map.put("description", obj[2]);
        		}
    		} else {
    			map.put("codeType", obj[2]);
    		}
    		result.add(map);
		}
    	return result;
	}

    public String getGeoCodeByGeoId(String geoId) {
        if (Utils.isEmpty(geoId)) return " ";

        return geoRepository.findGeoCodeByGeoId(geoId);
    }
    
	
	@Async
	public void getAllPrivileges(String plan,String role, AtomicReference<List<String>> privileges) {
		privileges.set(authorizationRepository.findAllPrivileges(plan, role));
	}
	
	public List<String> getAllPrivileges(String plan,String role) {
		return authorizationRepository.findAllPrivileges(plan, role);
	}
	
	public List<AuxiliaryUserDTO> getAuxiliaryUsers(String type, String search) {
	    if (Utils.isEmpty(type) || (!"lab".equalsIgnoreCase(type) && !"pharmacy".equalsIgnoreCase(type))) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Type is missing or invalid. Only 'lab' or 'pharmacy' is allowed.");
	    }		  
		String parentPartyId = CurrentUserUtils.getGrandParentId();
		String sanitizedSearchTerm = Utils.isEmpty(search) ? null : search.replaceAll("[^a-zA-Z0-9@\\-.]", "");		
	    return auxiliaryUserLoginRepository.findAuxiliaryUsers(parentPartyId, type, sanitizedSearchTerm);
	}

	public Map<Integer, Boolean> parsePreference(String prefString) {
        if (prefString == null || prefString.isBlank()) return Collections.emptyMap();

        return Arrays.stream(prefString.split(" "))
            .map(s -> s.split(":"))
            .filter(a -> a.length == 2)
            .collect(Collectors.toMap(
                a -> Integer.parseInt(a[0]),
                a -> Boolean.parseBoolean(a[1])
            ));
    }
	
	public void sendAuxiliaryInviteMail(String partyId, String userPartyId, String email, String userType, String name) {
	    MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
	    mailDetailsDTO.setPartyIdFrom(partyId);
	    mailDetailsDTO.setPartyIdTo(userPartyId);
	    mailDetailsDTO.setToEmail(email);
	    mailDetailsDTO.setDoctorName(name);
	    mailDetailsDTO.setType(userType);
	    sendMailAsync.sendAuxiliaryInviteMailAsync(mailDetailsDTO);
	}
	

	private static final List<String> VALID_MOBILE_COUNTRY_CODES = new ArrayList<>(Arrays.asList("91", "1", "92"));

    
    public Map<String, String> extractPhoneDetails(String phone, String mobileCountryCodeFromDb) {
        Map<String, String> result = new HashMap<>();

        if (phone == null) {
            result.put("mobileCountryCode", null);
            result.put("phone", null);
            return result;
        }

        // Remove all non-digit characters except +
        phone = phone.replaceAll("[^\\d+]", "");

        // If country code is already available from DB, use it directly
        if (mobileCountryCodeFromDb != null && !mobileCountryCodeFromDb.isEmpty()) {
            result.put("mobileCountryCode", mobileCountryCodeFromDb);
            result.put("phone", phone);
            return result;
        }

        // Remove '+' if present
        if (phone.startsWith("+")) {
            phone = phone.substring(1);
        }
        Optional<UserLogin> userLogin = userLoginRepository.findByPartyId(CurrentUserUtils.getParentId());
        
        if(userLogin.isPresent()) {
        	if(userLogin.get().getCountryCode() != null) {
            	VALID_MOBILE_COUNTRY_CODES.add(userLogin.get().getCountryCode());
            }
        }
        
        // Try matching known mobile country codes
        for (String code : VALID_MOBILE_COUNTRY_CODES) {
            if (phone.startsWith(code)) {
                result.put("mobileCountryCode", code);
                result.put("phone", phone.substring(code.length()));
                return result;
            }
        }

        // Fallback - return full phone as is
        result.put("mobileCountryCode", null);
        result.put("phone", phone);
        return result;
    }

    
    public List<String> getPatientAllLabels(String search) {
    	return moduleLabelRepository.findLabelsByOganizationId(CurrentUserUtils.getGrandParentId(), "PERSON", search);
    }
    
    public String convertToYYYYMMDD(String inputDate) {
        List<String> possibleFormats = Arrays.asList(
            "MM/dd/yyyy",
            "dd/MM/yyyy",
            "yyyy-MM-dd",
            "MM-dd-yyyy",
            "dd-MM-yyyy",
            "yyyy/MM/dd",
            "yyyy.MM.dd",
            "MM.dd.yyyy",
            "dd.MM.yyyy"
        );

        for (String format : possibleFormats) {
            try {
                DateTimeFormatter parser = DateTimeFormatter.ofPattern(format);
                LocalDate date = LocalDate.parse(inputDate, parser);
                return date.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            } catch (Exception e) {
            }
        }
        throw new RuntimeException("Invalid date format: " + inputDate);
    }

    
}
