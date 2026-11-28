package com.health.external.controller;

import com.health.exception.SmsSendingException;
import com.health.medicalrecord.service.AppointmentReminderService;
import com.health.medicalrecord.service.MedicationReminderService;
import com.health.medicalrecord.service.VaccineReminderService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/external/sms")
@RequiredArgsConstructor
public class SmsReminderController {
    
    private final VaccineReminderService vaccineReminderService;
    private final MedicationReminderService medicationReminderService;
    private final AppointmentReminderService appointmentReminderService;

    @GetMapping("/vaccine-reminder/run")
    public String runVaccineReminderManually() throws SmsSendingException, Exception {
        vaccineReminderService.processVaccineReminders();
        return "Vaccine reminders processed.";
    }
    
    @GetMapping("/medication-reminder/run")
    public String runMedicationReminderManually() throws SmsSendingException, Exception {
        medicationReminderService.processMedicationReminders();
        return "Medication reminders processed.";
    }
    
    @GetMapping("/appointment-reminder/run")
    public String runAppointmentReminderManually() throws SmsSendingException, Exception {
        appointmentReminderService.processAppointmentReminders();
        return "Appointment reminders processed.";
    }
}
