package com.health.external.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.repository.PostalAddressRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.service.CommonService;
import com.health.constants.AppConstants;
import com.health.exception.SmsSendingException;
import com.health.model.entity.HealthCareVisit;
import com.health.users.dto.UserPhoneDTO;
import com.health.users.repository.UserLoginRepository;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class SmsReminderTemplateService {

    private final UserLoginRepository userLoginRepo;
    private final UserSettingRepository userSettingRepository;
    private final HealthCareVisitRepository healthCareVisitRepository;
    private final PostalAddressRepository postalAddressRepository;
    private final CommonService commonService;
    private final SmsService smsService;

    public void sendVaccineReminder(Map<String, Object> reminderData) throws SmsSendingException, Exception {

        Optional<UserPhoneDTO> result = userLoginRepo
                .findUserLoginAndPhoneDetails(reminderData.get("PARTY_ID").toString());

        if (result.isPresent()) {
            UserPhoneDTO userLogin = result.get();
            
            String primaryPhone = userLogin.getPrimaryPhone();
            if (primaryPhone == null || primaryPhone.replaceAll("\\D", "").isEmpty()) {
                return;
            }
            primaryPhone = primaryPhone.replaceAll("\\D", "");
            
            String mobileCountryCode = userLogin.getMobileCountryCode();
            if ("IND".equals(mobileCountryCode)) {
                return;
            }
        
            String patientName = reminderData.get("PATIENT_NAME").toString();
            String reminderDate = reminderData.get("REMINDER_DATE").toString();
            
            String message = "Hi " + patientName + ", Your vaccination is due on  " + reminderDate
                    + ". Please take your vaccination on time to stay protected and healthy.";
            
            String smsPref = userSettingRepository
                    .findByPartyIdAndSettingTypeId(reminderData.get("DOCTOR_PARTY_ID").toString(), "smsPref:");

            if (smsPref != null && !smsPref.isBlank()) {
                Map<Integer, Boolean> resultMap = Arrays.stream(smsPref.split(" ")).map(s -> s.split(":"))
                        .filter(a -> a.length == 2)
                        .collect(Collectors.toMap(a -> Integer.parseInt(a[0]), a -> Boolean.parseBoolean(a[1])));

                if (Boolean.TRUE.equals(resultMap.get(0)) && commonService.sentSMSCountryVerification(reminderData.get("DOCTOR_PARTY_ID").toString())) {
                    smsService.sendSms(mobileCountryCode, primaryPhone, message, reminderData.get("DOCTOR_PARTY_ID").toString());
                }
            }
        }
    }
    
    public void sendDrugsRefillsReminder(Map<String, Object> reminderData) throws SmsSendingException, Exception {

        Optional<UserPhoneDTO> result = userLoginRepo
                .findUserLoginAndPhoneDetails(reminderData.get("PARTY_ID").toString());

        if (result.isPresent()) {
            UserPhoneDTO userLogin = result.get();

            String primaryPhone = userLogin.getPrimaryPhone();
            if (primaryPhone == null || primaryPhone.replaceAll("\\D", "").isEmpty()) {
                return;
            }
            primaryPhone = primaryPhone.replaceAll("\\D", "");

            String mobileCountryCode = userLogin.getMobileCountryCode();
            if ("IND".equals(mobileCountryCode)) {
                return;
            }

            String patientName = reminderData.get("PATIENT_NAME").toString();
            Date fromDate = new SimpleDateFormat("yyyy-MM-dd").parse(reminderData.get("REFILL_DATE").toString());
            String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(fromDate);

            String message = "Hi " + patientName + ", Your prescription refill is due on  " + formattedDate
                    + ". Please refill your medication on time to stay on track with your treatment.";
            
            Optional<HealthCareVisit> healthCareVisitOpt = healthCareVisitRepository
                    .findById(reminderData.get("HEALTH_CARE_VISIT_ID").toString());

            if (healthCareVisitOpt.isPresent()) {

                HealthCareVisit healthCareVisit = healthCareVisitOpt.get();

                String smsPref = userSettingRepository.findByPartyIdAndSettingTypeId(healthCareVisit.getDoctorPartyId(),
                        "SmsPref");

                if (smsPref != null && !smsPref.isBlank()) {
                    Map<Integer, Boolean> resultMap = Arrays.stream(smsPref.split(" ")).map(s -> s.split(":"))
                            .filter(a -> a.length == 2)
                            .collect(Collectors.toMap(a -> Integer.parseInt(a[0]), a -> Boolean.parseBoolean(a[1])));

                    if (Boolean.TRUE.equals(resultMap.get(0)) && commonService.sentSMSCountryVerification(healthCareVisit.getDoctorPartyId())) {
                        smsService.sendSms(mobileCountryCode, primaryPhone, message, healthCareVisit.getDoctorPartyId());
                    }
                }
            }
        }
    }
    
    
    public void sendAppointmentReminder(Map<String, Object> reminderData) throws SmsSendingException, Exception {

        Optional<UserPhoneDTO> result = userLoginRepo
                .findUserLoginAndPhoneDetails(reminderData.get("PARTY_ID_TO").toString());

        if (result.isPresent()) {
            UserPhoneDTO userLogin = result.get();

            String primaryPhone = userLogin.getPrimaryPhone();
            if (primaryPhone == null || primaryPhone.replaceAll("\\D", "").isEmpty()) {
                return;
            }
            primaryPhone = primaryPhone.replaceAll("\\D", "");

            String mobileCountryCode = userLogin.getMobileCountryCode();

            String doctorName = commonService.getFullNameByPartyId(reminderData.get("PARTY_ID").toString());
            String patientName = commonService.getFullNameByPartyId(reminderData.get("PARTY_ID_TO").toString());

            Date dateAndTime = (Date) reminderData.get("APPOINTMENT_DATE");
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            String fromDate = df.format(dateAndTime);
            df = new SimpleDateFormat("hh:mm a");
            String fromTime = df.format(dateAndTime);
            String DateAndTime = fromDate +", "+fromTime;

            Object[] address = postalAddressRepository.findAddressByPartyId(reminderData.get("PARTY_ID").toString()).stream().findFirst().orElse(null);
            String fullAddress = (address == null) ? "" : String.join(", ", 
                    Stream.of(address[1], address[3], address[4], address[8]) 
                          .filter(Objects::nonNull)
                          .map(Object::toString)
                          .toArray(String[]::new));

            String message = "";            
            if("IND".equals(mobileCountryCode) || "IN".equals(mobileCountryCode)) {
                message="Hi "+patientName+", your appointment with " +doctorName+" is scheduled on "+DateAndTime+"."+" For more info, visit "+AppConstants.APP_URL+".";
            }else{              
                message="Reminder: Hi "+patientName+", your appointment with " +doctorName+" on "+DateAndTime+ " at " + fullAddress + ". Details: " +AppConstants.APP_URL+".";
                
            }

            String smsPref = userSettingRepository
                    .findByPartyIdAndSettingTypeId(reminderData.get("PARTY_ID").toString(), "smsPref:");

            if (smsPref != null && !smsPref.isBlank()) {
                Map<Integer, Boolean> resultMap = Arrays.stream(smsPref.split(" ")).map(s -> s.split(":"))
                        .filter(a -> a.length == 2)
                        .collect(Collectors.toMap(a -> Integer.parseInt(a[0]), a -> Boolean.parseBoolean(a[1])));

                if (Boolean.TRUE.equals(resultMap.get(0)) && commonService.sentSMSCountryVerification(reminderData.get("PARTY_ID").toString())) {
                    smsService.sendSms(mobileCountryCode, primaryPhone, message, reminderData.get("PARTY_ID").toString());
                }
            }

        }
    }
}
