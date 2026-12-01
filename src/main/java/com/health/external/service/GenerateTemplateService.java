package com.health.external.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartyRoleRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.MailDetailsDTO;
import com.health.medicalrecord.dto.SendEmailLabDTO;
import com.health.medicalrecord.dto.SendEmailPharmacyDTO;
import com.health.medicalrecord.repository.HealthCareDrugRepository;
import com.health.model.entity.UserLogin;
import com.health.users.repository.PartyGroupRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.util.Utils;
import com.health.common.repository.PartyImageDataResourceRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class GenerateTemplateService {
	
	private final MailService mailService;
	private final PartyImageDataResourceRepository partyImageDataResourceRepository;

	private final UserLoginRepository userLoginRepository;
	private final HealthCareDrugRepository healthCareDrugRepository;
	private final PartyGroupRepository partyGroupRepository;
    private final UserSettingRepository userSettingRepository;
	private final PartyRelationshipRepository partyRelationshipRepo;
	private final PartyRoleRepository partyRoleRepository;
		
	@Value("${linkExpiryTimeInMilliseconds}")
	private long linkExpiryTimeInMilliseconds;
	
	@Value("${spring.profiles.active}")
    private String activeProfile;

	/** DEV ONLY: skip registration emails (no mail provider). Default off. */
	@Value("${app.dev.bypass-registration:false}")
	private boolean bypassRegistration;

    private String BACKEND_BASE_URL;
    private String FRONTEND_BASE_URL;

    @PostConstruct
    public void initUrls() {
        if ("local".equalsIgnoreCase(activeProfile)) {
            BACKEND_BASE_URL = AppConstants.BACK_LOCAL_URL;
            FRONTEND_BASE_URL = AppConstants.WEB_SITE_LOCAL_URL;
        } else if ("staging".equalsIgnoreCase(activeProfile)) {
            BACKEND_BASE_URL = AppConstants.BACK_TEST_URL;
            FRONTEND_BASE_URL = AppConstants.WEB_SITE_TEST_URL;
        } else {
            BACKEND_BASE_URL = AppConstants.BACK_PROD_URL;
            FRONTEND_BASE_URL = AppConstants.WEB_SITE_PROD_URL;
        }
    }
    
	//account creation mail
	@Async
    public void sendCreateHospitalMailAsync(MailDetailsDTO mailDetailsDTO) {
        try {
        	createAccountModel(mailDetailsDTO); // Existing method logic
        } catch (Exception e) {
            log.error("Error sending hospital account creation email asynchronously", e);
        }
    }
	
	@Async("emailTaskExecutor")
	public boolean createAccountModel(MailDetailsDTO mailDetailsDTO) {
	    try {
	        Map<String, Object> model = new HashMap<>();
		    model.put("name", mailDetailsDTO.getDoctorName());
		    model.put("account", "create");
		    model.put("kpid", Utils.formatPartyId(mailDetailsDTO.getPartyIdTo()));
		    
		    String encryptedToken = Utils.encrypt("partyIdFrom=" + mailDetailsDTO.getPartyIdFrom() + "&partyIdTo=" + mailDetailsDTO.getPartyIdTo() +  "&type=CREATE&userLoginId=" + mailDetailsDTO.getToEmail()+"&time="+Utils.currentTimeNow()+linkExpiryTimeInMilliseconds);
		    String encodedToken = URLEncoder.encode(encryptedToken, StandardCharsets.UTF_8);
		    String activationUrl = FRONTEND_BASE_URL + "/#/passwordset?token=" + encodedToken;
		    
		    model.put("activation", activationUrl);
		    model.put("toEmail", mailDetailsDTO.getToEmail());
		    model.put("registeredImage", AppConstants.EMAIL_REGISTERED);
		    
		   //save Expired Time
		    saveExpiredEmail(mailDetailsDTO);
		    if (bypassRegistration) {
		        // DEV BYPASS: no mail provider; print the set-password link instead of emailing it.
		        log.warn("DEV BYPASS: account activation link for {} -> {}", mailDetailsDTO.getToEmail(), activationUrl);
		        return true;
		    }
		    // Common static assets
		    addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
		    if ("prod".equalsIgnoreCase(activeProfile)) {
		    	sendSupportSignupNotification(mailDetailsDTO);
		    }
	        // Process and send the email
	        return mailService.processAndSendEmail(mailDetailsDTO.getToEmail(),"["+"Application ID #"+mailDetailsDTO.getApplicationId()+"] "+"Account Created ",model,"Organization-Account-Creation.ftl", false);
	        
	    } catch (Exception e) {
	        log.error("Error processing email template", e);
	        return false;
	    }
	}
	
	
	public boolean sendSupportSignupNotification(MailDetailsDTO mailDetailsDTO) {
	    try {
	        Map<String, Object> model = new HashMap<>();
	        
	        // Put values required by the FTL
	        model.put("name", mailDetailsDTO.getDoctorName());  
	        model.put("toEmail", mailDetailsDTO.getToEmail());  
	        model.put("kpid", Utils.formatPartyId(mailDetailsDTO.getPartyIdTo())); 
	        model.put("signupDate", Utils.getCurrentTimestamp());
	        model.put("registeredImage", AppConstants.EMAIL_REGISTERED); 

	        // Add static assets (if needed)
	        addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());

	        // Process and send the email to SUPPORT
	        return mailService.processAndSendEmail(AppConstants.SUPPORT_EMAIL,"We have a new customer signup on [" + Utils.getCurrentTimestamp() + "]", 
	        	   model,"support-signup-notification.ftl",false);

	    } catch (Exception e) {
	        log.error("Error processing support signup notification email", e);
	        return false;
	    }
	}

	 
    @Async("emailTaskExecutor")
    public void appointmentConfimation(MailDetailsDTO mailDetailsDTO) {
        try {
            Map<String, Object> model = new HashMap<>();
            model.put("name", mailDetailsDTO.getPatientName());
            model.put("appointmentImage", AppConstants.APPOINTMENT_CONFIRMED);
            model.put("doctorName", mailDetailsDTO.getDoctorName());
            model.put("kpid", mailDetailsDTO.getPartyIdTo());
            model.put("appointmentDate", mailDetailsDTO.getAppointmentDate());
            model.put("appointmentTime", mailDetailsDTO.getApppintmentTime());
            model.put("locationLine1", mailDetailsDTO.getAddress1());
            model.put("locationLine2", mailDetailsDTO.getAddress2());
            model.put("locationLine3", mailDetailsDTO.getCity());
            model.put("toEmail", mailDetailsDTO.getToEmail());
            
            addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
            
            mailService.processAndSendEmail(
            		mailDetailsDTO.getToEmail(), "["+"Application ID #"+mailDetailsDTO.getApplicationId()+"] "+"Appointment Confirmed ", model, "Appointment-Confirmation.ftl", false);
        } catch (Exception e) {
            log.error("Error processing email template", e);
        }
    }
    
    @Async("emailTaskExecutor")
    public void appointmentRequestDoctor(MailDetailsDTO mailDetailsDTO) {
        try {
            Map<String, Object> model = new HashMap<>();
            
            model.put("appointmentImage", AppConstants.APPOINTMENT_REQUEST);

            model.put("kpid", mailDetailsDTO.getPartyIdTo());
            model.put("appointmentDate", mailDetailsDTO.getAppointmentDate());
            model.put("appointmentTime", mailDetailsDTO.getApppintmentTime());
            model.put("patientName", mailDetailsDTO.getPatientName());
            addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
            
            mailService.processAndSendEmail(mailDetailsDTO.getToEmail(), "["+"Patient Appointment requested ", model, "Appointment-Confirmation.ftl", false);
        } catch (Exception e) {
            log.error("Error processing email template", e);
        }
    }
    
    @Async("emailTaskExecutor")
    public void appointmentCancelled(MailDetailsDTO mailDetailsDTO) {
        try {
            Map<String, Object> model = new HashMap<>();
            model.put("name", mailDetailsDTO.getPatientName());            
            model.put("appointmentImage", AppConstants.APPOINTMENT_CANCELLED);
            model.put("doctorName", mailDetailsDTO.getDoctorName());
            model.put("kpid", mailDetailsDTO.getPartyIdTo());
            model.put("appointmentDate", mailDetailsDTO.getAppointmentDate());
            model.put("appointmentTime",mailDetailsDTO.getApppintmentTime());
            model.put("toEmail", mailDetailsDTO.getToEmail());
            
            addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
            
            mailService.processAndSendEmail(
            		mailDetailsDTO.getToEmail(), "["+"Application ID #"+mailDetailsDTO.getApplicationId()+"] "+"Appointment Cancelled ", model, "Appointment-Cancelled.ftl", false);
        } catch (Exception e) {
            log.error("Error processing email template", e);
        }
    }

	public void saveExpiredEmail(MailDetailsDTO mailDetailsDTO) {
		  Optional<UserLogin> existingUserLogin = userLoginRepository.findByUserLoginId(mailDetailsDTO.getToEmail());
        if (existingUserLogin.isPresent()) {
            UserLogin userLogin = existingUserLogin.get();
            userLogin.setPasswordExpiredTime(String.valueOf(Utils.currentTimeNow()+linkExpiryTimeInMilliseconds));
            userLogin.setPasswordSetted("false");
            userLoginRepository.save(userLogin);  // Update the existing record
        } 
	}
	
	//Reset email 
	@Async
    public void sendForgotPasswordMailAsync(MailDetailsDTO mailDetailsDTO,int random4Digit) {
        try {
        	prepareForgotPasswordEmailModel(mailDetailsDTO,random4Digit); // Existing method logic
        } catch (Exception e) {
            log.error("Error sending hospital account creation email asynchronously", e);
        }
    }
	
	@Async("emailTaskExecutor")
	private boolean prepareForgotPasswordEmailModel(MailDetailsDTO mailDetailsDTO,int random4Digit) {
		
		try {
			Map<String, Object> model = new HashMap<>();
		    model.put("name", mailDetailsDTO.getDoctorName());
		    model.put("account", "forgotPassword");
		    model.put("kpid", Utils.formatPartyId(mailDetailsDTO.getPartyIdFrom()));
	
		    // Encrypt and generate reset password URL
		    String encryptedToken = Utils.encrypt("partyIdFrom=" + mailDetailsDTO.getPartyIdFrom() + "&partyIdTo=" + mailDetailsDTO.getPartyIdTo() + "&type=RESET&userLoginId=" + mailDetailsDTO.getToEmail()+"&time="+Utils.currentTimeNow()+linkExpiryTimeInMilliseconds
		    		+"&authData="+random4Digit);
		    String encodedToken = URLEncoder.encode(encryptedToken, StandardCharsets.UTF_8);
		    String resetToken = FRONTEND_BASE_URL+ "/#/resetpassword?token=" + encodedToken;
	
		    model.put("activation", resetToken);
		    model.put("toEmail", mailDetailsDTO.getToEmail());
		    model.put("passwordRecovery", AppConstants.PASSWORD_RECOVERY);
	
		   //save Expired Time
		    saveExpiredEmail(mailDetailsDTO);
		    // Common static assets
		    addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
		    
		    // Process and send the email
	        return mailService.processAndSendEmail(mailDetailsDTO.getToEmail(),"Account Password Recovery",model,"forgot-password.ftl", false);
	        
		}
		catch (Exception e) {
	        log.error("Error processing email template", e);
	        return false;
	    }

	}
	
	//password Success Email 
	@Async
	public void sendPasswordUpdatedMailAsync(MailDetailsDTO mailDetailsDTO) {
	    try {
	        preparePasswordUpdatedEmailModel(mailDetailsDTO); // Updated method logic
	    } catch (Exception e) {
	        log.error("Error sending password updated email asynchronously", e);
	    }
	}

	@Async("emailTaskExecutor")
	private boolean preparePasswordUpdatedEmailModel(MailDetailsDTO mailDetailsDTO) {

	    try {
	        Map<String, Object> model = new HashMap<>();
	        model.put("name", mailDetailsDTO.getDoctorName());
	        model.put("account", "passwordUpdated");
	        model.put("kpid", Utils.formatPartyId(mailDetailsDTO.getPartyIdFrom()));
	        model.put("toEmail", mailDetailsDTO.getToEmail());
	        model.put("passwordImage", AppConstants.PASSWORD_UPDATE);

	        // Common static assets
	        addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());

	        // Process and send the email
	        return mailService.processAndSendEmail(mailDetailsDTO.getToEmail(),"Account Password Updated", model, "Password-updated.ftl", false);
	    } catch (Exception e) {
	        log.error("Error processing email template", e);
	        return false;
	    }
	}
	
