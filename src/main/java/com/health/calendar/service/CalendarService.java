package com.health.calendar.service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.calendar.controller.GoogleAuthController;
import com.health.calendar.dto.AcceptAppointmentDTO;
import com.health.calendar.dto.AppointmentDTO;
import com.health.calendar.dto.AppointmentRequestDTO;
import com.health.calendar.repository.CalendarEventRepository;
import com.health.calendar.repository.CalendarRepository;
import com.health.calendar.repository.DoctorAvailabilityRepository;
import com.health.calendar.repository.DoctorScheduleRepository;
import com.health.calendar.repository.HealthCareVisitFollowUpRepository;
import com.health.common.dto.ContactDTO;
import com.health.common.repository.HealthCareVisitReasonRepository;
import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.repository.HealthCareVisitStatusRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.repository.UserSettingRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.exception.SmsSendingException;
import com.health.external.dto.MailDetailsDTO;
import com.health.external.service.GenerateTemplateService;
import com.health.external.service.SmsTemplateGeneratorService;
import com.health.medicalrecord.service.HealthCareValidationService;
import com.health.model.entity.CalendarEvent;
import com.health.model.entity.HealthCareCalendar;
import com.health.model.entity.HealthCareVisitFollowUp;
import com.health.model.entity.HealthCareVisitReason;
import com.health.model.entity.UserSetting;
import com.health.patientIntake.repository.PatientIntakeFormRequestRepository;
import com.health.users.dto.UserPhoneDTO;
import com.health.users.repository.UserLoginRepository;
import com.health.users.repository.UserRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CalendarService {

    private final CalendarRepository calendarRepository;
    private final PersonRepository personRepository;
    private final DoctorAvailabilityRepository doctorAvailabilityRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final HealthCareVisitStatusRepository healthCareVisitStatusRepository;
    private final HealthCareVisitReasonRepository healthCareVisitReasonRepository;
    private final HealthCareVisitRepository healthCareVisitRepository;
    private final HealthCareVisitFollowUpRepository healthCareVisitFollowUpRepository;
    private final GenerateTemplateService generateTemplateService;
    private final UserLoginRepository userLoginRepo;
    private final UserRepository userRepo;
    private final CalendarEventRepository calendarEventRepository;
    private final HealthCareVisitService healthCareVisitService;
    private final CommonService commonService; 
    private final GoogleAuthController googleAuthController;
    private final HealthCareValidationService healthCareValidationService;
    private final UserSettingRepository userSettingRepository;
    private final ObjectMapper objectMapper;
    private final HealthCareAuditService auditService;
    private final SmsTemplateGeneratorService smsTemplateGeneratorService;
    private final PatientIntakeFormRequestRepository patientIntakeFormRequestRepository;
    
    private static final String MODULE_NAME ="Appointment";
    
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findAppointments(AppointmentRequestDTO request) {
        
        if (request.getPartyId() == null || request.getPartyId().toString().trim().isEmpty()) {
            return new ArrayList<>();
        }  
        
        List<HealthCareCalendar> appointments = calendarRepository.findByPartyIdAndDates(request.getPartyId(), request.getDates());

        return request.getDates().stream().map(date -> {
            Map<String, Object> groupedData = new HashMap<>();
            groupedData.put("date", date);

            // Fetch appointments for the given date
            List<AppointmentDTO> appointmentList = appointments.stream()
                    .filter(appt -> appt.getDate().equals(date))
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            groupedData.put("appointments", appointmentList);

            // Fetch isWorking from doctor date
            String isWorking = doctorAvailabilityRepository.findIsWorkingByPartyIdAndDate(request.getPartyId(), date);
            groupedData.put("isWorking", isWorking);
            groupedData.put("doctorSchedule", isWorking);
                        
            // Fetch doctor schedule data
            List<Object[]> scheduleData = doctorScheduleRepository.findScheduleDetailsByPartyIdAndDate(request.getPartyId(), date);
            UserSetting userSetting = userSettingRepository.findDoctorScheduleByPartyId(request.getPartyId());

            // If scheduleData is not empty, extract the common fields
            if (!scheduleData.isEmpty()) {
                Object[] firstRow = scheduleData.get(0);
                groupedData.put("allowWebAppointment", firstRow[2]);
                groupedData.put("confirmationRequire", firstRow[3]);
                groupedData.put("defaultTimeSlot", firstRow[4]);
                
                // Extract time slots separately
                List<Map<String, Object>> slotList = scheduleData.stream().map(slot -> {
                    Map<String, Object> slotMap = new HashMap<>();
                    slotMap.put("fromTime", formatTimestamp(slot[0]));
                    slotMap.put("thruTime", formatTimestamp(slot[1]));
                    return slotMap;
                }).collect(Collectors.toList());

                groupedData.put("timeSlots", slotList);
                
                try {
                    
                    if(userSetting!= null) {
                        
                        String value1 = userSetting.getValue1();
                        Map<String, Object> scheduleMap = objectMapper.readValue(value1, Map.class);

                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(java.sql.Date.valueOf(date));
                        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
                        String dayKey = getDayAbbreviation(dayOfWeek);

                        Object value = scheduleMap.get(dayKey);
                        
                        if (value instanceof List) {
                            TypeReference<Map<String, List<Map<String, Object>>>> newUserSettingTypeRef =
                                    new TypeReference<>() {};
                            Map<String, List<Map<String, Object>>> newUserSetting =
                                    objectMapper.readValue(value1, newUserSettingTypeRef);

                            List<List<String>> newUserSettingResult = groupNewMatchingDays(newUserSetting);
                            List<String> matchedGroup = findMatchingDayGroup(newUserSettingResult, dayKey);
                            groupedData.put("selectedDays", matchedGroup);
                        }else {
                            TypeReference<Map<String, Map<String, Object>>> oldUserSettingTypeRef = new TypeReference<>() {};
                            Map<String, Map<String, Object>> oldUserSetting =
                                    objectMapper.readValue(value1, oldUserSettingTypeRef);
                            List<List<String>> oldUserSettingResult = groupOldMatchingDays(oldUserSetting);
                            List<String> matchedGroup = findMatchingDayGroup(oldUserSettingResult, dayKey);
                            groupedData.put("selectedDays", matchedGroup);
                        }
                        
                    }
               
           
                }catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                groupedData.put("allowWebAppointment", null);
                groupedData.put("confirmationRequire", null);
                groupedData.put("defaultTimeSlot", null);
                
                List<Map<String, Object>> slotList = new ArrayList<>();
                Map<String, Object> defaultScheduleData = parseDoctorSchedule(userSetting, date, slotList);
                groupedData.putAll(defaultScheduleData);              
                groupedData.put("timeSlots", slotList);
            }
            
            return groupedData;
        }).collect(Collectors.toList());
    }
    
    public Map<String, Object> parseDoctorSchedule(UserSetting userSetting, LocalDate date, List<Map<String, Object>> slotList) {
        Map<String, Object> groupedData = new HashMap<>();

        if (userSetting != null) {
            try {
                String value1 = userSetting.getValue1();
                Map<String, Object> scheduleMap = objectMapper.readValue(value1, Map.class);

                Calendar calendar = Calendar.getInstance();
                calendar.setTime(java.sql.Date.valueOf(date));
                int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
                String dayKey = getDayAbbreviation(dayOfWeek);

                Object value = scheduleMap.get(dayKey);

                if (value instanceof List) {
                    List<Map<String, Map<String, Object>>> dayValues = (List<Map<String, Map<String, Object>>>) value;

                    for (Map<String, Map<String, Object>> timeSlot : dayValues) {
                        Map<String, Object> fromTime = timeSlot.get("fromTime");
                        Map<String, Object> thruTime = timeSlot.get("thruTime");

                        Map<String, Object> slotMap = new HashMap<>();
                        slotMap.put("fromTime", fromTime);
                        slotMap.put("thruTime", thruTime);
                        slotList.add(slotMap);
                    }

                    if (!slotList.isEmpty()) {
                        groupedData.put("defaultTimeSlot", dayValues.get(0).get("defaultTimeSlot"));
                        groupedData.put("isWorking", dayValues.get(0).get("isWorking"));

                        TypeReference<Map<String, List<Map<String, Object>>>> newUserSettingTypeRef =
                                new TypeReference<>() {};
                        Map<String, List<Map<String, Object>>> newUserSetting =
                                objectMapper.readValue(value1, newUserSettingTypeRef);

                        List<List<String>> newUserSettingResult = groupNewMatchingDays(newUserSetting);
                        List<String> matchedGroup = findMatchingDayGroup(newUserSettingResult, dayKey);
                        groupedData.put("selectedDays", matchedGroup);
                    }

                } else if (value instanceof Map) {
                    Map<String, Object> singleSlot = (Map<String, Object>) value;

                    if (singleSlot.get("DATE") != null) {
                        Map<String, Object> doctorDateSchedule = (Map<String, Object>) singleSlot.get("doctorDateSchedule");
                        List<Map<String, Object>> rows = (List<Map<String, Object>>) doctorDateSchedule.get("rows");

                        if (rows != null && !rows.isEmpty()) {
                            Map<String, Object> row = rows.get(0);
                            Map<String, Object> fromTime = (Map<String, Object>) row.get("FROM_TIME");
                            Map<String, Object> thruTime = (Map<String, Object>) row.get("THRU_TIME");

                            Map<String, Object> slotMap = new HashMap<>();
                            slotMap.put("fromTime", fromTime);
                            slotMap.put("thruTime", thruTime);
                            slotList.add(slotMap);

                            groupedData.put("defaultTimeSlot", row.get("DEFAULT_TIME_SLOT"));
                        }

                        groupedData.put("isWorking", singleSlot.get("IS_WORKING"));

                        TypeReference<Map<String, Map<String, Object>>> oldUserSettingTypeRef = new TypeReference<>() {};
                        Map<String, Map<String, Object>> oldUserSetting =
                                objectMapper.readValue(value1, oldUserSettingTypeRef);
                        List<List<String>> oldUserSettingResult = groupOldMatchingDays(oldUserSetting);
                        List<String> matchedGroup = findMatchingDayGroup(oldUserSettingResult, dayKey);
                        groupedData.put("selectedDays", matchedGroup);

                    } else {
                        Map<String, Object> slotMap = new HashMap<>();
                        slotMap.put("fromTime", singleSlot.get("fromTime"));
                        slotMap.put("thruTime", singleSlot.get("thruTime"));
                        slotList.add(slotMap);

                        groupedData.put("defaultTimeSlot", singleSlot.get("defaultTimeSlot"));
                        groupedData.put("isWorking", singleSlot.get("isWorking"));
                        groupedData.put("selectedDays", singleSlot.get("selectedDays"));
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return groupedData;
    }

    public List<List<String>> groupOldMatchingDays(Map<String, Map<String, Object>> scheduleMap) {
        Map<String, List<String>> grouped = new LinkedHashMap<>();

        for (Map.Entry<String, Map<String, Object>> entry : scheduleMap.entrySet()) {
            String day = entry.getKey();
            Map<String, Object> dayData = entry.getValue();

            String key = "EMPTY";

            Map<String, Object> doctorDateSchedule = (Map<String, Object>) dayData.get("doctorDateSchedule");
            if (doctorDateSchedule != null && doctorDateSchedule.containsKey("rows")) {
                List<Map<String, Object>> rows = (List<Map<String, Object>>) doctorDateSchedule.get("rows");
                if (rows != null && !rows.isEmpty()) {
                    Map<String, Object> row = rows.get(0);

                    Map<String, Object> fromTime = (Map<String, Object>) row.get("FROM_TIME");
                    Map<String, Object> thruTime = (Map<String, Object>) row.get("THRU_TIME");
                    Object slot = row.get("DEFAULT_TIME_SLOT");

                    if (fromTime != null && thruTime != null && slot != null) {
                        key = fromTime.get("hours") + ":" + fromTime.get("minutes") + "-"
                            + thruTime.get("hours") + ":" + thruTime.get("minutes") + "-"
                            + slot;
                    }
                }
            }

            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(day);
        }

        return new ArrayList<>(grouped.values());
    }

    public List<String> findMatchingDayGroup(List<List<String>> result, String dayKey) {
        for (List<String> group : result) {
            if (group.contains(dayKey)) {
                return group;
            }
        }
        return new ArrayList<>(); // return empty list if not found
    }
    
    public static List<List<String>> groupNewMatchingDays(Map<String, List<Map<String, Object>>> scheduleMap) {
        Map<String, List<String>> groupedDays = new HashMap<>();

        for (Map.Entry<String, List<Map<String, Object>>> entry : scheduleMap.entrySet()) {
            String day = entry.getKey();
            List<Map<String, Object>> slots = entry.getValue();

            // Build a hash string representing the configuration
            StringBuilder slotSignature = new StringBuilder();
            for (Map<String, Object> slot : slots) {
                Map<String, Object> fromTime = (Map<String, Object>) slot.get("fromTime");
                Map<String, Object> thruTime = (Map<String, Object>) slot.get("thruTime");
                Object defaultTimeSlot = slot.get("defaultTimeSlot");
                Object isWorking = slot.get("isWorking");

                slotSignature.append("F:")
                        .append(fromTime.get("hours")).append(":").append(fromTime.get("minutes"))
                        .append("-T:")
                        .append(thruTime.get("hours")).append(":").append(thruTime.get("minutes"))
                        .append("-D:").append(defaultTimeSlot)
                        .append("-W:").append(isWorking).append("|");
            }

            String signature = slotSignature.toString();
            groupedDays.computeIfAbsent(signature, k -> new ArrayList<>()).add(day);
        }

        return new ArrayList<>(groupedDays.values());
    }
    
    private String getDayAbbreviation(int dayOfWeek) {
        switch (dayOfWeek) {
            case Calendar.SUNDAY: return "sun";
            case Calendar.MONDAY: return "mon";
            case Calendar.TUESDAY: return "tue";
            case Calendar.WEDNESDAY: return "wed";
            case Calendar.THURSDAY: return "thu";
            case Calendar.FRIDAY: return "fri";
            case Calendar.SATURDAY: return "sat";
            default: return "";
        }
    }
    
    public Map<String, Object> formatTimestamp(Object timestampObj) {
        if (timestampObj == null) return null;

        Timestamp timestamp;

        if (timestampObj instanceof Timestamp) {
            timestamp = (Timestamp) timestampObj;
        } else if (timestampObj instanceof LocalDateTime) {
            timestamp = Timestamp.valueOf((LocalDateTime) timestampObj);
        } else if (timestampObj instanceof LocalDate) {
            timestamp = Timestamp.valueOf(((LocalDate) timestampObj).atStartOfDay());
        } else {
            throw new IllegalArgumentException("Unsupported timestamp type: " + timestampObj.getClass());
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp.getTime());

        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("date", cal.get(Calendar.DATE));
        jsonMap.put("day", cal.get(Calendar.DAY_OF_WEEK) - 1);  // Sunday=0
        jsonMap.put("hours", cal.get(Calendar.HOUR_OF_DAY));
        jsonMap.put("minutes", cal.get(Calendar.MINUTE));
        jsonMap.put("month", cal.get(Calendar.MONTH) + 1);  // Calendar.MONTH is 0-based
        jsonMap.put("nanos", timestamp.getNanos());
        jsonMap.put("seconds", cal.get(Calendar.SECOND));
        jsonMap.put("time", timestamp.getTime());
        jsonMap.put("timezoneOffset", cal.getTimeZone().getRawOffset() / (60 * 1000));
        jsonMap.put("year", cal.get(Calendar.YEAR) - 1900);  // Match JavaScript's year format

        return jsonMap;
    }


    
    private AppointmentDTO convertToDTO(HealthCareCalendar calendar) {
        
        List<Object[]> getDoctorName = personRepository.findPersonNameByPartyId(calendar.getPartyId());
        List<Object[]> getPatientName = personRepository.findPersonNameByPartyId(calendar.getPartyIdTo());

        String doctorName   = getDoctorName.isEmpty() ? null : getDoctorName.get(0)[0].toString() + " " + getDoctorName.get(0)[1].toString();
        String patientName  = getPatientName.isEmpty() ? null : getPatientName.get(0)[0].toString() + " " + getPatientName.get(0)[1].toString();
        String patientUserLoginId = userLoginRepo.findOnlyUserLoginId(calendar.getPartyIdTo());

        List<String> specialties = userRepo.findSpecialtyNamesByPartyId(calendar.getPartyId());
        String specialty = specialties.isEmpty() ? null : specialties.get(specialties.size() - 1);
        
        String appointmentStatus = healthCareVisitStatusRepository.findStatusIdByVisitId(calendar.getHealthCareVisitId());
       
        String meetLink = calendarEventRepository.findHangoutLinkByCalendarId(calendar.getCalendarId());
        String smsMessage =null;
        String isRequire =calendar.getIsRequest();

        return new AppointmentDTO(
                calendar.getCalendarId(),
                calendar.getHealthCareVisitId(),
                calendar.getPartyId(),
                calendar.getPartyIdTo(),
                calendar.getDate(),
                calendar.getTokenNumber(),
                calendar.getQueueStatus(),
                calendar.getFromDate(),
                calendar.getThruDate(),
                calendar.getAppointmentType(),
                calendar.getAppointmentDesc(),
                calendar.getVisitType(),
                calendar.getDescription(),
                appointmentStatus,
                calendar.getHasTable(),
                doctorName,
                patientName,
                patientUserLoginId,
                specialty,
                calendar.getAppointmentTimezone(),
                meetLink,
                smsMessage,
                isRequire
        );
    }
    
    public AppointmentDTO createAppointmentByPatient(AppointmentDTO appointmentDto) {
        validateSlotAvailable(appointmentDto);

        HealthCareCalendar appointment = new HealthCareCalendar();
        
        String visitId = null;
                
        if(!"Y".equalsIgnoreCase(appointmentDto.getIsConfirmationRequire())) {
            visitId = healthCareVisitService.createVisit(appointmentDto.getPartyIdTo(), appointmentDto.getPartyId(), appointmentDto.getFromDate());
            
            healthCareVisitService.createVisitStatus(visitId, appointmentDto.getStatusId());
        }

        String calendarId = commonService.getNextSequenceValue("HEALTH_CARE_CALENDAR");
        appointment.setCalendarId(calendarId);
        appointment.setHealthCareVisitId(visitId);
        appointment.setPartyId(appointmentDto.getPartyId());
        appointment.setPartyIdTo(appointmentDto.getPartyIdTo());
        appointment.setDate(appointmentDto.getDate());
        appointment.setTokenNumber(appointmentDto.getTokenNumber());
        appointment.setQueueStatus(appointmentDto.getQueueStatus());
        appointment.setFromDate(appointmentDto.getFromDate());
        appointment.setThruDate(appointmentDto.getFromDate());
        appointment.setAppointmentType(appointmentDto.getAppointmentType());
        appointment.setVisitType(appointmentDto.getVisitType());
        appointment.setDescription(appointmentDto.getDescription());
        appointment.setHasTable(appointmentDto.getHighlightColor());
        appointment.setAppointmentTimezone(appointmentDto.getTimeZone());
               
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        LocalDateTime localDateTime = LocalDateTime.parse(appointmentDto.getFromDate().toString(), inputFormatter);
        ZoneId userZone = ZoneId.of(appointmentDto.getTimeZone());

        ZonedDateTime userZonedDateTime = localDateTime.atZone(userZone);
        ZonedDateTime utcZonedDateTime = userZonedDateTime.withZoneSameInstant(ZoneId.of("UTC"));
        LocalDateTime utcLocalDateTime = utcZonedDateTime.toLocalDateTime();

        appointment.setFromDateUtcTimestamp(utcLocalDateTime);
        
        if(appointmentDto.getAppointmentType().equalsIgnoreCase("Custom")) {
            appointment.setAppointmentDesc(appointmentDto.getAppointmentDesc());
        }
        if(appointmentDto.getQueueStatus().equalsIgnoreCase("InProgress")) {
            healthCareVisitService.completePreviousInProgressAppointments(appointmentDto.getPartyId());
        }
        
        calendarRepository.save(appointment);

        return appointmentDto;
        
    }
    
    public AcceptAppointmentDTO AcceptAppointmentByDoctor(AcceptAppointmentDTO appointmentDto) {
        
        String visitId = healthCareVisitService.createVisit(appointmentDto.getPartyIdTo(), appointmentDto.getPartyId(), null);
        
        healthCareVisitService.createVisitStatus(visitId, "HC_VISIT_SCHEDULED");
        
        healthCareVisitService.createVisitReason(visitId, appointmentDto.getDescription(), 
                appointmentDto.getAppointmentType(), "Y", appointmentDto.getAppointmentDesc());
        
        String calendarId = appointmentDto.getCalendarId();
        if (calendarId == null || calendarId.isEmpty()) {
            return null;
        }

        return calendarRepository.findById(calendarId).map(existingAppointment -> {
            
            existingAppointment.setAppointmentType(appointmentDto.getAppointmentType());
            existingAppointment.setVisitType(appointmentDto.getVisitType());
            existingAppointment.setDescription(appointmentDto.getDescription());
            existingAppointment.setIsRequest(null);
            existingAppointment.setHealthCareVisitId(visitId);
            
            if(appointmentDto.getAppointmentType().equalsIgnoreCase("Custom")) {
                existingAppointment.setAppointmentDesc(appointmentDto.getAppointmentDesc());
            }
            HealthCareCalendar savedAppointment = calendarRepository.save(existingAppointment);
            
            // Check the Calendar details always the type online if exists remove it.
            List<CalendarEvent> calendarEvent = calendarEventRepository.findByCalendarId(calendarId);
            if (!calendarEvent.isEmpty()) {
                // Delete Calendar Event
                calendarEventRepository.deleteAll(calendarEvent);
            }
            
            String meetLink = "";
            if(appointmentDto.getVisitType().equals("online")) {
                try {
                    meetLink = googleAuthController.createGoogleMeetEvent(savedAppointment);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            // Return the updated DTO
            return new AcceptAppointmentDTO(
                    savedAppointment.getCalendarId(),
                    savedAppointment.getPartyId(),
                    savedAppointment.getPartyIdTo(),
                    savedAppointment.getIsRequest(),
                    savedAppointment.getAppointmentType(),
                    savedAppointment.getAppointmentDesc(),
                    savedAppointment.getVisitType(),
                    savedAppointment.getDescription(),
                    savedAppointment.getAppointmentTimezone(),
                    meetLink
            );
        }).orElse(null);
        
    }
    
    private void validateSlotAvailable(AppointmentDTO appointmentDto) {
        if (calendarRepository.existsByPartyIdAndDateAndFromDate(
                appointmentDto.getPartyId(), appointmentDto.getDate(), appointmentDto.getFromDate())) {
            throw new IllegalArgumentException("This time slot is already booked. Please choose another time.");
        }
    }

    public AppointmentDTO createAppointment(AppointmentDTO appointmentDto,boolean status) {
        validateSlotAvailable(appointmentDto);
        HealthCareCalendar appointment = new HealthCareCalendar();

        String visitId = healthCareVisitService.createVisit(appointmentDto.getPartyIdTo(), appointmentDto.getPartyId(), appointmentDto.getFromDate());
        
        healthCareVisitService.createVisitStatus(visitId, appointmentDto.getStatusId());
        
        String calendarId = commonService.getNextSequenceValue("HEALTH_CARE_CALENDAR");
        appointment.setCalendarId(calendarId);
        appointment.setHealthCareVisitId(visitId);
        appointment.setPartyId(appointmentDto.getPartyId()); // Doctor Party ID
        appointment.setPartyIdTo(appointmentDto.getPartyIdTo());// Patient Party ID
        appointment.setDate(appointmentDto.getDate());
        appointment.setTokenNumber(appointmentDto.getTokenNumber());
        appointment.setQueueStatus(appointmentDto.getQueueStatus());
        appointment.setFromDate(appointmentDto.getFromDate());
        appointment.setThruDate(appointmentDto.getFromDate());
        appointment.setAppointmentType(appointmentDto.getAppointmentType());
        appointment.setVisitType(appointmentDto.getVisitType());
        appointment.setDescription(appointmentDto.getDescription());
        appointment.setHasTable(appointmentDto.getHighlightColor());
        appointment.setAppointmentTimezone(appointmentDto.getTimeZone());
               
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

        LocalDateTime localDateTime = LocalDateTime.parse(appointmentDto.getFromDate().toString(), inputFormatter);
        ZoneId userZone = ZoneId.of(appointmentDto.getTimeZone());

        ZonedDateTime userZonedDateTime = localDateTime.atZone(userZone);
        ZonedDateTime utcZonedDateTime = userZonedDateTime.withZoneSameInstant(ZoneId.of("UTC"));
        LocalDateTime utcLocalDateTime = utcZonedDateTime.toLocalDateTime();

        appointment.setFromDateUtcTimestamp(utcLocalDateTime);

        
        

        if(appointmentDto.getAppointmentType().equalsIgnoreCase("Custom")) {
            appointment.setAppointmentDesc(appointmentDto.getAppointmentDesc());
        }
        if(appointmentDto.getQueueStatus().equalsIgnoreCase("InProgress")) {
            healthCareVisitService.completePreviousInProgressAppointments(appointmentDto.getPartyId());
        }
        
        HealthCareCalendar savedAppointment = calendarRepository.save(appointment);
        
        healthCareVisitService.createVisitReason(visitId, appointmentDto.getDescription(), 
                appointmentDto.getAppointmentType(), "Y", appointmentDto.getAppointmentDesc());
        
        // Read the Visit ID from the request body and store follow up table
        String followupVisitId = appointmentDto.getVisitId();
        if (!Utils.isEmpty(followupVisitId) && appointmentDto.getAppointmentType().equalsIgnoreCase("FollowUp")) {
  
            String followupId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_FOLLOW_UP");

            HealthCareVisitFollowUp followUp = new HealthCareVisitFollowUp();
            followUp.setFollowUpId(followupId);
            followUp.setPartyId(appointmentDto.getPartyIdTo());
            followUp.setHealthCareVisitId(followupVisitId);            
            followUp.setFollowUpDate(appointmentDto.getFromDate() != null ? appointmentDto.getFromDate() : null);
            followUp.setCalendarId(savedAppointment.getCalendarId());
            healthCareVisitFollowUpRepository.save(followUp);
            
        }
        
        List<String> specialties = userRepo.findSpecialtyNamesByPartyId(savedAppointment.getPartyId());
        String specialty = specialties.isEmpty() ? null : specialties.get(specialties.size() - 1);
        
        String doctorName = commonService.getFullNameByPartyId(savedAppointment.getPartyId());
        String patientName = commonService.getFullNameByPartyId(savedAppointment.getPartyIdTo());
        
        String appointmentStatus = healthCareVisitStatusRepository.findStatusIdByVisitId(visitId);
        
        // Send appointment create mail
        String patientUserLoginId = userLoginRepo.findOnlyUserLoginId(appointmentDto.getPartyIdTo());
   
        
        LocalDateTime dateAndTime = appointmentDto.getFromDate();
        String appointmentDate  = dateAndTime.toLocalDate().toString();
        String appointmentTime  = dateAndTime.toLocalTime().toString();
        
        String DateAndTime      = appointmentDate+", "+appointmentTime;

        String smsMessage =null;
        String isConfirmationRequire =null;
        
        Optional<UserPhoneDTO> result = userLoginRepo.findUserLoginAndPhoneDetails(appointmentDto.getPartyIdTo());
        if (result.isPresent() && !status) {
            UserPhoneDTO userLogin = result.get();
            String primaryPhone = userLogin.getPrimaryPhone();
            String mobileCountryCode = userLogin.getMobileCountryCode();
            
            String smsPref = userSettingRepository.findByPartyIdAndSettingTypeId(CurrentUserUtils.getParentId(), "smsPref:");
            if (smsPref != null && !smsPref.isBlank()) {
                Map<Integer, Boolean> resultMap = commonService.parsePreference(smsPref);
                try {
                    if (Boolean.TRUE.equals(resultMap.get(0)) && commonService.sentSMSCountryVerification(null)) {
                            smsTemplateGeneratorService.appointmentConfirm(mobileCountryCode, primaryPhone, patientName, doctorName, DateAndTime);
                    }
                }
                catch (Exception e) {
                    smsMessage = "SMS not sent as the limit has been reached";
                }
            } 
            
        }

        
        if(!Utils.isEmpty(patientUserLoginId) && !status) {
            
            String emailPref = userSettingRepository.findByPartyIdAndSettingTypeId(CurrentUserUtils.getParentId(), "EmailPref:");
            Map<Integer, Boolean> resultMap = commonService.parsePreference(emailPref);
                if (Boolean.TRUE.equals(resultMap.get(0))) {
                    String emailStatus = personRepository.findEmailNotification(CurrentUserUtils.getParentId());
                    if(!Utils.isEmpty(emailStatus) && emailStatus.equals("Y")) {
                    String applicationId = commonService.getNextSequenceValue("feedbackId");
                    
                    List<ContactDTO> contactDetails = commonService.getAddressAndSecondaryPhone(savedAppointment.getPartyId());

                    MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
                    mailDetailsDTO.setApplicationId(applicationId);
                    mailDetailsDTO.setPartyIdFrom(appointmentDto.getPartyId());
                    mailDetailsDTO.setPartyIdTo(appointmentDto.getPartyIdTo());
                    mailDetailsDTO.setDoctorName(doctorName);
                    mailDetailsDTO.setPatientName(patientName);
                    mailDetailsDTO.setAppointmentDate(appointmentDate);
                    mailDetailsDTO.setApppintmentTime(appointmentTime);
                    
                    if (!contactDetails.isEmpty()) {
                        mailDetailsDTO.setAddress1(contactDetails.get(0).getAddress1());
                        mailDetailsDTO.setAddress2(contactDetails.get(0).getAddress2());
                        mailDetailsDTO.setCity(contactDetails.get(0).getCity());
                    } else {
                        // Optional: you can set default empty values or handle differently
                        mailDetailsDTO.setAddress1(null);
                        mailDetailsDTO.setAddress2(null);
                        mailDetailsDTO.setCity(null);
                    }

                    
                    if(status) {
                         //Intake form request for the Admin email sending
                        generateTemplateService.appointmentRequestDoctor(mailDetailsDTO);
                    }
                    else {
                        mailDetailsDTO.setToEmail(patientUserLoginId);
                        generateTemplateService.appointmentConfimation(mailDetailsDTO);
                    }
                }
            }
                
        }
        
        
        
        String meetLink = "";
        if(appointmentDto.getVisitType().equals("online")) {
            try {
                meetLink = googleAuthController.createGoogleMeetEvent(savedAppointment);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        String description = "Appointment booked for patient "+ patientName +"(UHID : "+appointmentDto.getPartyIdTo() + ").";
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",appointmentDto.getPartyIdTo(),null, description);
        
        
        return new AppointmentDTO(
                savedAppointment.getCalendarId(),
                savedAppointment.getHealthCareVisitId(),
                savedAppointment.getPartyId(),
                savedAppointment.getPartyIdTo(), 
                savedAppointment.getDate(), 
                savedAppointment.getTokenNumber(),
                savedAppointment.getQueueStatus(),
                savedAppointment.getFromDate(), 
                savedAppointment.getThruDate(),
                savedAppointment.getAppointmentType(), 
                savedAppointment.getAppointmentDesc(),
                savedAppointment.getVisitType(),
                savedAppointment.getDescription(),
                appointmentStatus,
                savedAppointment.getHasTable(),
                doctorName,
                patientName,
                patientUserLoginId,
                specialty,
                savedAppointment.getAppointmentTimezone(),
                meetLink,
                smsMessage,
                isConfirmationRequire
                
        );
    }
    
    @Transactional
    public AppointmentDTO updateAppointment(AppointmentDTO appointmentDto) {
        String calendarId = appointmentDto.getCalendarId();
        String smsMessage=null;
        String isConfirmationRequire=null;
        
        if (calendarId == null || calendarId.isEmpty()) {
            return null;
        }

        return calendarRepository.findById(calendarId).map(existingAppointment -> {
            
            // Update fields
            existingAppointment.setPartyIdTo(appointmentDto.getPartyIdTo());
            existingAppointment.setQueueStatus(appointmentDto.getQueueStatus());
            existingAppointment.setFromDate(appointmentDto.getFromDate());
            existingAppointment.setThruDate(appointmentDto.getThruDate());
            existingAppointment.setAppointmentType(appointmentDto.getAppointmentType());
            existingAppointment.setVisitType(appointmentDto.getVisitType());
            existingAppointment.setDescription(appointmentDto.getDescription());
            existingAppointment.setHasTable(appointmentDto.getHighlightColor());
            
            if(appointmentDto.getAppointmentType().equalsIgnoreCase("Custom")) {
                existingAppointment.setAppointmentDesc(appointmentDto.getAppointmentDesc());
            }
            
            // Save the updated appointment
            HealthCareCalendar savedAppointment = calendarRepository.save(existingAppointment);
            
            String visitId = savedAppointment.getHealthCareVisitId();
            if (visitId != null) {
                healthCareVisitStatusRepository.updateStatusByVisitId(visitId, appointmentDto.getStatusId(), Utils.getSQLTimestamp());
                if (appointmentDto.getQueueStatus().equals("inProgress")) {
                    healthCareVisitService.updateQueueStatus(visitId);
                }
            }
            
            Optional<HealthCareVisitReason> getVisitReason = healthCareVisitReasonRepository.findByVisit_HealthCareVisitId(visitId);
            if (getVisitReason.isPresent()) {
                HealthCareVisitReason healthCareVisitReason = getVisitReason.get();
                healthCareVisitReason.setDescription(appointmentDto.getDescription());
                healthCareVisitReason.setTriage(appointmentDto.getAppointmentType());
                healthCareVisitReasonRepository.save(healthCareVisitReason);
            } else {
                if(!"PATIENT".equalsIgnoreCase(CurrentUserUtils.getRole())) {
                    healthCareVisitService.createVisitReason(visitId, appointmentDto.getDescription(), 
                            appointmentDto.getAppointmentType(), "Y", appointmentDto.getAppointmentDesc());
                }
            }

            String doctorName = commonService.getFullNameByPartyId(savedAppointment.getPartyId());
            String patientName = commonService.getFullNameByPartyId(savedAppointment.getPartyIdTo());
            String patientUserLoginId = userLoginRepo.findOnlyUserLoginId(appointmentDto.getPartyIdTo());

            List<String> specialties = userRepo.findSpecialtyNamesByPartyId(savedAppointment.getPartyId());
            String specialty = specialties.isEmpty() ? null : specialties.get(specialties.size() - 1);
            
            String appointmentStatus = healthCareVisitStatusRepository.findStatusIdByVisitId(savedAppointment.getHealthCareVisitId());

            // Check the Calendar details always the type online if exists remove it.
            List<CalendarEvent> calendarEvent = calendarEventRepository.findByCalendarId(calendarId);
            if (!calendarEvent.isEmpty()) {
                // Delete Calendar Event
                calendarEventRepository.deleteAll(calendarEvent);
            }
            
            String meetLink = "";
            if(appointmentDto.getVisitType().equals("online")) {
                try {
                    meetLink = googleAuthController.createGoogleMeetEvent(savedAppointment);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            String description = "Appointment edited for patient "+ patientName +"(UHID : "+appointmentDto.getPartyIdTo() + ").";
            auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",appointmentDto.getPartyIdTo(),null, description);
            // Return the updated DTO
            return new AppointmentDTO(
                    savedAppointment.getCalendarId(),
                    savedAppointment.getHealthCareVisitId(),
                    savedAppointment.getPartyId(),
                    savedAppointment.getPartyIdTo(),
                    savedAppointment.getDate(),
                    savedAppointment.getTokenNumber(),
                    savedAppointment.getQueueStatus(),
                    savedAppointment.getFromDate(),
                    savedAppointment.getThruDate(),
                    savedAppointment.getAppointmentType(),
                    savedAppointment.getAppointmentDesc(),
                    savedAppointment.getVisitType(),
                    savedAppointment.getDescription(),
                    appointmentStatus,
                    savedAppointment.getHasTable(),
                    doctorName,
                    patientName,
                    patientUserLoginId,
                    specialty,
                    savedAppointment.getAppointmentTimezone(),
                    meetLink,
                    smsMessage,
                    isConfirmationRequire
            );
        }).orElse(null); // Return null or a default AppointmentDTO
    }
    
    @Transactional
    public Map<String, Object> deleteAppointment(AppointmentDTO appointmentDto) throws SmsSendingException, Exception {
        String calendarId = appointmentDto.getCalendarId();
        
        Map<String, Object> response = new HashMap<>();
        
        if (calendarId == null || calendarId.isEmpty()) {
            response.put("success", false);
            response.put("message", "Calendar Id must not be empty.");
            return response;
        }

        Optional<HealthCareCalendar> calendarDetails = calendarRepository.findById(calendarId);
        
        if (calendarDetails.isPresent()) {
            HealthCareCalendar calendar = calendarDetails.get();
            
            if(!Utils.isEmpty(calendar.getHealthCareVisitId())) {
                boolean activeRecordsExist = healthCareValidationService.hasActiveRecords(calendar.getHealthCareVisitId());
                if (activeRecordsExist) {
                    response.put("success", true);
                    response.put("message", "Cannot delete: Active records found for this visit.");
                    return response;
                }
                
                if (patientIntakeFormRequestRepository.existsByHealthCareVisit_HealthCareVisitId(calendar.getHealthCareVisitId())) {
                    patientIntakeFormRequestRepository.deleteByHealthCareVisitId(calendar.getHealthCareVisitId());
                }
                
                // Delete HealthCareVisitStatus, HealthCareVisitReason
                healthCareVisitStatusRepository.deleteByVisitId(calendar.getHealthCareVisitId());

                // Delete HealthCareVisitReason
                healthCareVisitReasonRepository.deleteByVisitId(calendar.getHealthCareVisitId());
            }
            
            List<CalendarEvent> calendarEvent = calendarEventRepository.findByCalendarId(calendarId);
            if (!calendarEvent.isEmpty()) {
                // Delete Calendar Event
                calendarEventRepository.deleteAll(calendarEvent);
            }

            // Delete Health Care Calendar
            calendarRepository.deleteById(calendarId);
            
            if(!Utils.isEmpty(calendar.getHealthCareVisitId())) {
                // Delete Health Care Visit
                healthCareVisitRepository.deleteById(calendar.getHealthCareVisitId());
            }

            String doctorName = commonService.getFullNameByPartyId(calendar.getPartyId());
            String patientName = commonService.getFullNameByPartyId(calendar.getPartyIdTo());
            
            LocalDateTime dateAndTime = calendar.getFromDate();
            String appointmentDate  = dateAndTime.toLocalDate().toString();
            String appointmentTime  = dateAndTime.toLocalTime().toString();
            String DateAndTime      = appointmentDate+", "+appointmentTime;
            
            String userLoginId = userLoginRepo.findOnlyUserLoginId(calendar.getPartyIdTo());
            if (!Utils.isEmpty(userLoginId)) {
                
                String emailPref = userSettingRepository.findByPartyIdAndSettingTypeId(CurrentUserUtils.getParentId(), "EmailPref:");

                Map<Integer, Boolean> resultMap = commonService.parsePreference(emailPref);
                if (Boolean.TRUE.equals(resultMap.get(0))) {
                    String emailStatus = personRepository.findEmailNotification(CurrentUserUtils.getParentId());
                    if(!Utils.isEmpty(emailStatus) && emailStatus.equals("Y")) {
                        String applicationId = commonService.getNextSequenceValue("feedbackId");
        
                        MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
                        mailDetailsDTO.setApplicationId(applicationId);
                        mailDetailsDTO.setPartyIdTo(calendar.getPartyIdTo());
                        mailDetailsDTO.setDoctorName(doctorName);
                        mailDetailsDTO.setPatientName(patientName);
                        mailDetailsDTO.setAppointmentDate(appointmentDate);
                        mailDetailsDTO.setApppintmentTime(appointmentTime);
                        mailDetailsDTO.setToEmail(userLoginId);
        
                        generateTemplateService.appointmentCancelled(mailDetailsDTO);
                    }
                }
            }
            
            Optional<UserPhoneDTO> result = userLoginRepo.findUserLoginAndPhoneDetails(calendar.getPartyIdTo());
            if (result.isPresent()) {
                UserPhoneDTO userLogin = result.get();
                String primaryPhone = userLogin.getPrimaryPhone();
                String mobileCountryCode = userLogin.getMobileCountryCode();
                
                String smsPref = userSettingRepository.findByPartyIdAndSettingTypeId(CurrentUserUtils.getParentId(), "smsPref:");
                    Map<Integer, Boolean> resultMap = commonService.parsePreference(smsPref);
                    try {
                        if (Boolean.TRUE.equals(resultMap.get(1)) && commonService.sentSMSCountryVerification(null)) {
                            smsTemplateGeneratorService.appointmentCancel(mobileCountryCode, primaryPhone, patientName, doctorName, DateAndTime);
                        }
                    }
                    catch (Exception e) {
                        response.put("smsMessage", "SMS not sent as the limit has been reached");
                    }
            }

            String description = "Appointment deleted for patient "+patientName +" (UHID : " + calendar.getPartyIdTo() + ").";
            auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",calendar.getPartyIdTo(),null, description);
              
            response.put("success", true);
            return response;

        } else {
            response.put("success", false);
            response.put("message", "Calendar not found.");
            return response;
        }
    }

    public static String[] getFormattedDateAndTime(Timestamp timestamp) {
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
         
        LocalDateTime dateTime = timestamp.toLocalDateTime();
        String appointmentDate = dateTime.format(dateFormatter);
        String appointmentTime = dateTime.format(timeFormatter);
        
        return new String[]{appointmentDate, appointmentTime};  // Returns both date and time in an array
    }

}

