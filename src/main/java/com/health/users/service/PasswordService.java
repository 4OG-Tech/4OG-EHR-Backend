package com.health.users.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.auth.dto.PasswordDTO;
import com.health.auth.dto.PasswordResult;
import com.health.common.dto.HealthCareAuditDTO;
import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.MailDetailsDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.GenerateTemplateService;
import com.health.model.entity.AuxiliaryUserLogin;
import com.health.model.entity.Person;
import com.health.model.entity.StatusItem;
import com.health.model.entity.UserLogin;
import com.health.subscription.dto.CreateSubscriptionRequestDto;
import com.health.subscription.repository.PartySubscriptionPlanRepository;
import com.health.subscription.service.SubscriptionService;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PasswordService {
	
	private final SubscriptionService subscriptionService;
	private final UserValidationService userValidationService;
	private final GenerateTemplateService generateTemplateService;
	private final CommonService commonService;
	private final HealthCareAuditService healthCareAuditService;
	
	private final UserLoginRepository userLoginRepository;
	private final PersonRepository personRepository;
	private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepository;
	private final PartyRepository partyRepository;
	private final PartyRelationshipRepository partyRelationshipRepo;
	private final PartySubscriptionPlanRepository partySubscriptionPlanRepository;
	
	private static final String CREATE = "CREATE";
	private static final String COM_USER_CREATE = "COM_USER_CREATE";
	
	@Transactional
	public ResponseEntity<Object> setPassword(PasswordDTO request) {
	    String userLoginId = COM_USER_CREATE.equals(request.getPasswordType())
	            ? request.getPartyId()
	            : request.getUserLoginId();

	    Optional<UserLogin> userLoginOpt = userValidationService.validateUserLoginId(userLoginId);
	    if (userLoginOpt.isEmpty()) {
	        throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
	    }

	    UserLogin userLogin = userLoginOpt.get();
	    if ("true".equals(userLogin.getPasswordSetted())) {
	    	throw new GlobalException(ResponseMessage.PASSWORD_ALREADY_SET);
	    }

	    // Create subscription only for new accounts without an existing subscription
	    if (CREATE.equals(request.getPasswordType())) {
	        if (partySubscriptionPlanRepository.findByPartyId(userLogin.getPartyId()).isEmpty()) {
	            CreateSubscriptionRequestDto subscriptionRequest = new CreateSubscriptionRequestDto();
	            subscriptionRequest.setPartyId(userLogin.getPartyId());
	            subscriptionRequest.setUserLoginId(userLogin.getUserLoginId());
	            subscriptionService.createOrganizationSubscription(subscriptionRequest);
	        }
	    }

	    // Save new password
	    userLogin.setCurrentPassword(request.getPassword());
	    userLogin.setPasswordSetted("true");
	    if (request.getPasswordType().endsWith(CREATE)) {
	        userLogin.setPasswordExpiredTime(null);
	        String status = partyRepository.getPartyStatusById(userLogin.getPartyId());
	        if(!Utils.isEmpty(status) && (status.equals(AppConstants.PARTY_CANCELLED) || status.equals(AppConstants.PARTY_DISABLED))) {
	        	throw new GlobalException(ResponseMessage.INVALID_USER);
	        } else {
		        commonService.updatePartyStatus(userLogin.getPartyId(), AppConstants.PARTY_ACTIVATED);
	        }
	        if(COM_USER_CREATE.equals(request.getPasswordType())) {
		        auxiliaryUserLoginRepository.findByPartyId(userLogin.getPartyId()).ifPresent(auxi -> {
		        	if(auxi.getUserStatus().equalsIgnoreCase(AppConstants.AUXILIARY_ACCEPTED)) {
		        		throw new GlobalException(ResponseMessage.PASSWORD_ALREADY_SET);
		        	} else {
		        		List<String> partyIds = auxiliaryUserLoginRepository.findListPartyIdByUserLoginId(auxi.getUserLoginId());
		        		if(partyIds.size() > 1) {
			        		for (String partyId : partyIds) {
								if(!partyId.equals(auxi.getParty().getPartyId())) {
									handleOtherPartyLink(request, auxi, partyId);
								} else {
						        	activateAcceptUser(auxi);
								}
							}
		        		} else {
				        	activateAcceptUser(auxi);
		        		}
		        	}
		        });
	        }
	    }
	    userLoginRepository.save(userLogin);

	    // Send password update email if necessary
	    if (request.getPasswordType().endsWith(CREATE) || "RESET".equals(request.getPasswordType())) {
	        personRepository.findById(userLogin.getPartyId()).ifPresent(person -> {
	            MailDetailsDTO mailDetails = new MailDetailsDTO();
	            mailDetails.setPartyIdFrom(userLogin.getPartyId());
	            mailDetails.setDoctorName(person.getFirstName() + " " + person.getLastName());
	            mailDetails.setToEmail(request.getUserLoginId());
	            generateTemplateService.sendPasswordUpdatedMailAsync(mailDetails);
	        });
	    }
	    
	    //log for password Update 
	    HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
	   	auditDTO.setPartyIdTo(userLogin.getPartyId());
	   	if(request.getPasswordType().endsWith(CREATE)) {
	   		auditDTO.setAction("Create");
	   		auditDTO.setDescription("KDID : "+userLogin.getPartyId()+" Account Activated  Password Successfully Set");
	   	}
	   	else {
	   		auditDTO.setAction("Edit");
	   		List<Object[]> getDoctorName = personRepository.findPersonNameByPartyId(userLogin.getPartyId());
	   		auditDTO.setDescription(commonService.formatFullName(getDoctorName.get(0))  + " has edited the password " + "KDID("+userLogin.getPartyId()+")");
	   	}
	   	healthCareAuditService.logPassword(auditDTO);

	    PasswordResult passwordResult = PasswordResult.builder()
	            .partyId(userLogin.getPartyId())
	            .userLoginId(userLogin.getUserLoginId())
	            .build();
	    return ResponseDTO.gsonResponse(ResponseDTO.created(passwordResult, ResponseMessage.PASSWORD_SAVE_SUCCESS));
	}
	
	public ResponseEntity<Object> verifyEncryptedPassword(String encryptedUrl) {
	    try {
	        String decryptedData = Utils.decrypt(encryptedUrl);
	        Map<String, String> paramMap = Arrays.stream(decryptedData.split("&"))
	                .map(pair -> pair.split("=", 2))
	                .filter(keyValue -> keyValue.length == 2)
	                .collect(Collectors.toMap(keyValue -> keyValue[0], keyValue -> keyValue[1]));

	        String userLoginId = paramMap.getOrDefault("type", "").equals(COM_USER_CREATE)
	                ? paramMap.get("partyIdTo")
	                : paramMap.get("userLoginId");

	        if (Utils.isEmpty(userLoginId)) {
	            throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
	        }

	        Optional<UserLogin> userLogin = userLoginRepository.findByUserLoginId(userLoginId);
	        if (userLogin.isEmpty()) {
	            throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
	        }

	        UserLogin login = userLogin.get();
	        if ("true".equals(login.getPasswordSetted())) {
	            throw new GlobalException(ResponseMessage.PASSWORD_ALREADY_SET);
	        }

	        if (!paramMap.getOrDefault("type", "").endsWith(CREATE)) {
	            long currentTime = Utils.currentTimeNow();
	            long expiryTime = Long.parseLong(paramMap.getOrDefault("time", "0"));
	            if (expiryTime < currentTime) {
	                throw new GlobalException(ResponseMessage.INVALID_OR_EXPIRED_LINK);
	            }
	        }
	        
	        if(!Utils.isEmpty(paramMap.get("authData"))) {
				if(!paramMap.get("authData").contains(login.getExternalAuthId())) {
					throw new GlobalException(ResponseMessage.INVALID_OR_EXPIRED_LINK);
				}
			}

	        PasswordResult passwordResult = PasswordResult.builder()
	                .partyId(paramMap.get("partyIdFrom"))
	                .partyIdTo(paramMap.get("partyIdTo"))
	                .userLoginId(paramMap.get("userLoginId"))
	                .passwordType(paramMap.get("type"))
	                .build();

	        return ResponseDTO.gsonResponse(ResponseDTO.success(passwordResult, ResponseMessage.PASSWORD_VERIFICATION_SUCCESS));
	    }
	    catch (GlobalException ge) {
	         throw ge;
	    }
	    catch (Exception e) {
	        throw new GlobalException(ResponseMessage.CONTACT_ADMIN);
	    }
	}

	public ResponseEntity<Object> verifyEncriptedPassword(String encriptedURl) throws Exception {
		
		String decryptData = Utils.decrypt(encriptedURl);
		
		// Split the string by '&' to get key-value pairs
        String[] pairs = decryptData.split("&");

        // Store key-value pairs in a map for easy retrieval
        Map<String, String> paramMap = new HashMap<>();
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2); // Split by '='
            if (keyValue.length == 2) {
                paramMap.put(keyValue[0], keyValue[1]);
            }
        }
        
		Optional<UserLogin> userLogin =userLoginRepository.findByUserLoginId(paramMap.get("userLoginId"));
		//user validation
		if (userLogin.isEmpty()) {
			throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
        }
		//password set or not 