//	User & patient mail scenarios starts
	
    @Async("emailTaskExecutor")
    public void createUserModel(MailDetailsDTO mailDetailsDTO) {
        try {
            Map<String, Object> model = createModel(mailDetailsDTO);
            mailService.processAndSendEmail(
                mailDetailsDTO.getToEmail(),
                "Account Created",
                model,
                "Doctor-Account-Creation.ftl",
                false
            );
        } catch (Exception e) {
            log.error("Error processing email template", e);
        }
    }
    
    @Async("emailTaskExecutor")
    public void createPatientModel(MailDetailsDTO mailDetailsDTO) {
        try {
            Map<String, Object> model = createModel(mailDetailsDTO);
            model.put("name", mailDetailsDTO.getPatientName());
            model.put("doctorName", mailDetailsDTO.getDoctorName());
            mailService.processAndSendEmail(
                mailDetailsDTO.getToEmail(),
                "Patient Account Created",
                model,
                "Patient-Account-Creation.ftl",
                false
            );
        } catch (Exception e) {
            log.error("Error processing email template", e);
        }
    }
    
    @Async("emailTaskExecutor")
    public void auxiliaryInviteModel(MailDetailsDTO mailDetailsDTO) {
        try {
        	Map<String, Object> model = new HashMap<>();
        	String role = Utils.formatedRoleName(mailDetailsDTO.getType());
            model.put("name", mailDetailsDTO.getDoctorName());
            model.put("account", "create");
            model.put("kpid", Utils.formatPartyId(mailDetailsDTO.getPartyIdTo()));

            String encryptedToken = Utils.encrypt("partyIdFrom=" + mailDetailsDTO.getPartyIdFrom() + "&partyIdTo=" + mailDetailsDTO.getPartyIdTo() + "&userLoginId=" + mailDetailsDTO.getToEmail());
            String encodedToken = URLEncoder.encode(encryptedToken, StandardCharsets.UTF_8);
            String acceptUrl = FRONTEND_BASE_URL + "/#/accept-invitation?verify=" + encodedToken;

            model.put("accept", acceptUrl);
            model.put("toEmail", mailDetailsDTO.getToEmail());
            model.put("registeredImage", AppConstants.EMAIL_REGISTERED);
            model.put("role", role);
            addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
            
            mailService.processAndSendEmail(
                mailDetailsDTO.getToEmail(),
                "Invitation to Join ["+ model.get("caption") +"] as a "+ role +" User - " + Utils.getCurrentTimestamp(),
                model,
                "send-auxiliary-acceptance.ftl",
                true
            );
        } catch (Exception e) {
            log.error("Error processing email template", e);
        }
    }
    
    // Refer - Doctor E-mail
    @Async("emailTaskExecutor")
	public void referDoctorModel(MailDetailsDTO mailDetailsDTO) throws Exception {
    	try {
    		 Map<String, Object> model = new HashMap<>();
    	        model.put("referredImage",AppConstants.DOCTOR_REFERRED);
    	        //model.put("referredImage", "http://localhost:8080/email/Referred.png");
    	        model.put("toEmail", mailDetailsDTO.getToEmail());
    	        model.put("uhid", Utils.formatPartyId(mailDetailsDTO.getPartyIdTo()));
    	        model.put("patientName",mailDetailsDTO.getPatientName());
    	        model.put("referredByDoctorName",mailDetailsDTO.getRefferName());
    	        model.put("description",mailDetailsDTO.getDescription());
    	        model.put("referredToDoctorName",mailDetailsDTO.getDoctorName());

    	        addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());

    	        mailService.processAndSendEmail( mailDetailsDTO.getToEmail(),"Referral Notification", model,"Doctor-refer.ftl", false);
    	} catch (Exception e) {
            log.error("Error processing email template", e);
        }
	}
    
    // Refer - Patient Email
    @Async("emailTaskExecutor")
 	public void referPatientModel(MailDetailsDTO mailDetailsDTO) throws Exception {
     	try {
     		 Map<String, Object> model = new HashMap<>();
     	        model.put("referredImage",AppConstants.DOCTOR_REFERRED);
     	        model.put("toEmail", mailDetailsDTO.getPatientEmail());
     	        model.put("patientName",mailDetailsDTO.getPatientName());
     	        model.put("referredByDoctorName",mailDetailsDTO.getRefferName());
     	        model.put("description",mailDetailsDTO.getDescription());
     	        model.put("referredToDoctorName",mailDetailsDTO.getDoctorName());

     	        addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());

     	        mailService.processAndSendEmail(mailDetailsDTO.getPatientEmail(),"Referral Notification", model,"Patient-refer.ftl", false);
     	} catch (Exception e) {
             log.error("Error processing email template", e);
         }
 	}
    
    @Async("emailTaskExecutor")
    public void sendEmailLabModel(SendEmailLabDTO dto)
	{
    	try {
			 Map<String, Object> model = new HashMap<>();
			// Optional<Object[]> resultOpt = userLoginRepository.findPhoneAndCountryCodeByPartyId(dto.getDoctorPartyId());
			 List<Object[]> results = userLoginRepository.findPhoneAndCountryCodeByPartyId(dto.getDoctorPartyId());

			 if (!results.isEmpty()) {
				    Object[] data = results.get(0); 
				    String mobile = (String) data[0];
				    String countryCode = (String) data[1];
				
			     dto.setDoctorMobile(Utils.getFormatedPhoneNumber(mobile, countryCode));
			 }
		
			String subject = dto.getDoctorName()+" - Email Lab Order for "+dto.getPatientName();
		    model.put("toEmail", dto.getLabEmail());
			model.put("subject", subject);
			model.put("labName", dto.getLabName());
			model.put("patientName", dto.getPatientName());
			model.put("patientPartyId", dto.getFormattedPatientPartyId());
			model.put("patientAge", dto.getPatientAge());
			model.put("patientGender",dto.getPatientGender());
			model.put("doctorName", dto.getDoctorName());
			model.put("doctorMobileNumber", dto.getDoctorMobile());
			model.put("labOrderList",dto.getLabOrderList());
			addStaticImagePaths(model, dto.getDoctorPartyId());

			mailService.processAndSendEmail( dto.getLabEmail(),subject, model,"lab-email.ftl", false);
    	} catch (Exception e) {
    		log.error("Error processing email template", e);
		  }
	}
    @Async("emailTaskExecutor")
    public void sendEmailLabToPatientModel(SendEmailLabDTO dto)
	{
    	try {
			 Map<String, Object> model = new HashMap<>();
			String subject = dto.getLabName()+" - Lab Details";
		    model.put("toEmail", dto.getPatientEmail());
			model.put("subject", subject);
			model.put("labName", dto.getLabName());
			model.put("patientName", dto.getPatientName());
			model.put("doctorName", dto.getDoctorName());
			model.put("patientPartyId", dto.getFormattedPatientPartyId());
			model.put("contactNumber",dto.getLabPhone());
			addStaticImagePaths(model, dto.getDoctorPartyId());

			mailService.processAndSendEmail( dto.getPatientEmail(),subject, model,"Patient-lab-email.ftl", false);
    	} catch (Exception e) {
    		log.error("Error processing email template", e);
		  }
	}
    
    @Async("emailTaskExecutor")
    public void sendEmailPharmacyModel(SendEmailPharmacyDTO dto)
    {
        try {
             Map<String, Object> model = new HashMap<>();
             List<Object[]> results = userLoginRepository.findPhoneAndCountryCodeByPartyId(dto.getDoctorPartyId());

             if (!results.isEmpty()) {
                    Object[] data = results.get(0); 
                    String mobile = (String) data[0];
                    String countryCode = (String) data[1];
                
                 dto.setDoctorMobile(Utils.getFormatedPhoneNumber(mobile, countryCode));
             }
        
             List<Object[]> resultList = healthCareDrugRepository.findSimpleMedicationDetailsByVisitId(dto.getHealthCareVisitId());

             if (resultList == null || resultList.isEmpty()) {
                 throw new GlobalException(ResponseMessage.NOT_FOUND);
             }
             
             List<String> pharmacyOrderList = new ArrayList<>();
             for (Object[] row : resultList) {
                 String drugName = Objects.toString(row[0], "");
                 String strength = Objects.toString(row[1], "");
                 String direction = Objects.toString(row[2], "");
                 String quantity = Objects.toString(row[3], "");
                

                 String formatted = String.format("%s, Strength: %s, Directions: %s, Quantity: %s",
                         drugName, strength, direction, quantity);

                 pharmacyOrderList.add(formatted);
             }
             
            String subject = dto.getDoctorName()+" - Email Prescription for "+dto.getPatientFirstName()+""+dto.getPatientLastName()+"("+ dto.getFormattedPatientPartyId() + ")";
            model.put("toEmail", dto.getPharmacyEmail());
            model.put("subject", subject);
            model.put("pharmacyName", dto.getPharmacyName());
            model.put("patientFirstName", dto.getPatientFirstName());
            model.put("patientLastName", dto.getPatientLastName());
            model.put("patientPartyId", dto.getFormattedPatientPartyId());
            model.put("patientAge", dto.getPatientAge());
            model.put("patientGender",dto.getPatientGender());
            model.put("doctorName", dto.getDoctorName());
            model.put("doctorMobileNumber", dto.getDoctorMobile());
            model.put("pharmacyOrderList",pharmacyOrderList);
            addStaticImagePaths(model, dto.getDoctorPartyId());

            mailService.processAndSendEmail( dto.getPharmacyEmail(),subject, model,"email-prescription-to-pharmacy.ftl", false);
        } catch (Exception e) {
            log.error("Error processing email template", e);
          }
    }
    
    @Async("emailTaskExecutor")
    public void sendEmailPharmacyToPatientModel(SendEmailPharmacyDTO dto)
    {
        try {
             Map<String, Object> model = new HashMap<>();
            String subject = dto.getPharmacyName()+" - Prescription Details";
            model.put("toEmail", dto.getPatientEmail());
            model.put("subject", subject);
            model.put("pharmacyName", dto.getPharmacyName());
            model.put("patientFirstName", dto.getPatientFirstName());
            model.put("patientLastName", dto.getPatientLastName());
            model.put("doctorName", dto.getDoctorName());
            model.put("patientPartyId", dto.getFormattedPatientPartyId());
            model.put("contactNumber",dto.getPharmacyPhone());
            addStaticImagePaths(model, dto.getDoctorPartyId());

            mailService.processAndSendEmail( dto.getPatientEmail(),subject, model,"email-prescription-to-patient.ftl", false);
        } catch (Exception e) {
            log.error("Error processing email template", e);
          }
    }
    
    
    private Map<String, Object> createModel(MailDetailsDTO mailDetailsDTO) throws Exception {
        Map<String, Object> model = new HashMap<>();
        model.put("name", mailDetailsDTO.getDoctorName());
        model.put("account", "create");
        model.put("kpid", Utils.formatPartyId(mailDetailsDTO.getPartyIdTo()));

        String encryptedToken = Utils.encrypt("partyIdFrom=" + mailDetailsDTO.getPartyIdFrom() + "&partyIdTo=" + mailDetailsDTO.getPartyIdTo() + "&type=" + mailDetailsDTO.getType() + "&userLoginId=" + mailDetailsDTO.getToEmail() + "&time=" + Utils.currentTimeNow() + linkExpiryTimeInMilliseconds);
        String encodedToken = URLEncoder.encode(encryptedToken, StandardCharsets.UTF_8);
        String activationUrl = FRONTEND_BASE_URL + "/#/passwordset?token=" + encodedToken;

        model.put("activation", activationUrl);
        model.put("toEmail", mailDetailsDTO.getToEmail());
        model.put("registeredImage", AppConstants.EMAIL_REGISTERED);

        addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
        return model;
    }

    private void addStaticImagePaths(Map<String, Object> model, String partyId) {
        model.putAll(Map.of(
            "facebook", AppConstants.FACEBOOK,
            "instagram", AppConstants.INSTAGRAM,
            "linkedin", AppConstants.LINKEDIN,
            "twitter_X", AppConstants.TWITTER_X,
            "youtube", AppConstants.YOUTUBE,
            "emailBgImage", AppConstants.EMAIL_BG_IMAGE,
            "hostPath", BACKEND_BASE_URL
        ));

        String grandParentId = partyRelationshipRepo.findParentIdByPartyId(partyId);

        String logoToggle = getBrandingToggleForEmailTemplate(partyId, grandParentId);
        boolean isBrandLogoEnabled = Boolean.parseBoolean(logoToggle);

        String logoUrl = AppConstants.APP_LOGO;
        if (isBrandLogoEnabled) {
            logoUrl = "/v1/common/branding/logo?partyId="+partyId;
        }
        
        String nameToggle = userSettingRepository.findByPartyIdAndSettingTypeId(grandParentId, "caption_enable");

        boolean isBrandEnabled = Boolean.parseBoolean(nameToggle);
        String caption = isBrandEnabled
            ? partyGroupRepository.findGroupNameByPartyId(grandParentId)
            : AppConstants.APP;

        model.put("caption", caption);
        model.put("appLogo", logoUrl);
    }
    
    @Async("emailTaskExecutor")
    public void exportBillingCSV(MailDetailsDTO mailDetailsDTO, List<Map<String, Object>> invoiceData, String groupStatus) {
        try {
            // Generate CSV and create ZIP file
            byte[] zipFileBytes = generateCsvZipFile(invoiceData, groupStatus);
            
            // Prepare email model
            Map<String, Object> model = new HashMap<>();
            model.put("parentName", mailDetailsDTO.getDoctorName());
            model.put("toEmail", mailDetailsDTO.getToEmail());
            addStaticImagePaths(model, mailDetailsDTO.getPartyIdFrom());
            
            // Send email with attachment
            mailService.processAndSendEmailWithAttachment(
                    mailDetailsDTO.getToEmail(),
                    "Billing List Exported", 
                    model, 
                    "billing-export.ftl", 
                    false,
                    zipFileBytes,
                    "billing_reports.zip");
                    
        } catch (Exception e) {
            log.error("Error processing email template", e);
        }
    }

    private byte[] generateCsvZipFile(List<Map<String, Object>> invoiceData, String groupStatus) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            // Create CSV content
            String csvContent = generateCsvContent(invoiceData, groupStatus);
            
            // Create zip entry
            ZipEntry entry = new ZipEntry("billing_report.csv");
            zos.putNextEntry(entry);
            
            // Write CSV content to zip
            zos.write(csvContent.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return baos.toByteArray();
    }

    private String generateCsvContent(List<Map<String, Object>> data, String groupStatus) {
        StringBuilder csvContent = new StringBuilder();
        
        // Write headers
        if ("date".equalsIgnoreCase(groupStatus) || "user".equalsIgnoreCase(groupStatus)) {
            if ("date".equalsIgnoreCase(groupStatus)) {
                csvContent.append("Date,Total Invoice Amount,Total Paid Amount\n");
            } else if ("user".equalsIgnoreCase(groupStatus)) {
                csvContent.append("Doctor Name,Total Invoice Amount,Total Paid Amount\n");
            }
        } else {
            csvContent.append("Invoice ID,Invoice Date,Patient Name,Doctor Name,Invoice Amount,Paid Amount,Finalized,Visit ID\n");
        }
        
        // Write data rows
        for (Map<String, Object> row : data) {
            List<String> values = new ArrayList<>();
            
            if ("date".equalsIgnoreCase(groupStatus)) {
                values.add(row.get("group_display_value") != null ? String.valueOf(row.get("group_display_value")) : "");
                values.add(row.get("invoiceAmount") != null ? String.valueOf(row.get("invoiceAmount")) : "");
                values.add(row.get("paidAmount") != null ? String.valueOf(row.get("paidAmount")) : "");
            } else if ("user".equalsIgnoreCase(groupStatus)) {
                values.add(row.get("group_display_value") != null ? String.valueOf(row.get("group_display_value")) : "");
                values.add(row.get("invoiceAmount") != null ? String.valueOf(row.get("invoiceAmount")) : "");
                values.add(row.get("paidAmount") != null ? String.valueOf(row.get("paidAmount")) : "");
                values.add(row.get("d_user_login_id") != null ? String.valueOf(row.get("d_user_login_id")) : "");
            } else {
                // Detailed row
                values.add(row.get("INVOICE_ID") != null ? String.valueOf(row.get("INVOICE_ID")) : "");
                values.add(row.get("INVOICE_DATE") != null ? String.valueOf(row.get("INVOICE_DATE")) : "");
                values.add(String.format("%s %s",
                        row.get("p_first_name") != null ? row.get("p_first_name") : "",
                        row.get("p_last_name") != null ? row.get("p_last_name") : ""));
                values.add(String.format("%s %s",
                        row.get("d_first_name") != null ? row.get("d_first_name") : "",
                        row.get("d_last_name") != null ? row.get("d_last_name") : ""));
                values.add(row.get("invoiceAmount") != null ? String.valueOf(row.get("invoiceAmount")) : "");
                values.add(row.get("paidAmount") != null ? String.valueOf(row.get("paidAmount")) : "");
                values.add("1".equals(String.valueOf(row.get("finalize_bill"))) ? "Yes" : "No");
                values.add(row.get("health_care_visit_id") != null ? String.valueOf(row.get("health_care_visit_id")) : "");
//                values.add(row.get("claim_id") != null ? String.valueOf(row.get("claim_id")) : "");
            }
            
            // Escape CSV values and append
            csvContent.append(values.stream()
                .map(this::escapeCsv)
                .collect(Collectors.joining(",")))
                .append("\n");
        }
        
        return csvContent.toString();
    }

    private String escapeCsv(String value) {
        if (value == null || "null".equals(value)) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Get brand_enable toggle based on hierarchy:
     * - If User/Doctor has configured own branding: use their setting
     * - If not: use Owner's setting
     */
    private String getBrandingToggleForEmailTemplate(String partyId, String parentId) {
        String role = partyRoleRepository.findRoleByPartyId(partyId);
        if (AppConstants.DOCTOR_ROLE.equals(role) || AppConstants.USER_ROLE.equals(role)) {
            // Check if user has configured their own branding
            if (hasUserConfiguredOwnBranding(partyId)) {
                // User HAS configured own branding - use their setting
                String userToggle = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, AppConstants.BRAND_ENABLE);
                return Utils.isEmpty(userToggle) ? "false" : userToggle;
            } else {
                // User has NOT configured - use Owner's setting
                return userSettingRepository.findByPartyIdAndSettingTypeId(parentId, AppConstants.BRAND_ENABLE);
            }
        }
        // Owner/Admin - use their own setting
        return userSettingRepository.findByPartyIdAndSettingTypeId(parentId, AppConstants.BRAND_ENABLE);
    }

    /**
     * Check if User/Doctor has configured their own branding.
     * User has own branding if ANY of these exists:
     * 1. Logo uploaded (BRAND_USER_LOGO)
     * 2. Show Logo toggle setting (brand_enable)
     * 3. Show Logo While Printing toggle setting (show_logo_print)
     */
    private boolean hasUserConfiguredOwnBranding(String partyId) {
        // Check if user has uploaded their own logo
        String userResourceId = partyImageDataResourceRepository.findDataResourceIdByPartyIdAndType(partyId, AppConstants.BRAND_USER_LOGO);
        boolean hasOwnLogo = !Utils.isEmpty(userResourceId);

        // Check if user has their own brand_enable (show logo) setting
        String userBrandEnable = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, AppConstants.BRAND_ENABLE);
        boolean hasOwnBrandEnable = !Utils.isEmpty(userBrandEnable);

        // Check if user has their own show_logo_print setting
        String userShowLogoPrint = userSettingRepository.findByPartyIdAndSettingTypeId(partyId, "show_logo_print");
        boolean hasOwnShowLogoPrint = !Utils.isEmpty(userShowLogoPrint);

        return hasOwnLogo || hasOwnBrandEnable || hasOwnShowLogoPrint;
    }
}
