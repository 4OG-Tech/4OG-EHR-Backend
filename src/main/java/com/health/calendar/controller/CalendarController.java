package com.health.calendar.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.health.calendar.dto.AcceptAppointmentDTO;
import com.health.calendar.dto.AppointmentDTO;
import com.health.calendar.dto.AppointmentQueueResponseDTO;
import com.health.calendar.dto.AppointmentRequestDTO;
import com.health.calendar.dto.AppointmentVisitDTO;
import com.health.calendar.dto.DoctorScheduleDTO;
import com.health.calendar.service.AppointmentQueueService;
import com.health.calendar.service.AppointmentVisitService;
import com.health.calendar.service.CalendarService;
import com.health.calendar.service.DoctorScheduleService;
import com.health.common.service.HealthCareVisitService;
import com.health.exception.SmsSendingException;
import com.health.util.CurrentUserUtils;

import jakarta.validation.Valid;

import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/appointments")
public class CalendarController {

   private final CalendarService calendarService;
   private final DoctorScheduleService doctorAvailabilityService; 
   private final AppointmentVisitService appointmentVisitService;
   private final AppointmentQueueService appointmentQueueService;
   private final HealthCareVisitService healthCareVisitService;

   @PostMapping("/list")
   public ResponseEntity<List<Map<String, Object>>> getAppointments(@RequestBody AppointmentRequestDTO request) {
       List<Map<String, Object>> appointments = calendarService.findAppointments(request);
       return ResponseEntity.ok(appointments);
   }
   
    @PostMapping()
    public ResponseEntity<AppointmentDTO> createAppointment(@Valid @RequestBody AppointmentDTO appointmentDTO) {
        
        AppointmentDTO createdAppointment;
        if("PATIENT".equalsIgnoreCase(CurrentUserUtils.getRole())) {
            createdAppointment = calendarService.createAppointmentByPatient(appointmentDTO);
        }else {
            createdAppointment = calendarService.createAppointment(appointmentDTO,false);
        }
        
        return ResponseEntity.ok(createdAppointment);
    }

    @PutMapping()
    public ResponseEntity<AppointmentDTO> updateAppointment(@Valid @RequestBody AppointmentDTO appointmentDTO) {
        AppointmentDTO updatedAppointment = calendarService.updateAppointment(appointmentDTO);
        return ResponseEntity.ok(updatedAppointment);
    }
    
    @PutMapping("/accept")
    public ResponseEntity<AcceptAppointmentDTO> acceptAppointment(@Valid @RequestBody AcceptAppointmentDTO appointmentDTO) {
        AcceptAppointmentDTO acceptedAppointment = calendarService.AcceptAppointmentByDoctor(appointmentDTO);
        return ResponseEntity.ok(acceptedAppointment);
    }
    
    @DeleteMapping()
    public ResponseEntity<Map<String, Object>> deleteAppointment(@RequestBody AppointmentDTO appointmentDTO) throws SmsSendingException, Exception {
        if (!StringUtils.hasText(appointmentDTO.getCalendarId())) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "error", "calendarId is required for deletion"
            ));
        }

        Map<String, Object> result = calendarService.deleteAppointment(appointmentDTO);

        boolean success = (boolean) result.getOrDefault("success", false);
        String message = (String) result.get("message");
        String smsMessage = (String) result.get("smsMessage") != null ?  (String) result.get("smsMessage") : "" ;

        if (success) {
            if (message != null && message.contains("Active records found")) {
                return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Cannot delete: Active records found for this visit.",
                    "smsMessage", smsMessage
                ));
            } else {
                return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Appointment deleted successfully",
                    "smsMessage", smsMessage
                ));
            }
        } else {
            return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "error", message,
                "smsMessage", smsMessage  // Include this if you want to always show SMS status
            ));
        }
    }

    
    // CRUD Doctor Schedule
    private ResponseEntity<List<DoctorScheduleDTO>> handleDoctorAvailability(DoctorScheduleDTO doctorAvailabilityDTO) {
        boolean success = doctorAvailabilityService.saveOrUpdateAvailability(doctorAvailabilityDTO);
        List<DoctorScheduleDTO> doctorSchedule = success ? doctorAvailabilityService.getDoctorSchedule(doctorAvailabilityDTO) : new ArrayList<>();
        return ResponseEntity.ok(doctorSchedule);
    }

    @PostMapping("/doctor/availability")
    public ResponseEntity<List<DoctorScheduleDTO>> storeDoctorAvailability(@RequestBody DoctorScheduleDTO doctorAvailabilityDTO) {
        return handleDoctorAvailability(doctorAvailabilityDTO);
    }

    @PutMapping("/doctor/availability")
    public ResponseEntity<List<DoctorScheduleDTO>> updateDoctorAvailability(@RequestBody DoctorScheduleDTO doctorAvailabilityDTO) {
        return handleDoctorAvailability(doctorAvailabilityDTO);
    }
    
    
    @GetMapping("/visit")
	  public ResponseEntity<Page<AppointmentVisitDTO>> getHealthCareVisits(
	         // @RequestParam("partyId") String partyId,
	          @RequestParam(name = "patientSearch", required = false) String patientSearch,
	          @RequestParam(name = "doctorSearch", required = false) String doctorSearch,
	          @RequestParam(name = "dateFilter", required = false) String dateFilter,
	          @RequestParam(name = "customFromDate", required = false) String customFromDate,
	          @RequestParam(name = "customEndDate", required = false) String customEndDate,
	          @RequestParam(name = "page", defaultValue = "0") int page,
	          @RequestParam(name = "size", defaultValue = "10") int size) {
		  
      Page<AppointmentVisitDTO> result = appointmentVisitService.searchVisits(patientSearch, doctorSearch, dateFilter,customFromDate,customEndDate,page, size);
      return ResponseEntity.ok(result);
	  }
	  
	  @GetMapping("/queue")
	  public ResponseEntity<AppointmentQueueResponseDTO>  getAppointmentQueue(
	          @RequestParam(name = "partyId") String partyId,
	          @PageableDefault(size = 10) Pageable pageable) {
      return ResponseEntity.ok(appointmentQueueService.getAppointmentQueue(partyId, pageable));
	  }
	  
	  @PutMapping("/visit/ehr")
	  public void updateVisitStatus(@RequestParam(name = "visitId") String visitId) {
	      healthCareVisitService.updateVisitStatus(visitId);
	  }


}
