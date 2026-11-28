package com.health.external.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import com.health.external.dto.MailDetailsDTO;
import com.health.medicalrecord.dto.SendEmailLabDTO;
import com.health.medicalrecord.dto.SendEmailPharmacyDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class SendMailAsync {

	private final GenerateTemplateService generateTemplateService;
	
	@Async
    public void sendAuxiliaryInviteMailAsync(MailDetailsDTO mailDetailsDTO) {
        try {
        	generateTemplateService.auxiliaryInviteModel(mailDetailsDTO);
        } catch (Exception e) {
            log.error("Error sending auxiliary invite email asynchronously", e);
        }
    }
	
	@Async
    public void sendCreateUserMailAsync(MailDetailsDTO mailDetailsDTO) {
        try {
        	generateTemplateService.createUserModel(mailDetailsDTO);
        } catch (Exception e) {
            log.error("Error sending user account activation email asynchronously", e);
        }
    }
	
	@Async
    public void sendCreatePatientMailAsync(MailDetailsDTO mailDetailsDTO) {
        try {
        	generateTemplateService.createPatientModel(mailDetailsDTO);
        } catch (Exception e) {
            log.error("Error sending user account activation email asynchronously", e);
        }
    }

	public void sendReferDoctorMailAsync(MailDetailsDTO mailDetailsDTO) {
		try {
			generateTemplateService.referDoctorModel(mailDetailsDTO);
		} catch (Exception e) {
            log.error("Error sending doctor refer email asynchronously", e);
        }
	}
	public void sendReferPatientMailAsync(MailDetailsDTO mailDetailsDTO) {
		try {
			generateTemplateService.referPatientModel(mailDetailsDTO);
		} catch (Exception e) {
            log.error("Error sending Patient refer email asynchronously", e);
        }
	}
	
	public void sendEmailLabMailAsync(SendEmailLabDTO sendEmailLabDTO) {
		try {
			generateTemplateService.sendEmailLabModel(sendEmailLabDTO);
		} catch (Exception e) {
            log.error("Error sending lab email asynchronously", e);
        }
	}
	public void sendEmailLabPatientMailAsync(SendEmailLabDTO sendEmailLabDTO) {
		try {
			generateTemplateService.sendEmailLabToPatientModel(sendEmailLabDTO);
		} catch (Exception e) {
            log.error("Error sending lab email asynchronously", e);
        }
	}
	
	public void sendEmailPharmacyMailAsync(SendEmailPharmacyDTO sendEmailPharmacyDTO) {
        try {
            generateTemplateService.sendEmailPharmacyModel(sendEmailPharmacyDTO);
        } catch (Exception e) {
            log.error("Error sending lab email asynchronously", e);
        }
    }
    public void sendEmailPharmacyPatientMailAsync(SendEmailPharmacyDTO sendEmailPharmacyDTO) {
        try {
            generateTemplateService.sendEmailPharmacyToPatientModel(sendEmailPharmacyDTO);
        } catch (Exception e) {
            log.error("Error sending lab email asynchronously", e);
        }
    }
	
}
