package com.health.auth.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.health.auth.dto.JwtTokenDto;
import com.health.auth.dto.OtpDTO;
import com.health.auth.dto.SignInDTO;
import com.health.auth.dto.SignInResponseDTO;
import com.health.auth.dto.SignupDTO;
import com.health.auth.dto.SignupResponseDTO;
import com.health.auth.dto.TermsUpdateDTO;
import com.health.auth.dto.TokenRequestDto;
import com.health.auth.dto.UserCacheData;
import com.health.common.dto.HealthCareAuditDTO;
import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.common.repository.ContactMechRepository;
import com.health.common.repository.ContactMechTypeRepository;
import com.health.common.repository.PartyContactMechRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRelationshipTypeRepository;
import com.health.common.repository.PartyRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.PartyTypeRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.PostalAddressRepository;
import com.health.common.repository.RoleTypeRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.MailDetailsDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.repository.HealthAccountTrackRepository;
import com.health.external.repository.LoginTrackerRepository;
import com.health.external.service.GenerateTemplateService;
import com.health.external.service.GeoService;
import com.health.external.service.SmsTemplateGeneratorService;
import com.health.model.entity.ContactMech;
import com.health.model.entity.ContactMechType;
import com.health.model.entity.Doctor;
import com.health.model.entity.HealthAccountTrack;
import com.health.model.entity.LoginTracker;
import com.health.model.entity.Party;
import com.health.model.entity.PartyContactMech;
import com.health.model.entity.PartyContactMechIdCK;
import com.health.model.entity.PartyGroup;
import com.health.model.entity.PartyQual;
import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PartyRelationshipType;
import com.health.model.entity.PartyRole;
import com.health.model.entity.PartyType;
import com.health.model.entity.Person;
import com.health.model.entity.PostalAddress;
import com.health.model.entity.RoleType;
import com.health.model.entity.UserLogin;
import com.health.model.entity.UserSetting;
import com.health.model.entity.UserSettingIdCK;
import com.health.subscription.repository.PartyFeaturePriceRepository;
import com.health.subscription.repository.PartySubscriptionPlanRepository;
import com.health.subscription.service.SubscriptionService;
import com.health.users.dto.UserSettingDTO;
import com.health.users.repository.DoctorRepository;
import com.health.users.repository.PartyGroupRepository;
import com.health.users.repository.PartyQualRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.users.service.IPRequestTrackerService;
import com.health.users.service.UserValidationService;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@lombok.extern.slf4j.Slf4j
public class HomeService {

	/** DEV ONLY: accept any signup OTP (no SMS provider). Default off. */
	@org.springframework.beans.factory.annotation.Value("${app.dev.bypass-registration:false}")
	private boolean bypassRegistration;

	private final UserValidationService userValidationService;
    private final GeoService geoService;
    private final GenerateTemplateService generateTemplateService;
    private final JwtService jwtService;
    private final CommonService commonService;
	private final HealthCareAuditService healthCareAuditService;
    private final IPRequestTrackerService ipRequestTrackerService;
    private final UserCacheService userCacheService;
    private final HealthCareVisitService healthCareVisitService;
    private final Gson gson;
    private final SubscriptionService subscriptionservice;
    private final SmsTemplateGeneratorService smsTemplateGeneratorService;
    
