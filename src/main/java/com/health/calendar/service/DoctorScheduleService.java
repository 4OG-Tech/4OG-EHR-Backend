package com.health.calendar.service;

import com.health.calendar.dto.DoctorScheduleDTO;
import com.health.calendar.dto.TimeSlotDTO;
import com.health.calendar.dto.TimeSlotOutput;
import com.health.model.entity.DoctorDate;
import com.health.model.entity.DoctorDateIdCK;
import com.health.model.entity.DoctorDateSchedule;
import com.health.model.entity.DoctorDateScheduleIdCK;
import com.health.util.CurrentUserUtils;

import com.health.calendar.repository.DoctorAvailabilityRepository;
import com.health.calendar.repository.DoctorScheduleRepository;
import com.health.common.service.UserSettingService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorScheduleService {

    private final DoctorAvailabilityRepository doctorAvailabilityRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final UserSettingService userSettingService;

    ObjectMapper objectMapper = new ObjectMapper();


    public boolean saveOrUpdateAvailability(DoctorScheduleDTO dto) {
            DoctorDateIdCK doctorDateId = new DoctorDateIdCK();
            doctorDateId.setPartyId(dto.getPartyId());
            doctorDateId.setDate(dto.getDate());
            
            // Create entity and set composite key
            DoctorDate availability = doctorAvailabilityRepository.findById(doctorDateId).orElse(new DoctorDate());
            availability.setId(doctorDateId); // Set composite key
            availability.setIsWorking(dto.getIsWorking());

            //Save (Insert or Update)
            doctorAvailabilityRepository.save(availability);
            
            //Delete existing records for partyId and date
            doctorScheduleRepository.deleteByPartyIdAndDate(dto.getPartyId(), dto.getDate());
            
            // If doctor is working (isWorking = "Y"), save new time slots
            if ("Y".equals(dto.getIsWorking())) {
                 // Save data in DOCTOR_DATE_SCHEDULE table
                List<TimeSlotDTO> timeSlots = dto.getTimes();
                for (TimeSlotDTO timeSlot : timeSlots) {
                    DoctorDateScheduleIdCK doctorDateScheduleId = new DoctorDateScheduleIdCK();
                    doctorDateScheduleId.setPartyId(dto.getPartyId());
                    doctorDateScheduleId.setDate(dto.getDate());
                    doctorDateScheduleId.setFromTime(timeSlot.getFromTime()); // Set fromTime from list

                    DoctorDateSchedule doctorDateSchedule = new DoctorDateSchedule();
                    doctorDateSchedule.setId(doctorDateScheduleId);
                    doctorDateSchedule.setThruTime(timeSlot.getThruTime()); // Set thruTime from list
                    doctorDateSchedule.setDefaultTimeSlot(dto.getDefaultTimeSlot());
                    doctorDateSchedule.setAllowWebAppointment(dto.getAllowWebAppointment());
                    doctorDateSchedule.setConfirmationRequire(dto.getConfirmationRequire());

                    doctorScheduleRepository.save(doctorDateSchedule);
                }
            }

            // Store the default doctor schedule
            if (dto.getSelectedDays() != null && !dto.getSelectedDays().isEmpty()) {
                try {
                    saveDoctorSchedule(dto, dto.getPartyId());
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            }
            
            return true;
    }
    
    public void saveDoctorSchedule(DoctorScheduleDTO doctorScheduleDTO, String selectedUserPartyId) throws JsonProcessingException {
        Map<String, List<TimeSlotDTO>> scheduleMap = new HashMap<>();
        
        if (doctorScheduleDTO.getSelectedDays() != null && !doctorScheduleDTO.getSelectedDays().isEmpty()
                && doctorScheduleDTO.getTimes() != null && !doctorScheduleDTO.getTimes().isEmpty()) {
        
            for (String day : doctorScheduleDTO.getSelectedDays()) {
                List<TimeSlotDTO> daySlots = new ArrayList<>();
                for (TimeSlotDTO slot : doctorScheduleDTO.getTimes()) {
                    daySlots.add(new TimeSlotDTO(slot.getFromTime(), 
                            slot.getThruTime(),
                            doctorScheduleDTO.getDefaultTimeSlot(), 
                            doctorScheduleDTO.getIsWorking(),
                            doctorScheduleDTO.getSelectedDays()));
                }
                scheduleMap.put(day, daySlots);                
            }
        }        
                
        ZoneId zoneId = ZoneId.of(CurrentUserUtils.getTimeZone());
        Map<String, List<TimeSlotOutput>> outputMap = new HashMap<>();

        for (Map.Entry<String, List<TimeSlotDTO>> entry : scheduleMap.entrySet()) {
            List<TimeSlotOutput> transformed = entry.getValue().stream()
                .map(dto -> new TimeSlotOutput(dto, zoneId))
                .collect(Collectors.toList());
            outputMap.put(entry.getKey(), transformed);
        }

        ObjectMapper mapper = new ObjectMapper();
        String scheduleJson = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(outputMap);

        Map<String, String> settingsMap = new HashMap<>();
        settingsMap.put("doctor-schedule", scheduleJson);
        userSettingService.saveOrUpdateSettings(settingsMap, selectedUserPartyId);
        
    }

    public List<DoctorScheduleDTO> getDoctorSchedule(DoctorScheduleDTO dto) {

        // Fetch schedules from DB
        List<DoctorDateSchedule> schedules = doctorScheduleRepository.findByPartyIdAndDate(dto.getPartyId(), dto.getDate());

        // Group by partyId and date
        Map<String, DoctorScheduleDTO> groupedMap = new HashMap<>();
        
        for (DoctorDateSchedule schedule : schedules) {
            String key = schedule.getId().getPartyId() + "-" + schedule.getId().getDate();
            
            // If this partyId-date combination doesn't exist, create a new DTO
            groupedMap.putIfAbsent(key, new DoctorScheduleDTO(
                schedule.getId().getPartyId(),
                schedule.getId().getDate(),
                schedule.getDoctorDate() != null ? schedule.getDoctorDate().getIsWorking() : "N",
                schedule.getDefaultTimeSlot(),
                schedule.getAllowWebAppointment(),
                schedule.getConfirmationRequire(),
                dto.getSelectedDays(),
                new ArrayList<>()
            ));
            
         // Retrieve the existing DoctorScheduleDTO
            DoctorScheduleDTO doctorScheduleDTO = groupedMap.get(key);

            // Add timeslot details
            TimeSlotDTO timeSlotDTO = new TimeSlotDTO();
            timeSlotDTO.setFromTime(schedule.getId().getFromTime());
            timeSlotDTO.setThruTime(schedule.getThruTime());

            doctorScheduleDTO.getTimes().add(timeSlotDTO);

        }

        // Convert map values to a list
        return new ArrayList<>(groupedMap.values());
    }

}
