package com.health.medicalrecord.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.health.calendar.repository.CalendarRepository;
import com.health.exception.SmsSendingException;
import com.health.external.service.SmsReminderTemplateService;
import com.health.medicalrecord.dto.AppointmentReminderDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentReminderService {
   
    private final SmsReminderTemplateService smsReminderTemplateService;
    private final CalendarRepository calendarRepository;
    
    private static final Logger logger = LoggerFactory.getLogger(AppointmentReminderService.class);
        
    //@Scheduled(cron = "0 0 * * * ?", zone = "UTC")
    public void processAppointmentReminders() throws SmsSendingException, Exception {
        
        logger.info(">>> Scheduler STARTED at {}", ZonedDateTime.now(ZoneId.of("UTC")));
        
        List<AppointmentReminderDTO> rows = calendarRepository.fetchPendingAppointmentReminders();
        
        if (rows != null && !rows.isEmpty()) {
            logger.info("Fetched {} pending appointment(s)", rows.size() + " Calendar ID : ");
        }

        for (AppointmentReminderDTO row : rows) {
            
            String timeZone = row.getTimeZone() != null ? row.getTimeZone() : "Asia/Kolkata";
            
            ZoneId userZoneId = ZoneId.of(timeZone);
            LocalDateTime utcDateTime = row.getFromDateUtcTimestamp();
            ZonedDateTime appointmentInUserZone = utcDateTime.atZone(ZoneId.of("UTC"))                                                              .withZoneSameInstant(userZoneId);
            ZonedDateTime nowInUserZone = ZonedDateTime.now(userZoneId);
            
            logger.info(">> nowInUserZone: {}", nowInUserZone);
            logger.info(">> appointmentInUserZone: {}", appointmentInUserZone);
            
            // It skips sending reminders for appointments that have already started or passed.
            if (nowInUserZone.isAfter(appointmentInUserZone)) {
                continue;
            }

            long hoursUntilAppointment = Duration.between(nowInUserZone, appointmentInUserZone).toHours();
            String interval = row.getReminderSmsInterval();

            logger.info(">> hoursUntilAppointment: {}, reminder interval: {}", hoursUntilAppointment, interval);

            
            logger.info(">>> Appointment Reminder Scheduler triggered at {}", ZonedDateTime.now(ZoneId.of("UTC")));


            switch (interval) {
                case "6":
                    if (hoursUntilAppointment == 6) {
                        sendReminder(row, "REMINDER_SENT_6");
                    }
                    break;
                case "12":
                    if (hoursUntilAppointment == 12) {
                        sendReminder(row, "REMINDER_SENT_12");
                    }
                    break;
                case "24":
                    if (hoursUntilAppointment == 24) {
                        sendReminder(row, "REMINDER_SENT_24");
                    }
                    break;
                default:
            }
        }
    }

    private void sendReminder(AppointmentReminderDTO row, String reminder) throws SmsSendingException, Exception {

        String calendarId = row.getCalendarId();
        Date appointmentDate = java.sql.Timestamp.valueOf(row.getFromDate());
        String title = (row.getPersonalTitle() != null && !row.getPersonalTitle().isBlank())
                ? row.getPersonalTitle() + ". "
                : "Dr. ";

        Map<String, Object> reminderData = new HashMap<>();

        reminderData.put("PARTY_ID", row.getPartyId());
        reminderData.put("PARTY_ID_TO", row.getPartyIdTo());
        reminderData.put("APPOINTMENT_DATE", appointmentDate);
        reminderData.put("DOCTOR_NAME", row.getFirstName() + " " + row.getLastName());
        reminderData.put("TITLE", title);

        smsReminderTemplateService.sendAppointmentReminder(reminderData);

        if (reminder.equals("REMINDER_SENT_6")) {
            calendarRepository.markReminderSent6(calendarId);
        } else if (reminder.equals("REMINDER_SENT_12")) {
            calendarRepository.markReminderSent12(calendarId);
        } else if (reminder.equals("REMINDER_SENT_24")) {
            calendarRepository.markReminderSent24(calendarId);
        }

    }

}