    private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepo;
    private final UserLoginRepository userLoginRepository;
    private final PartyRepository partyRepository;
    private final PartyGroupRepository partyGroupRepository; 
    private final PersonRepository personRepository;
    private final PartyTypeRepository partyTypeRepository;
    private final ContactMechTypeRepository contactMechTypeRepository;
    private final PartyContactMechRepository partyContactMechRepository;
    private final PostalAddressRepository postalAddressRepository;
    private final RoleTypeRepository roleTypeRepository;
    private final PartyRoleRepository partyRoleRepository;
    private final PartyRelationshipTypeRepository partyRelationshipTypeRepository;
    private final PartyRelationshipRepository partyRelationshipRepository;
    private final UserSettingRepository userSettingRepository;
    private final DoctorRepository doctorRepository;
    private final ContactMechRepository contactMechRepository;
    private final PartySubscriptionPlanRepository partySubscriptionPlanRepository;
    private final PartyQualRepository partyQualRepository;
    private final PartyFeaturePriceRepository featurePriceRepository;
    private final LoginTrackerRepository loginTrackerRepository;
    private final HealthAccountTrackRepository healthAccountTrackRepository;
    
    
    	@Transactional
	    public ResponseEntity<Object> signUp(HttpServletRequest httpRequest,SignupDTO request) throws JsonProcessingException {
    		
//    		 //Proceed with the signUp process if the IP is not blocked
//    		if (ipRequestTrackerService.verifyBlockedIpAddress(httpRequest)) {
//    			throw new GlobalException(ResponseMessage.IP_BLOCKED);
//    		}
//    		
//    		// Check if the IP address has exceeded the request limit
//            if (ipRequestTrackerService.isBlocked(httpRequest,request)) {
//            	throw new GlobalException(ResponseMessage.TOO_MANY_REQUESTS);
//            }
//            
//	       // Check if email already existsResponse
//	    	if (!Utils.isEmpty(request.getUserLoginId())) {
//	    		Optional <UserLogin> existingUserLogin = userValidationService.validateUserLoginId(request.getUserLoginId());
//	    		if (existingUserLogin.isPresent()) {
//	    			throw new GlobalException(ResponseMessage.USER_ALREADY_EXISTS);
//	    		}
//	    	}
//	    	
//	    	// Check if mobile number already exists
//	    	if (!Utils.isEmpty(request.getMobileNumber()) && !Utils.isEmpty(request.getCountryCode())) {
//	    		Optional <UserLogin> existingMobile = userValidationService.validateMobileNumber(request.getMobileNumber(),request.getCountryCode());
//	    		if (existingMobile.isPresent()) {
//	    			throw new GlobalException(ResponseMessage.MOBILE_NUMBER_EXISTS);
//	    		}
//	    	}
//	
	       // Get continent code example: IN,US
	       String continentCode = geoService.getCountryCodeFromCountry(request.getContinentCode());
	       
	       // Format mobile number
//	       String mobileNumber = Utils.removeSpecialCharactersFromPhoneNumber(request.getMobileNumber(),request.getContinentCode());
	       
	       //save party
//	       Party party = new Party();
//	       List<PartyType> partyType = partyTypeRepository.findAllByParentType_PartyTypeId("PARTY_GROUP");
//	       party.setPartyId(commonService.getNextSequenceValue("partyId"));
//	       party.setPartyType(partyType.get(0).getParentType());
//	       party.setCreatedDate(Utils.getSQLTimestamp());
//	       partyRepository.save(party);
//	       
//	       //save user login for information
//	       UserLogin userLogin = new UserLogin();
//	       userLogin.setUserLoginId(request.getUserLoginId());
//	       userLogin.setParty(party);
//	       userLogin.setCountryCode(request.getCountryCode());
//	       userLogin.setPrimaryPhone(mobileNumber);
//	       userLogin.setMobileNumber(request.getMobileNumber());
//	       userLogin.setMobileCountryCode(continentCode);
//	       userLogin.setPasswordSetted("false");
//	       userLogin.setCountryByIp(request.getContinentCode());
//	       userLogin.setIsSystem("1");
//	       userLoginRepository.save(userLogin);
	       

	       //save party done on the otp verification step
	       //save user login partially done on the otp verification step
	       userLoginRepository.findById(request.getUserLoginId()).ifPresentOrElse(existingUserLogin -> {
//	    	   existingUserLogin.setMobileCountryCode(continentCode);
	    	   existingUserLogin.setPasswordSetted("false");
	    	   existingUserLogin.setCountryByIp(request.getContinentCode());
	    	   existingUserLogin.setIsSystem("1");
		       userLoginRepository.save(existingUserLogin);
	       }, () -> {
	           throw new GlobalException(ResponseMessage.USER_ALREADY_EXISTS);
	       });
	       
	       //save Organization name
	       Optional<Party> existingParty = partyRepository.findById(request.getPartyId());
	       if (existingParty.isPresent()) {
	           PartyGroup partyGroup = new PartyGroup();
	           partyGroup.setParty(existingParty.get()); // Use the managed instance
	           partyGroup.setGroupName(request.getLastName() + " Organization");
	           partyGroupRepository.save(partyGroup);
	       } else {
	           throw new GlobalException("Party with ID " + request.getPartyId() + " not found");
	       }

	       //save Person information
	       Person person = new Person();
	       person.setPartyId(request.getPartyId());
	       person.setFirstName(request.getFirstName());
	       person.setLastName(request.getLastName());
	       person.setReminderEmailInterval("24");
	       person.setEmailNotifications("Y");
	       personRepository.save(person);
	       
	       //save Address information
	       Optional<ContactMechType> contactMechType = contactMechTypeRepository.findByContactMechTypeId("POSTAL_ADDRESS");

	       if (contactMechType.isPresent()) {
	           String generatedContactMechId = commonService.getNextSequenceValue("contactMechId");
	           
	           //First, insert into `contact_mech`
	           ContactMech contactMech = new ContactMech();
	           contactMech.setContactMechId(generatedContactMechId);
	           contactMech.setContactMechType(contactMechType.get()); 
	           contactMechRepository.save(contactMech);  

	           // Now insert into `party_contact_mech`
	           PartyContactMech partyContactMech = new PartyContactMech();
	           PartyContactMechIdCK partyContactMechIdCK = new PartyContactMechIdCK();
	           partyContactMechIdCK.setPartyId(request.getPartyId());
	           partyContactMechIdCK.setContactMechId(generatedContactMechId);
	           partyContactMechIdCK.setFromDate(Utils.getSQLTimestamp());

	           partyContactMech.setId(partyContactMechIdCK);
	           partyContactMechRepository.save(partyContactMech); 

	           //Now insert into `postal_address`
	           PostalAddress postalAddress = new PostalAddress();
	           postalAddress.setContactMechId(generatedContactMechId);
	           postalAddress.setCity(request.getCity());
	           postalAddress.setPostalCode(request.getPostalCode());
	           postalAddress.setCountryGeoId(continentCode);
	           postalAddress.setContinentName(request.getContinentName());
	           postalAddressRepository.save(postalAddress); 
	       }

	       //save to Role for the Sign up User
	       //PARTY_RELATIONSHIP_TYPE
	       Optional<PartyRelationshipType> relationshipType = partyRelationshipTypeRepository.findByPartyRelationshipTypeId("GROUP_ROLLUP");
	       if (relationshipType.isPresent()) {
	    	   
	    	   // Ensure party_role entry exists for 'HOSPITAL'
	           Optional<RoleType> partyRoleFrom =roleTypeRepository.findByRoleTypeId(AppConstants.OWNER_ROLE);
	           if (partyRoleFrom.isPresent()) {
	               PartyRole newPartyRoleFrom = new PartyRole();
	               newPartyRoleFrom.setPartyId(request.getPartyId());
	               newPartyRoleFrom.setRoleTypeId(partyRoleFrom.get().getRoleTypeId());
	               partyRoleRepository.save(newPartyRoleFrom);
	               
	            // Create the party relationship
		           PartyRelationship partyRelationship = new PartyRelationship();
		           partyRelationship.setPartyIdFrom(request.getPartyId());
		           partyRelationship.setPartyIdTo(request.getPartyId());
		           partyRelationship.setRoleTypeIdFrom(partyRoleFrom.get().getRoleTypeId());
		           partyRelationship.setRoleTypeIdTo(partyRoleFrom.get().getRoleTypeId());
		           partyRelationship.setFromDate(Utils.getSQLTimestamp());
		           partyRelationship.setRelationshipType(relationshipType.get());
		           // Save the relationship
		           partyRelationshipRepository.save(partyRelationship);
	           }
	       }

	       //save date format in user setting table
	       UserSettingIdCK userSettingIdCK = new UserSettingIdCK();
	       userSettingIdCK.setUserLoginId(request.getUserLoginId());
	       userSettingIdCK.setSettingTypeId("date-format");
	       UserSetting userSetting = new UserSetting();
	       userSetting.setId(userSettingIdCK);
	       userSetting.setValue1(AppConstants.DATE_FORMAT);
	       userSetting.setPartyId(request.getPartyId());
	       userSettingRepository.save(userSetting);
	       
	       //user qualification entry added here.
	       PartyQual partyQual = new PartyQual();
	       partyQual.setPartyId(request.getPartyId());
	       partyQual.setPartyQualTypeId("DEGREE");
	       partyQual.setFromDate(Utils.getSQLTimestamp());
	       partyQualRepository.save(partyQual);
	       
	       //save Doctor table entry
	       Doctor doctor = new Doctor();
	       doctor.setPartyId(request.getPartyId());
	       doctorRepository.save(doctor);
	       //account creation email 
	       //new user entry notification sent to supporting team
	       String applicationId = commonService.getNextSequenceValue("feedbackId");
	       MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
	       mailDetailsDTO.setApplicationId(applicationId);
	       mailDetailsDTO.setPartyIdFrom(request.getPartyId());
	       mailDetailsDTO.setPartyIdTo(request.getPartyId());
	       mailDetailsDTO.setDoctorName(request.getFirstName()+" "+request.getLastName());
	       mailDetailsDTO.setToEmail(request.getUserLoginId());
	       generateTemplateService.sendCreateHospitalMailAsync(mailDetailsDTO);
	       
	       //log for signUp Process
	       
	       HealthAccountTrack healthAccTrack = new HealthAccountTrack();
	       String trackId = commonService.getNextSequenceValue("trackId");
	       String userAgent = !Utils.isEmpty(httpRequest.getHeader("User-Agent")) ? httpRequest.getHeader("User-Agent").toString() : "";
	       String host = !Utils.isEmpty(httpRequest.getHeader("Host")) ? httpRequest.getHeader("Host").toString() : "";
	       healthAccTrack.setTrackId(trackId);
	       healthAccTrack.setHost(host);
	       healthAccTrack.setUserAgent(userAgent);
	       healthAccTrack.setPartyId(request.getPartyId());
	       healthAccTrack.setCity(request.getCity());
	       if (request.getGeoLocation() != null) {
	    	    healthAccTrack.setCountry(request.getGeoLocation().getCountry_name());
	    	    ObjectMapper mapper = new ObjectMapper();
	    	    String geoJson = mapper.writeValueAsString(request.getGeoLocation());
	    	    healthAccTrack.setGeoLocation(geoJson);	    	   
	    	    if (request.getGeoLocation().getTime_zone() != null) {
	    	        healthAccTrack.setTimezone(request.getGeoLocation().getTime_zone().getId());
	    	    }
	    	}
	       healthAccTrack.setTermsAccepted(true);
	       healthAccTrack.setTermsLink(request.getTermsLink());
	       healthAccTrack.setTermsVersion(request.getTermsVersion());
	       healthAccTrack.setCreatedStamp(Utils.getCurrentLocalDateTime());
	       healthAccTrack.setCreatedTxStamp(Utils.getCurrentLocalDateTime());
	       healthAccTrack.setLastUpdatedStamp(Utils.getCurrentLocalDateTime());
	       healthAccTrack.setLastUpdatedTxStamp(Utils.getCurrentLocalDateTime());
	       healthAccountTrackRepository.save(healthAccTrack);
	       
	       HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
	   	   auditDTO.setParentId(request.getPartyId());
	   	   auditDTO.setPartyIdFrom(request.getPartyId());
	   	   auditDTO.setPartyIdTo(request.getPartyId());
	   	   auditDTO.setRoleTypeIdFrom(AppConstants.OWNER_ROLE);
	   	   auditDTO.setRoleTypeIdTo(AppConstants.OWNER_ROLE);
	   	   auditDTO.setDescription(request.getFirstName()+" "+request.getLastName()+" ("+request.getPartyId()+" )"+" has Signed Up Email :"+request.getUserLoginId());
   	       healthCareAuditService.logSignUp(auditDTO);
	      
	       // Return success response with applicationId ,partyId and userLoginId
	       SignupResponseDTO signupResponse =SignupResponseDTO.builder().applicationId(applicationId).userLoginId(request.getUserLoginId()).build();
	       return ResponseDTO.gsonResponse(ResponseDTO.created(signupResponse, ResponseMessage.SAVE_SUCCESS)); 
	    }

    	
	@Transactional
	public ResponseEntity<Object> signIn(SignInDTO request) {
	    String loginId = request.getUserLoginId().replace("-", "");
	    if(Utils.isEmpty(request.getUserLoginId()) || Utils.isEmpty(request.getPassword()) ) {
	        return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.BAD_CLIENT_REQUEST));
	    }
	    
	    Optional<UserLogin> userLogin = resolveUserLogin(loginId, request.getUserLoginId());
	    AtomicReference<List<String>> privileges = new AtomicReference<>(null);

	    if (userLogin.isEmpty()) {
	        return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.USER_NOT_FOUND));
	    }

	    UserLogin login = userLogin.get();
	    
