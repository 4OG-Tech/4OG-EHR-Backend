package com.health.calendar.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.health.calendar.dto.AppointmentQueueDTO;
import com.health.calendar.dto.AppointmentQueueResponseDTO;
import com.health.calendar.repository.AppointmentQueueRepository;
import com.health.calendar.repository.DoctorScheduleRepository;
import com.health.common.repository.HealthCareVisitStatusRepository;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentQueueService {

    private final AppointmentQueueRepository appointmentQueueRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final HealthCareVisitStatusRepository healthCareVisitStatusRepository;

    public AppointmentQueueResponseDTO getAppointmentQueue(String partyId, Pageable pageable) {
        Map<String, Integer> slotTokenMapping = generateSlotMapping(partyId);
        Page<Object[]> rawResults = appointmentQueueRepository.findAppointmentQueue(partyId, pageable);
        List<AppointmentQueueDTO> appointmentList = rawResults.stream()
            .map(row -> mapToPatientDTO(row, slotTokenMapping))
            .toList();
        Page<AppointmentQueueDTO> mappedPage = new PageImpl<>(appointmentList, pageable, rawResults.getTotalElements());
        String defaultTimeSlot = appointmentQueueRepository.findDefaultTimeSlot(partyId);
        return new AppointmentQueueResponseDTO(mappedPage, defaultTimeSlot);
    }

    private AppointmentQueueDTO mapToPatientDTO(Object[] row, Map<String, Integer> slotTokenMapping) {
        String appointmentQueue = Utils.isEmpty(row[0]) ? null : row[0].toString();  // CALENDAR_ID
        String visitId          = Utils.isEmpty(row[1]) ? null : row[1].toString();  // VISIT_ID
        String tokenNo          = Utils.isEmpty(row[2]) ? null : row[2].toString();  // TOKEN_NUMBER
        String patientId        = Utils.isEmpty(row[3]) ? null : row[3].toString();  // PATIENT_ID
        String patientName      = Utils.isEmpty(row[4]) ? null : row[4].toString();  // PATIENT_NAME
        String statusId         = Utils.isEmpty(row[5]) ? fetchStatus( row[1].toString())  : row[5].toString();  // STATUS_ID
        String date             = Utils.isEmpty(row[6]) ? null : row[6].toString();  // DATE
        String appointmentTime  = Utils.isEmpty(row[7]) ? null : row[7].toString();  // APPOINTMENT_TIME
        String queueStatus      = Utils.isEmpty(row[8]) ? fetchStatus( row[0].toString()) : row[8].toString();  // QUEUE_STATUS
        String statusDate       = Utils.isEmpty(row[9]) ? null : row[9].toString();  // STATUS_DATE

        // Generate and update token if missing
        if (Utils.isEmpty(tokenNo) && !Utils.isEmpty(appointmentQueue) && !Utils.isEmpty(appointmentTime)) {
            try {
                // Parse and format to match the key format in slotTokenMapping (i.e., "HH:mm")
                LocalTime parsedTime = LocalTime.parse(appointmentTime); // supports "HH:mm:ss"
                String timeKey = parsedTime.format(DateTimeFormatter.ofPattern("HH:mm")); // trims to "09:00"

                Integer generatedToken = slotTokenMapping.get(timeKey);
                if (generatedToken != null) {
                    appointmentQueueRepository.updateTokenNumberByCalendarId(appointmentQueue, generatedToken);
                    tokenNo = String.valueOf(generatedToken);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new AppointmentQueueDTO(
            appointmentQueue, visitId, tokenNo, patientId,
            patientName, statusId, date, appointmentTime, queueStatus, statusDate
        );
    }

    private Map<String, Integer> generateSlotMapping(String partyId) {
        Map<String, Integer> slotTokenMapping = new HashMap<>();
        List<Object[]> scheduleList = doctorScheduleRepository.findScheduleDetailsByPartyIdAndDate(
            partyId, LocalDate.now());

        int tokenNumber = 1;
        for (Object[] schedule : scheduleList) {
            LocalDateTime fromLocal = (LocalDateTime) schedule[0];
            LocalDateTime thruLocal = (LocalDateTime) schedule[1];
            int defaultTimeSlot = ((Number) schedule[4]).intValue();

            while (fromLocal.isBefore(thruLocal)) {
                String timeKey = fromLocal.toLocalTime().truncatedTo(ChronoUnit.MINUTES).toString(); // "HH:mm"
                slotTokenMapping.put(timeKey, tokenNumber++);
                fromLocal = fromLocal.plus(defaultTimeSlot, ChronoUnit.MINUTES);
            }
        }

        return slotTokenMapping;
    }
    
    private String fetchStatus(String calenderId) {
    	String rawStatus = healthCareVisitStatusRepository.findStatusIdByVisitId(calenderId);
    	 String appointmentStatusText = switch (rawStatus) {
          case "HC_VISIT_IN_PROGRESS" -> "inProgress";
          case "HC_VISIT_SCHEDULED" -> "Waiting";
          case "HC_VISIT_COMPLETED" -> "Completed";
          default -> "Waiting";
      };
		return appointmentStatusText;
    	
    }
    
}
