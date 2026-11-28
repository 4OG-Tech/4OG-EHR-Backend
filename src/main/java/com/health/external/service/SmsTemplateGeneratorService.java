package com.health.external.service;

import org.springframework.stereotype.Service;

import com.health.constants.AppConstants;
import com.health.users.repository.PartyGroupRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SmsTemplateGeneratorService {
	
	private final SmsService smsService;
	
	private final PartyGroupRepository partyGroupRepository;
	
	public void patientCreate(String mobileCountryCode,String primaryPhone,String patientName,String patientPartyId) {
		
		String orgName = partyGroupRepository.findGroupNameByPartyId(CurrentUserUtils.getParentId());
		
		String message="Hi "+patientName+"(ID: "+Utils.formatPartyId(patientPartyId)+"), your patient"
				+" account in "+AppConstants.APP+" has been successfully created by "+orgName+".";
		
		smsService.sendSms(mobileCountryCode, primaryPhone, message, null);
	}
	
	public void appointmentConfirm(String mobileCountryCode ,String primaryPhone,String patientName,String doctorName,String dateAndTime) {
	    String message = "";
	    
	    if ("IND".equals(mobileCountryCode)) {
	    	message="Hi "+patientName+", your appointment with "+doctorName+" is scheduled on "+dateAndTime+"."+" For more info, visit "+AppConstants.APP_URL+".";
	    }else {
			message="Hi "+patientName+", your appointment with "+doctorName+" is scheduled on "+dateAndTime+"."+" Details: "+AppConstants.APP_URL+".";
	    }
	    smsService.sendSms(mobileCountryCode, primaryPhone, message, null);
	}
	
	public void appointmentCancel(String mobileCountryCode ,String primaryPhone,String patientName,String doctorName,String dateAndTime) {
	    
		String message = "";
	    if ("IND".equals(mobileCountryCode)) {
	    	message="Hi "+patientName+", your appointment on " +dateAndTime+". with "+doctorName+" is cancelled."+" For more info, visit "+AppConstants.APP_URL+".";
	    }else {
	    	message="Hi "+patientName+", your appointment on " +dateAndTime+". with "+doctorName+" is cancelled."+" Details: "+AppConstants.APP_URL+".";
	    }
	    
	    smsService.sendSms(mobileCountryCode, primaryPhone, message, null);
	}


	public void signUp(String mobileCountryCode ,String primaryPhone, String otp, String partyId) {
		String message = "";
	    if ("IND".equals(mobileCountryCode)) {	    	
	    	message = "Your verification code is " + otp + ". It's valid for 10 minutes. Please don't share this with anyone. For more info visit "+ AppConstants.APP_URL + ".";
	    } else {
	    	message = "Welcome to 75Health! To complete your signup, enter OTP " + otp + ". It's valid for 10 minutes. Please don't share it with anyone.";
	    }
	    smsService.sendSms(mobileCountryCode, primaryPhone, message, partyId);
	}
	
	public void importPatientRecord(String mobileCountryCode ,String primaryPhone, String otp, String partyId) {
		String message = "";
	    if ("IND".equals(mobileCountryCode)) {	    	
	    	message = "Please enter OTP " + otp + " to continue import. Do not share with anyone. For more info visit "+ AppConstants.APP_URL + ".";
	    } else {
	    	message = "Please enter OTP " + otp + " to continue import. Do not share with anyone.";
	    }
	    smsService.sendSms(mobileCountryCode, primaryPhone, message, partyId);
	}

}
