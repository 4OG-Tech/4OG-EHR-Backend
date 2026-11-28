package com.health.users.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.health.common.repository.PartyRepository;
import com.health.constants.ResponseMessage;
import com.health.model.entity.UserLogin;
import com.health.users.repository.UserLoginRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserValidationService {
	
	private final UserLoginRepository userLoginRepository;
	private final PartyRepository partyRepository;
	
	/**
     * Validates if the email already exists in the database.
     *
     * @param email User's email
     * @return ResponseEntity with an error message if exists, otherwise null
     */
    public Optional<UserLogin> validateUserLoginId(String userLoginId) {
    	return userLoginRepository.findByUserLoginId(userLoginId);
    }
    public Optional<UserLogin> validateUserLoginPartyId(String userLoginId) {
    	return userLoginRepository.findByPartyId(userLoginId);
    }

    /**
     * Validates if the mobile number already exists in the database.
     *
     * @param mobileNumber User's mobile number
     * @param countryCode  User's country code
     * @return ResponseEntity with an error message if exists, otherwise null
     */
    public Optional<UserLogin> validateMobileNumber(String mobileNumber, String countryCode) {
            return userLoginRepository.findByMobileNumberAndCountryCode(mobileNumber, countryCode);
    }
    
//    public Optional<UserLogin> passwordValidation(String userLoginId) {
//        return userLoginRepository.findByMobileNumberAndCountryCode(userLoginId);
//    }
    
    public boolean checkExistsByCurrentPassword(String partyId) {
        return userLoginRepository.existsByCurrentPassword(partyId);
    }
    
    //find the account status
    public String getAccountStatusId(String partyId) {
    	return partyRepository.getPartyStatusById(partyId);
    }
    
    public ResponseMessage handleAccountStatus(String accountStatus) {
        return switch (accountStatus) {
        case "PARTY_ACTIVATED" -> ResponseMessage.PARTY_ACTIVATED;
        case "PARTY_DISABLED" ->  ResponseMessage.PARTY_DISABLED;
        case "PARTY_CANCELLED" -> ResponseMessage.PARTY_CANCELLED;
        case "PARTY_PENDING" -> ResponseMessage.PARTY_PENDING;
        case "PARTY_ENABLED" -> ResponseMessage.PARTY_ENABLED;
        case "PARTY_BLOCKED" -> ResponseMessage.PARTY_BLOCKED;
        case "CRQ_ACCEPTED" -> ResponseMessage.CRQ_ACCEPTED;
        default -> ResponseMessage.ACCOUNT_UNKNOWN;
        };
    }


	

}