//		if(!Utils.isEmpty(userLogin.get().getCurrentPassword())) {
//			return ResponseDTO.gsonResponse(ResponseDTO.error(UICodes.PASSWORD_ALREADY_SET));
//		}
		
		if(Utils.isEmpty(userLogin.get().getPasswordSetted()) && userLogin.get().getPasswordSetted().equals("true")) {
			throw new GlobalException(ResponseMessage.PASSWORD_ALREADY_SET);
		}
		
		//ExpiryTime Validation
		if(!paramMap.get("type").contains(CREATE)) {
			Long currentTime = Utils.currentTimeNow();
			Long passwordExpiryTime = Long.parseLong(paramMap.get("time"));
			if(passwordExpiryTime < currentTime) {
				throw new GlobalException(ResponseMessage.INVALID_OR_EXPIRED_LINK);
			}
		}
		
		PasswordResult passwordResult =PasswordResult.builder()
		.partyId(paramMap.get("partyId"))
		.userLoginId(userLogin.get().getUserLoginId())
		.passwordType(paramMap.get("type"))
		.build();
		// Constructing response using builder
		return ResponseDTO.gsonResponse(ResponseDTO.success(passwordResult,ResponseMessage.PASSWORD_VERIFICATION_SUCCESS));
	}

	@Transactional
	public ResponseEntity<Object> forgotPassword(PasswordDTO request) {

	    // Validate UserLogin
	    Optional<UserLogin> userLogin = userValidationService.validateUserLoginId(request.getUserLoginId());
	    if (userLogin.isEmpty()) {
	        throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
	    }

	    // Validate Account Status
	    String accountStatus = userValidationService.getAccountStatusId(userLogin.get().getPartyId());
	    if (Utils.isEmpty(accountStatus)) {
	    	throw new GlobalException(ResponseMessage.CONTACT_ADMIN);
	    }

	    if (!AppConstants.PARTY_ACTIVATED.equals(accountStatus)) {
	    	ResponseMessage accountMessage = userValidationService.handleAccountStatus(accountStatus);
	    	return ResponseDTO.gsonResponse(ResponseDTO.error(accountMessage));
	    }
	    
	    //link time verification
	    if(!Utils.isEmpty(userLogin.get().getPasswordExpiredTime())) {
	    	Long currentTime = Utils.currentTimeNow();
	    	Long passwordExpiryTime = Long.parseLong(userLogin.get().getPasswordExpiredTime());
			if(!Utils.isEmpty(passwordExpiryTime) && passwordExpiryTime > currentTime && Utils.isEmpty(userLogin.get().getCurrentPassword())) {
				throw new GlobalException(ResponseMessage.PASSWORD_VERIFICATION_LINK);
			}
	    }
		
	    // Correct Party Handling
//	    Optional<Party> existingParty = partyRepository.findById(userLogin.get().getPartyId());
//	    if (existingParty.isPresent()) {
//	        Party party = existingParty.get();
//	        party.setStatus(null);  // Only if null status is intentional
//	        partyRepository.save(party);  // Ensures createdStamp remains intact
//	    }

	    int random4Digit = ThreadLocalRandom.current().nextInt(1000, 10000); // range: 1000 to 9999
	    // Correct UserLogin Handling
	    Optional<UserLogin> existingUserLogin = userLoginRepository.findById(userLogin.get().getUserLoginId());
	    if (existingUserLogin.isPresent()) {
	        UserLogin userLogin2 = existingUserLogin.get();
	        userLogin2.setCurrentPassword(null);
	        userLogin2.setPasswordSetted("false");
	        userLogin2.setExternalAuthId(String.valueOf(random4Digit));
	        userLoginRepository.save(userLogin2);
	    }

	    // Forget Password Email Handling
	    Optional<Person> person = personRepository.findById(userLogin.get().getPartyId());
	    if (person.isPresent()) {
	        MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
	        mailDetailsDTO.setPartyIdFrom(userLogin.get().getPartyId());
	        mailDetailsDTO.setDoctorName(person.get().getFirstName() + " " + person.get().getLastName());
	        mailDetailsDTO.setToEmail(request.getUserLoginId());
	        generateTemplateService.sendForgotPasswordMailAsync(mailDetailsDTO,random4Digit);
	    }

	    PasswordResult passwordResult = PasswordResult.builder().userLoginId(userLogin.get().getUserLoginId()).build();
	    // Return Successful Response
	    return ResponseDTO.gsonResponse(ResponseDTO.success(passwordResult,ResponseMessage.UPDATE_SUCCESS));
	}
	
	@Transactional
	public ResponseEntity<Object> changePassword(String currentPassword, String newPassword) {
		
	    if (Utils.isEmpty(currentPassword)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Current password cannot be empty");
	    }
	    if (Utils.isEmpty(newPassword)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"New password cannot be empty");
	    }
	    if (newPassword.equals(currentPassword)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"New password must be different from the current password");
	    }

	    Optional<UserLogin> optionalUserLogin = userLoginRepository.findByPartyId(CurrentUserUtils.getPartyId());

	    if (!optionalUserLogin.isPresent()) {
	        throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
	    }

	    UserLogin userLogin = optionalUserLogin.get();

	    // Assuming passwords are hashed using a PasswordEncoder (e.g., BCrypt)
	    if (!currentPassword.equals(userLogin.getCurrentPassword())){
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Current password is incorrect");
	    }

	    userLogin.setCurrentPassword(newPassword);
	    userLoginRepository.save(userLogin);
	    
	    HealthCareAuditDTO auditDTO = new HealthCareAuditDTO();
	    auditDTO.setType("Settings");
        auditDTO.setMasterType("Settings");
        auditDTO.setAction("Edit");
   		auditDTO.setDescription(CurrentUserUtils.getFullName()  + " has edited the password " + "KDID("+userLogin.getPartyId()+")");
        healthCareAuditService.auditLog(auditDTO);

	    return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
	}

	public ResponseEntity<Object> verifyAuxiliaryInvite(String encryptedUrl) {
		try {
			String decryptedData = Utils.decrypt(encryptedUrl);
	        Map<String, String> paramMap = Arrays.stream(decryptedData.split("&"))
	                .map(pair -> pair.split("=", 2))
	                .filter(keyValue -> keyValue.length == 2)
	                .collect(Collectors.toMap(keyValue -> keyValue[0], keyValue -> keyValue[1]));

	        String partyIdTo = paramMap.get("partyIdTo");
	        if (Utils.isEmpty(partyIdTo))
	            throw new GlobalException(ResponseMessage.USER_NOT_FOUND);

	        AuxiliaryUserLogin auxUser = auxiliaryUserLoginRepository.findByPartyId(partyIdTo)
	                .orElseThrow(() -> new GlobalException(ResponseMessage.USER_NOT_FOUND));

	        if (AppConstants.AUXILIARY_ACCEPTED.equalsIgnoreCase(auxUser.getUserStatus()))
	            return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.ALREADY_ACCEPT_AUXILIARY));

	        activatePartyStatus(auxUser.getParty().getPartyId());
	        auxUser.setUserStatus(AppConstants.AUXILIARY_ACCEPTED);
	        auxiliaryUserLoginRepository.save(auxUser);

	        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.ACCEPT_AUXILIARY));
		} catch (Exception e) {
			throw new GlobalException(ResponseMessage.CONTACT_ADMIN);
		}
	}
	
	private void activatePartyStatus(String partyId) {
	    partyRepository.findById(partyId).ifPresent(party -> {
	        StatusItem statusItem = new StatusItem();
	        statusItem.setStatusId(AppConstants.PARTY_ACTIVATED);
	        party.setStatus(statusItem);
	        partyRepository.save(party);
	    });
	}
	
	private void activateAcceptUser(AuxiliaryUserLogin auxi) {
	    auxi.setUserStatus(AppConstants.AUXILIARY_ACCEPTED);
	    auxiliaryUserLoginRepository.save(auxi);
	}
	
	private void handleOtherPartyLink(PasswordDTO request, AuxiliaryUserLogin auxi, String partyId) {
	    String status = auxiliaryUserLoginRepository
	        .findAuxiliaryUserStatusByUserLoginIdAndPartyId(auxi.getUserLoginId(), partyId);

	    if (!AppConstants.AUXILIARY_ACCEPTED.equalsIgnoreCase(status)) {
	        userLoginRepository.findByPartyId(partyId).ifPresent(party -> {
	            party.setCurrentPassword(request.getPassword());
	            party.setPasswordSetted("true");
	            party.setPasswordExpiredTime(null);
	            userLoginRepository.save(party);
	        });

	        Map<String, String> nameAndRole = new HashMap<>();
	        Utils.setNameAndRole(nameAndRole, personRepository.findNameAndRoleByPartyId(partyId));

	        commonService.sendAuxiliaryInviteMail(
	            partyRelationshipRepo.findParentIdByPartyId(partyId),
	            partyId,
	            request.getUserLoginId(),
	            nameAndRole.get("role"),
	            nameAndRole.get("name")
	        );
	    }
	}
}