//	    if (!"1".equals(login.getIsSystem()))
//	    	return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.OLD_USER_LOGIN));	 

	    if (login == null || login.getCurrentPassword() == null || Utils.isEmpty(login.getCurrentPassword())) {
	        return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.PASSWORD_NOT_SET));
	    }

	    if (!request.getPassword().equals(login.getCurrentPassword())) {
	        return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.INCORRECT_PASSWORD));
	    }

	    // Reset force-logout flag on fresh login (set by admin "Close All Active Sessions")
	    if ("Y".equalsIgnoreCase(login.getHasLoggedOut())) {
	        login.setHasLoggedOut("N");
	    }

	    String partyId = login.getPartyId();

	    String partyRole = partyRoleRepository.findRoleByPartyId(partyId);
	    String partyRoleAdjusted = partyRoleRepository.findRoleByPartyIdAdjustedRole(partyId);

	    boolean isHospitalRole = "HOSPITAL".equalsIgnoreCase(partyRole) || "HOSPITAL-OWNER".equalsIgnoreCase(partyRole)
	        || "HOSPITAL".equalsIgnoreCase(partyRoleAdjusted) || "HOSPITAL-OWNER".equalsIgnoreCase(partyRoleAdjusted);

	    boolean termsAndPolicy = !isHospitalRole || healthAccountTrackRepository
	        .findFirstByPartyIdOrderByCreatedStampDesc(partyId)
	        .map(track -> !Utils.isEmpty(track.getTermsVersion()) && !Utils.isEmpty(track.getTermsLink()))
	        .orElse(false);
	    
	    //partyRole = "HOSPITAL".equalsIgnoreCase(partyRole) ? "HOSPITAL-OWNER" : partyRole;
	  
	    
	    String userLoginId = Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(partyRoleAdjusted) 
	        ? auxiliaryUserLoginRepo.findUserLoginIdByPartyId(partyId) : login.getUserLoginId();

	    String accountStatus = userValidationService.getAccountStatusId(partyId);
	    if (Utils.isEmpty(accountStatus)) {
	        return ResponseDTO.gsonResponse(ResponseDTO.error(ResponseMessage.CONTACT_ADMIN));
	    }

	    if (!"PARTY_ACTIVATED".equals(accountStatus)) {
	        return ResponseDTO.gsonResponse(ResponseDTO.error(userValidationService.handleAccountStatus(accountStatus)));
	    }

	    String parentId = commonService.getParentIdByPartyId(partyId);
	    String grandParentId = partyRole.equals(AppConstants.PATIENT_ROLE)
	        ? commonService.getParentIdByPartyId(parentId)
	        : parentId;

	    String subscriptionPartyId = partyRole.equals(AppConstants.PATIENT_ROLE) ? grandParentId : parentId;
	    
	    Object[] subData = getSubscriptionData(subscriptionPartyId);

	    String subscriptionStatus = !Utils.isEmpty(subData) ? (String) subData[0] : null;
	    String subscriptionCycleEnd = !Utils.isEmpty(subData) ? Utils.convertToDateFormat(Long.parseLong(subData[1].toString())) : null;
	    String subscriptionPlan = commonService.getPlanByPartyId(subscriptionPartyId);
	    
	    String countryCode = featurePriceRepository.findByPartyCountryCode(grandParentId);
	    
	    
	   if(!Utils.isEmpty(subData) && Utils.currentTimeNow() > Long.parseLong(subData[1].toString()) ) {
	    subscriptionStatus=subscriptionservice.checkStripeSubscriptionStatus(subscriptionPartyId);
	    }
	    
		if ("canceled".equals(subscriptionStatus) && !AppConstants.OWNER_ROLES.contains(partyRole.trim())) {
			throw new GlobalException(ResponseMessage.CONTACT_ADMIN);
		}

		String gracePeriodEndDate = null;
		if ("past_due".equals(subscriptionStatus)) {
			long cycleEnd = Long.parseLong(subData[1].toString());
			long gracePeriodEndTs = cycleEnd + (7L * 24 * 60 * 60);
			if (Utils.currentTimeNow() <= gracePeriodEndTs) {
				subscriptionStatus = "grace_period";
				gracePeriodEndDate = Utils.convertToDateFormat(gracePeriodEndTs);
				subscriptionCycleEnd = gracePeriodEndDate;
			} else {
				if (AppConstants.OWNER_ROLES.contains(partyRole.trim())) {
					throw new GlobalException(ResponseMessage.UPGRADE_PLAN);
				} else {
					throw new GlobalException(ResponseMessage.PLAN_ENDED);
				}
			}
		}
	    
		String adjustedRole = "HOSPITAL".equalsIgnoreCase(partyRoleAdjusted) ? "HOSPITAL_OWNER" : partyRoleAdjusted;
		String adjustedPartyRole = "HOSPITAL".equalsIgnoreCase(partyRoleAdjusted) ? "HOSPITAL-OWNER" : partyRoleAdjusted;
		
		String adjustRole = partyRoleRepository.findRoleByPartyIdAdjustedRole(partyId);

		String userPlan = Utils.formatSubscriptionPlan(subscriptionPlan);
		commonService.getAllPrivileges(userPlan, adjustedRole.replace("-", "_"), privileges);	   
	    
	    Map<String, String> userSettingsMap = null;
	    if(Set.of(AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(partyRole.trim())) {
	    	userSettingsMap = userSettingRepository.findByUserLoginId(userLoginId).stream()
	    		    .collect(Collectors.toMap(
	    		        UserSettingDTO::getSettingTypeId, 
	    		        UserSettingDTO::getValue1,
	    		        (existing, newValue) -> existing 
	    		    ));
	    } else {		  
		    userSettingsMap = userSettingRepository.findByPartyId(partyId).stream()
		    	    .collect(Collectors.toMap(
		    	        UserSettingDTO::getSettingTypeId, 
		    	        UserSettingDTO::getValue1,
		    	        (existing, newValue) -> existing
		    	    ));
	    }

	    List<Object[]> personNameList = personRepository.findPersonNameByPartyId(partyId);
	    String firstName = personNameList.get(0)[0].toString();
	    String lastName = personNameList.get(0)[1].toString();

	    // Create token using ONLY userLoginId
	    TokenRequestDto tokenRequest = TokenRequestDto.builder()
	            .userLoginId(userLoginId)
	            .platform("web") // optional
	            .build();

	    JwtTokenDto jwtTokensObj = jwtService.generateTokens(tokenRequest);
	    
	    if(Utils.isEmpty(login.getExternalAuthId())) {
	    	login.setExternalAuthId("NEW_EHR");
		    userLoginRepository.save(login);
	    }
	    
	    LoginTracker loginTracker = new LoginTracker();
	    loginTracker.setPartyIdFrom(parentId);
	    loginTracker.setPartyIdTo(partyId);
	    loginTracker.setLoginDateTime(Utils.getSQLTimestamp());
	    loginTrackerRepository.save(loginTracker);
	    
	    //date format
	    if(Utils.isEmpty(userSettingsMap.get("date-format"))) {
	    	userSettingsMap.put("date-format", AppConstants.DATE_FORMAT);
	    }
	    
	    // Cache user session
	    UserCacheData cacheData = new UserCacheData();
	    cacheData.setUserLoginId(userLoginId);
	    cacheData.setPartyId(partyId);
	    cacheData.setParentId(parentId);
	    cacheData.setFirstName(firstName);
	    cacheData.setLastName(lastName);
	    cacheData.setRole(partyRole);
	    cacheData.setAdjustedRole(adjustedRole.equalsIgnoreCase("HOSPITAL_OWNER") 
	    		? AppConstants.OWNER_ROLE : adjustRole);
	    cacheData.setPlan(subscriptionPlan);
	    cacheData.setAccountStatus(accountStatus);
	    cacheData.setSubscriptionStatus(subscriptionStatus);
	    cacheData.setGrandParentId(grandParentId);
	    cacheData.setDateFormat(userSettingsMap.get("date-format"));
	    cacheData.setTimeZone(request.getTimeZone());
	    cacheData.setIp(request.getIp());
	    cacheData.setGeoLocation(request.getGeoLocation());
	  //user login visit update
        String visitId = healthCareVisitService.saveOrUpdateVisit(null,partyId,userLoginId,partyRole);
        cacheData.setUserVisitId(visitId);

	    userCacheService.cacheUserData(userLoginId, cacheData);

	    String isLogo;
	    if (Set.of(AppConstants.DOCTOR_ROLE, AppConstants.USER_ROLE).contains(adjustedPartyRole)) {
	        isLogo = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, AppConstants.BRAND_ENABLE);
	        if (Utils.isEmpty(isLogo)) {
	            isLogo = userSettingRepository.findByPartyIdAndSettingTypeId(parentId, AppConstants.BRAND_ENABLE);
	        }
	    } else {
	        isLogo = userSettingRepository.findByPartyIdAndSettingTypeId(parentId, AppConstants.BRAND_ENABLE);
	    }
	    
	    SignInResponseDTO signupResponse = SignInResponseDTO.builder()
	            .userLoginId(userLoginId)
	            .partyIdFrom(parentId)
	            .partyIdTo(partyId)
	            .firstName(firstName)
	            .lastName(lastName)
	            .accountStatus(accountStatus)
	            .role(adjustedPartyRole)
	            .plan(subscriptionPlan)
	            .subscriptionStatus(subscriptionStatus)
	            .subscriptionExpiryDate(subscriptionCycleEnd)
	            .gracePeriodEndDate(gracePeriodEndDate)
	            .userSettings(userSettingsMap)
	            .isBrandLogoEnabled(Utils.isEmpty(isLogo) ? "false" : isLogo)
	            .token(JsonParser.parseString(gson.toJson(jwtTokensObj)))
	            .privileges(privileges.get())
	            .countryCode(countryCode)
	            .termsAndPolicy(termsAndPolicy)
	            .build();
	    
	    //audit login for signIn process
	    HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
	    auditDTO.setParentId(grandParentId);
	    auditDTO.setPartyIdFrom(parentId);
	    auditDTO.setPartyIdTo(partyId);
	    auditDTO.setRoleTypeIdFrom(partyRoleRepository.findRoleByPartyId(parentId));
	    auditDTO.setRoleTypeIdTo(partyRole);
	    healthCareAuditService.logSignIn(auditDTO);
	    return ResponseDTO.gsonResponse(ResponseDTO.success(signupResponse, ResponseMessage.SAVE_SUCCESS));
	}

	private Optional<UserLogin> resolveUserLogin(String loginId, String originalLoginId) {
	    if (Utils.isNumeric(loginId)) {
	        return userValidationService.validateUserLoginPartyId(loginId);
	    }

	    List<String> result = auxiliaryUserLoginRepo.findListPartyIdByUserLoginId(loginId);
	    String auxiliaryPartyId = result.isEmpty() ? null : result.get(0);
	    if (Utils.isEmpty(auxiliaryPartyId)) {
	        return userValidationService.validateUserLoginId(originalLoginId);
	    }

	    return userValidationService.validateUserLoginPartyId(auxiliaryPartyId);
	}
	
	private Object[] getSubscriptionData(String subscriptionPartyId) {
	    return partySubscriptionPlanRepository
	        .findSubStatusAndCycleEndByPartyId(subscriptionPartyId)
	        .stream().findFirst().orElse(null);
	}
	
	public ResponseEntity<Object> signOut() {
		//user logout visit update
		HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
		auditDTO.setParentId(CurrentUserUtils.getGrandParentId());
	    auditDTO.setPartyIdFrom(CurrentUserUtils.getParentId());
	    auditDTO.setPartyIdTo(CurrentUserUtils.getPartyId());
	    auditDTO.setRoleTypeIdFrom(partyRoleRepository.findRoleByPartyId(CurrentUserUtils.getPartyId()));
	    auditDTO.setRoleTypeIdTo(CurrentUserUtils.getRole());
		healthCareAuditService.logSignOut(auditDTO);
		
        healthCareVisitService.saveOrUpdateVisit(CurrentUserUtils.getUserVisitId(),CurrentUserUtils.getPartyId(),CurrentUserUtils.getUserLoginId(),CurrentUserUtils.getRole());
	    userCacheService.evictUserData(CurrentUserUtils.getUserLoginId());
	    return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.LOG_OUT));
	}

	@Transactional
	public ResponseEntity<Object> updateTerms(HttpServletRequest httpRequest, TermsUpdateDTO request) throws JsonProcessingException {
	    String partyId = CurrentUserUtils.getPartyId();

	    Optional<HealthAccountTrack> existing = healthAccountTrackRepository.findFirstByPartyIdOrderByCreatedStampDesc(partyId);

	    HealthAccountTrack track;
	    if (existing.isPresent()) {
	        track = existing.get();
	    } else {
	        track = new HealthAccountTrack();
	        String trackId = commonService.getNextSequenceValue("trackId");
	        String userAgent = !Utils.isEmpty(httpRequest.getHeader("User-Agent")) ? httpRequest.getHeader("User-Agent").toString() : "";
	        String host = !Utils.isEmpty(httpRequest.getHeader("Host")) ? httpRequest.getHeader("Host").toString() : "";
	        track.setTrackId(trackId);
	        track.setHost(host);
	        track.setUserAgent(userAgent);
	        track.setPartyId(partyId);
	        track.setCity(request.getCity());
	        track.setZipcode(request.getPostalcode());
	        if (request.getGeoLocation() != null) {
	            track.setCountry(request.getGeoLocation().getCountry_name());
	            ObjectMapper mapper = new ObjectMapper();
	            String geoJson = mapper.writeValueAsString(request.getGeoLocation());
	            track.setGeoLocation(geoJson);
	            if (request.getGeoLocation().getTime_zone() != null) {
	                track.setTimezone(request.getGeoLocation().getTime_zone().getId());
	            }
	        }
	        track.setCreatedStamp(Utils.getCurrentLocalDateTime());
	        track.setCreatedTxStamp(Utils.getCurrentLocalDateTime());
	    }

	    track.setTermsVersion(request.getTermsVersion());
	    track.setTermsLink(request.getTermsLink());
	    track.setTermsAccepted(true);
	    track.setLastUpdatedStamp(Utils.getCurrentLocalDateTime());
	    track.setLastUpdatedTxStamp(Utils.getCurrentLocalDateTime());

	    healthAccountTrackRepository.save(track);
	    return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.SAVE_SUCCESS));
	}

	@Transactional
	public ResponseEntity<Object> signUpOtpSend(HttpServletRequest httpRequest, OtpDTO otp) throws JsonProcessingException {
	    // Check if IP is blocked
	    if (ipRequestTrackerService.verifyBlockedIpAddress(httpRequest)) {
	        throw new GlobalException(ResponseMessage.IP_BLOCKED);
	    }

	    // Check if IP exceeded the OTP request rate limit
	    if (ipRequestTrackerService.isBlocked(httpRequest, otp)) {
	        throw new GlobalException(ResponseMessage.TOO_MANY_REQUESTS);
	    }
	    
	    if(Utils.isEmpty(otp.getUserLoginId()) || Utils.isEmpty(otp.getMobileNumber()) || Utils.isEmpty(otp.getCountryCode())) {
	    	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
	    }
	    Optional <UserLogin> existingUser = userLoginRepository.findActiveUserByUserLoginIdAndMobileAndCode(otp.getMobileNumber(), otp.getCountryCode(), otp.getUserLoginId());
	    
	    if(existingUser.isEmpty()) {
    		Optional <UserLogin> existingUserLogin = userValidationService.validateUserLoginId(otp.getUserLoginId());
    		if (existingUserLogin.isPresent()) {
    			throw new GlobalException(ResponseMessage.USER_ALREADY_EXISTS);
    		}
	    	
    		Optional <UserLogin> existingMobile = userLoginRepository.findActiveUserByMobileNumberAndCountryCode(otp.getMobileNumber(), otp.getCountryCode());
    		if (existingMobile.isPresent()) {
    			throw new GlobalException(ResponseMessage.MOBILE_NUMBER_EXISTS);
    		}
	    }

	    LocalDateTime now = LocalDateTime.now();
	    UserLogin userLogin = userLoginRepository.findByOnlyUserLoginId(otp.getUserLoginId());

	    if (userLogin == null) {
	        String mobileNumber = Utils.removeSpecialCharactersFromPhoneNumber(otp.getMobileNumber(), otp.getMobileCountryCode());
		    String continentCode = geoService.getCountryCodeFromCountry(otp.getMobileCountryCode());
		    
	        // Create new Party
	        Party party = new Party();
	        List<PartyType> partyType = partyTypeRepository.findAllByParentType_PartyTypeId("PARTY_GROUP");
	        party.setPartyId(commonService.getNextSequenceValue("partyId"));
	        party.setPartyType(partyType.get(0).getParentType());
	        party.setCreatedDate(Utils.getSQLTimestamp());
	        partyRepository.save(party);

	        // Create new UserLogin
	        userLogin = new UserLogin();
	        userLogin.setUserLoginId(otp.getUserLoginId());
	        userLogin.setParty(party);
	        userLogin.setCountryCode(otp.getCountryCode());
	        userLogin.setPrimaryPhone(mobileNumber);
	        userLogin.setMobileNumber(otp.getMobileNumber());
	        userLogin.setMobileCountryCode(continentCode);
	    } else {
	        // Existing OTP validation
	        if (!Utils.isEmpty(userLogin.getOtpVerified()) && "Y".equalsIgnoreCase(userLogin.getOtpVerified())) {
	            throw new GlobalException(ResponseMessage.OTP_ALREADY_VERIFIED);
	        }
	    }

	    // Reset daily count if new day
	    if (Utils.isEmpty(userLogin.getOtpCreatedAt()) ||
	        !userLogin.getOtpCreatedAt().toLocalDate().isEqual(now.toLocalDate())) {
	        userLogin.setDailySmsAttemptCount(0);
	    }

	    // Check daily OTP limit (e.g., 3 OTPs per day)
	    int dailyAttempts = Utils.isEmpty(userLogin.getDailySmsAttemptCount()) ? 0 : userLogin.getDailySmsAttemptCount();
	    if (dailyAttempts >= 3) {
	        throw new GlobalException(ResponseMessage.OTP_DAILY_LIMIT_REACHED);
	    }

	    // Check total OTP limit (e.g., 10 total)
	    int totalAttempts = Utils.isEmpty(userLogin.getTotalSmsAttemptCount()) ? 0 : userLogin.getTotalSmsAttemptCount();
	    if (totalAttempts >= 10) {
	        throw new GlobalException(ResponseMessage.OTP_TOTAL_LIMIT_REACHED);
	    }

	    // Generate and set OTP
	    String otpCode = String.format("%06d", new SecureRandom().nextInt(999999));

	    userLogin.setOtpCode(otpCode);
	    userLogin.setOtpCreatedAt(now);
	    userLogin.setOtpExpiresAt(now.plusMinutes(10));
	    userLogin.setOtpVerified("N");
	    userLogin.setDailySmsAttemptCount(dailyAttempts == 0 ? 1 : dailyAttempts + 1);
	    userLogin.setTotalSmsAttemptCount(totalAttempts == 0 ? 1 : totalAttempts + 1);

	    userLoginRepository.save(userLogin);
	    
	    smsTemplateGeneratorService.signUp(userLogin.getMobileCountryCode(), userLogin.getPrimaryPhone(), otpCode, userLogin.getPartyId());
	    
//	    return ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("partyId", userLogin.getPartyId(), "OTP", otpCode), ResponseMessage.OTP_SENT_SUCCESS));
	    return ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("partyId", userLogin.getPartyId()), ResponseMessage.OTP_SENT_SUCCESS));
	}

	@Transactional
	public ResponseEntity<Object> resendSignUpOtp(OtpDTO otp) {
	    UserLogin userLogin = userLoginRepository.findByOnlyUserLoginId(otp.getUserLoginId());
	    if (userLogin == null) {
	        throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
	    }

	    // Check if already verified
	    if (!Utils.isEmpty(userLogin.getOtpVerified()) && "Y".equalsIgnoreCase(userLogin.getOtpVerified())) {
	        throw new GlobalException(ResponseMessage.OTP_ALREADY_VERIFIED);
	    }

	    // Check if OTP is still valid
	    LocalDateTime now = LocalDateTime.now();
	    
	    // Check daily OTP limit (e.g., 3 OTPs per day)
	    int dailyAttempts = Utils.isEmpty(userLogin.getDailySmsAttemptCount()) ? 0 : userLogin.getDailySmsAttemptCount();
	    if (dailyAttempts >= 3) {
	        throw new GlobalException(ResponseMessage.OTP_DAILY_LIMIT_REACHED);
	    }

	    // Check total OTP limit (e.g., 10 total)
	    int totalAttempts = Utils.isEmpty(userLogin.getTotalSmsAttemptCount()) ? 0 : userLogin.getTotalSmsAttemptCount();
	    if (totalAttempts >= 10) {
	        throw new GlobalException(ResponseMessage.OTP_TOTAL_LIMIT_REACHED);
	    }

	    // Generate new OTP
	    String otpCode = String.format("%06d", new SecureRandom().nextInt(999999));
	    userLogin.setOtpCode(otpCode);
	    userLogin.setOtpCreatedAt(now);
	    userLogin.setOtpExpiresAt(now.plusMinutes(10));
	    userLogin.setDailySmsAttemptCount(dailyAttempts == 0 ? 1 : dailyAttempts + 1);
	    userLogin.setTotalSmsAttemptCount(totalAttempts == 0 ? 1 : totalAttempts + 1);

	    userLoginRepository.save(userLogin);
	    
	    smsTemplateGeneratorService.signUp(userLogin.getMobileCountryCode(), userLogin.getPrimaryPhone(), otpCode, userLogin.getPartyId());

//	    return ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("partyId", userLogin.getPartyId(), "OTP", otpCode), ResponseMessage.OTP_RESENT_SUCCESS));
	    return ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("partyId", userLogin.getPartyId()), ResponseMessage.OTP_RESENT_SUCCESS));
	}
	
	@Transactional
	public ResponseEntity<Object> signUpOtpVerify(OtpDTO otp) {
	    UserLogin userLogin = userLoginRepository.findByOnlyUserLoginId(otp.getUserLoginId());
	    if (userLogin == null) {
	        throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
	    }

	    LocalDateTime now = LocalDateTime.now();

	    if (bypassRegistration) {
	        // DEV BYPASS: no SMS provider available, accept any OTP.
	        log.warn("DEV BYPASS: skipping OTP validation for {}", otp.getUserLoginId());
	    } else {
	        // Validate OTP
	        if (Utils.isEmpty(userLogin.getOtpCode()) || !userLogin.getOtpCode().equals(otp.getOtp())) {
	            throw new GlobalException(ResponseMessage.OTP_INVALID);
	        }

	        // Check expiration
	        if (Utils.isEmpty(userLogin.getOtpExpiresAt()) || userLogin.getOtpExpiresAt().isBefore(now)) {
	            throw new GlobalException(ResponseMessage.OTP_EXPIRED);
	        }
	    }

	    // Mark as verified
	    userLogin.setOtpVerified("Y");
	    userLogin.setOtpCode(null);
	    userLogin.setOtpExpiresAt(null);
	    userLoginRepository.save(userLogin);

	    return ResponseDTO.gsonResponse(
	        ResponseDTO.success(Map.of("partyId", userLogin.getPartyId()), ResponseMessage.OTP_VERIFIED_SUCCESS)
	    );
	}
}