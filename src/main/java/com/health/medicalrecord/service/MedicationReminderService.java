package com.health.medicalrecord.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.health.exception.SmsSendingException;
import com.health.external.service.SmsReminderTemplateService;
import com.health.medicalrecord.dto.DrugRefillReminderDTO;
import com.health.medicalrecord.repository.HealthCareDrugRepository;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicationReminderService {
    
    private final SmsReminderTemplateService smsReminderTemplateService;
    private final HealthCareDrugRepository healthCareDrugRepository;
    
    private static final Logger logger = LoggerFactory.getLogger(MedicationReminderService.class);

    //@Scheduled(cron = "0 0 7 * * ?", zone = "UTC")
    public void processMedicationReminders() throws SmsSendingException, Exception {
        
        List<DrugRefillReminderDTO> rows = healthCareDrugRepository.getDrugRefillReminders();
        
        for (DrugRefillReminderDTO row : rows) {
            Map<String, Object> reminderData = new HashMap<>();

            reminderData.put("PATIENT_NAME", row.getFirstName() + " " + row.getLastName());
            reminderData.put("PARTY_ID", row.getPartyId());
            reminderData.put("HEALTH_CARE_VISIT_ID", row.getHealthCareVisitId());

            String[] refillReminders = {
                    String.valueOf(row.getRefillsReminderDate1()),
                    String.valueOf(row.getRefillsReminderDate2()),
                    String.valueOf(row.getRefillsReminderDate3()),
                    String.valueOf(row.getRefillsReminderDate4()),
                    String.valueOf(row.getRefillsReminderDate5())
                };
            
            String tomorrowDate = getTomorrowDate();
            
            logger.info(">>> tomorrowDate {}", tomorrowDate);

            for (String refillDate : refillReminders) {
                if (!Utils.isEmpty(refillDate) && refillDate.equals(tomorrowDate)) {
                    reminderData.put("REFILL_DATE", refillDate);
                    break;  // Stop checking once a match is found
                }
            }
            
            logger.info(">>> MedicationScheduler STARTED at {}", reminderData);
            
            smsReminderTemplateService.sendDrugsRefillsReminder(reminderData);
        }

    }
    
    private static String getTomorrowDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return LocalDate.now().plusDays(1).format(formatter);
    }

}
