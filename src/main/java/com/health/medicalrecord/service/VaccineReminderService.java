package com.health.medicalrecord.service;

import com.health.exception.SmsSendingException;
import com.health.external.service.SmsReminderTemplateService;
import com.health.medicalrecord.dto.VaccineReminderDTO;
import com.health.medicalrecord.repository.HealthCareVaccineRepository;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VaccineReminderService {

    private final HealthCareVaccineRepository healthCareVaccineRepository;
    private final SmsReminderTemplateService smsReminderTemplateService;
    
    private static final Logger logger = LoggerFactory.getLogger(VaccineReminderService.class);

    //@Scheduled(cron = "0 0 6 * * ?", zone = "UTC") // Runs every day at 6:00 AM UTC
    public void processVaccineReminders() throws SmsSendingException, Exception {

        List<VaccineReminderDTO> rows = healthCareVaccineRepository.findAllWithReminderDate();
        LocalDate today = LocalDate.now();
        
        for (VaccineReminderDTO row : rows) {
            LocalDateTime dateTime = row.getReminderDate();
            LocalDate date = dateTime.toLocalDate();
            long daysBetween = ChronoUnit.DAYS.between(today, date);
            
            logger.info(">>> daysBetween {}", daysBetween);
            
            if (daysBetween == 7 || daysBetween == 15) {
                Map<String, Object> reminderData = new HashMap<>();
                reminderData.put("PATIENT_NAME", row.getFirstName() + " " + row.getLastName());
                reminderData.put("PARTY_ID", row.getPartyId());
                reminderData.put("DOCTOR_PARTY_ID", row.getDoctorPartyId());
                reminderData.put("REMINDER_DATE", date.toString());
                
                logger.info(">>> Vaccine Scheduler STARTED at {}", reminderData);


                smsReminderTemplateService.sendVaccineReminder(reminderData);
            }
        }
    }
}
