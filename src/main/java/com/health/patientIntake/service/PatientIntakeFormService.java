package com.health.patientIntake.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.calendar.dto.AppointmentDTO;
import com.health.calendar.dto.AppointmentRequestDTO;
import com.health.calendar.repository.CalendarRepository;
import com.health.calendar.service.CalendarService;
import com.health.common.dto.ProfileImgDTO;
import com.health.common.repository.PartyRelationshipRepository;
import com.health.common.repository.PartySpecialtyRepository;
import com.health.common.repository.PostalAddressRepository;
import com.health.common.service.CommonService;
import com.health.common.service.MongoDBService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.model.entity.HealthCarePatientIntakeRequest;
import com.health.model.entity.PartyRelationship;
import com.health.model.entity.PartyRelationshipType;
import com.health.patient.service.PatientService;
import com.health.patientIntake.dto.PartyDoctorInfoDTO;
import com.health.patientIntake.dto.PatientIntakeFormRequestDTO;
import com.health.patientIntake.dto.PatientIntakeFormSearchDTO;
import com.health.patientIntake.repository.PatientIntakeFormRepository;
import com.health.patientIntake.repository.PatientIntakeFormRequestRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientIntakeFormService {
    
    private final PatientService patientService;
    
    private final PatientIntakeFormRepository patientIntakeFormRepository;
    private final PartySpecialtyRepository partySpecialtyRepository;
    private final UserLoginRepository userLoginRepository;
    private final PartyRelationshipRepository partyRelationshipRepository;
    private final PatientIntakeFormRequestRepository patientIntakeFormRequestRepository;
    private final PostalAddressRepository postalAddressRepository;
    private final CalendarRepository calendarRepository;
    
    private final CalendarService calendarService;
    private final CommonService commonService;
    private final MongoDBService mongoDBService;
    
    public Page<PatientIntakeFormSearchDTO> searchHospital(String searchData, String searchLocation, Pageable pageable) {
    	
    	if(Utils.isEmpty(searchData) && Utils.isEmpty(searchLocation)) {
    		return Page.empty();
    	}
    	
        Page<Object[]> page1 = patientIntakeFormRepository.searchHospital(searchData, searchLocation, pageable);
        return page1.map(this::convertToPatientIntakeFormSearchDTO);
    }


    private PatientIntakeFormSearchDTO convertToPatientIntakeFormSearchDTO(Object[] row) {
        PatientIntakeFormSearchDTO dto = new PatientIntakeFormSearchDTO();
        dto.setPartyIdTo((String) row[0]);
        dto.setPartyIdFrom((String) row[1]);
        dto.setGroupName((String) row[2]);
        dto.setFirstName((String) row[3]);
        dto.setLastName((String) row[4]);
        dto.setPrimaryPhone((String) row[5]);
        dto.setAddress1((String) row[6]);
        dto.setAddress2((String) row[7]);
        dto.setCity((String) row[8]);
        //dto.setGeoName((String) row[9]);
        dto.setPostalCode((String) row[9]);
        //dto.setRoleTypeIdTo((String) row[11]);
        dto.setTitle(Utils.isEmpty(row[10]) ? "" :(String) row[10]);
        dto.setSpeciality(
            partySpecialtyRepository.findSpecialtiesByPartyId((String) row[0])
        );
//        dto.setimage(ProfileImgDTO imageResponse = mongoDBService.getImageById("healthProfileImage", partyId,140,140);)
        dto.setProfileImgDTO(mongoDBService.getImageById("healthProfileImage", (String) row[0],140,140));
        return dto;
    }
    
    public List<PartyDoctorInfoDTO> getHospitalDoctor(String partyIdFrom) {
        List<Object[]> resultList = patientIntakeFormRepository.findDoctorsByHospital(partyIdFrom);
        return resultList.stream().map(this::convertToHospitalDoctorDTO).collect(Collectors.toList());
    }

    private PartyDoctorInfoDTO convertToHospitalDoctorDTO(Object[] row) {
        PartyDoctorInfoDTO dto = new PartyDoctorInfoDTO();
        dto.setPartyIdFrom((String) row[0]);
        dto.setPartyIdTo((String) row[1]);
        dto.setFirstName((String) row[2]);
        dto.setLastName((String) row[3]);
        dto.setRoleTypeIdTo((String) row[4]);

        // Load specialties from another repository using partyIdTo
        List<String> specialties = partySpecialtyRepository.findSpecialtyNamesByPartyIdAndHealthcareType((String) row[1]);

        dto.setSpeciality(specialties);
        return dto;
    }
    
    @Transactional
    public ResponseEntity<Object> savePatientandAppointmentBooking(PatientIntakeFormRequestDTO dto) {
        
        String patientPartyId = null;
        
        if(Utils.isEmpty(dto.getPatientDto().getEmail())) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Email ID Not Found ! ");
        }
        
        if(dto.getType().equals("NEW_PATIENT")) {
            boolean exists = userLoginRepository.existsByUserLoginId(dto.getPatientDto().getEmail());
            if(exists) {
                String partyIdFrom =partyRelationshipRepository.findPartyIdFromByUserLoginId(dto.getPatientDto().getEmail());
                if(partyIdFrom.equals(dto.getPartyIdFrom())) {
                    throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS,"your are already register our plat form so please login again");
                }
                else {
                    //link between other org map
                    patientPartyId = userLoginRepository.findOnlyPartyId(dto.getPatientDto().getEmail());
                    
                    PartyRelationship partyRelationship = new PartyRelationship();
                    partyRelationship.setPartyIdFrom(dto.getPartyIdFrom());
                    
                    partyRelationship.setRoleTypeIdFrom(partyRelationshipRepository.findRoleByPartyId(dto.getPartyIdFrom()));
                    partyRelationship.setRoleTypeIdTo(partyRelationshipRepository.findRoleByPartyId(patientPartyId));
                    partyRelationship.setPartyIdTo(patientPartyId);
                    partyRelationship.setFromDate(Utils.getSQLTimestamp());
                    PartyRelationshipType partyRelationshipType = new PartyRelationshipType();
                    partyRelationshipType.setPartyRelationshipTypeId("GROUP_ROLLUP");
                    partyRelationship.setRelationshipType(partyRelationshipType);
                    partyRelationshipRepository.save(partyRelationship);
                    //next booking the appointment
                }
            }
            else {
                //new Patient creation
                ResponseEntity <Map <String, String>> newPatient  = patientService.savePatientForIntakeRequest(dto.getPatientDto());
                patientPartyId = newPatient.getBody().get("patientPartyId");

            }
            
        }
        else if(dto.getType().equals("EXISTING_PATIENT")) {//Existing Patient
            boolean exisits = userLoginRepository.existsByUserLoginId(dto.getPatientDto().getEmail());
            if(!exisits) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"please change to the new patient account");
            }
            
            patientPartyId = userLoginRepository.findOnlyPartyId(dto.getPatientDto().getEmail());
            
            String partyIdFrom =partyRelationshipRepository.findPartyIdFromByUserLoginId(dto.getPatientDto().getEmail());
            if(!partyIdFrom.equals(dto.getPartyIdFrom())) {
                //link with other org

                PartyRelationship partyRelationship = new PartyRelationship();
                partyRelationship.setPartyIdFrom(dto.getAppointmentDTO().getPartyIdTo());
                partyRelationship.setRoleTypeIdFrom(partyRelationshipRepository.findRoleByPartyId(dto.getAppointmentDTO().getPartyIdTo()));
                partyRelationship.setPartyIdTo(patientPartyId);
                partyRelationship.setFromDate(Utils.getSQLTimestamp());
                PartyRelationshipType partyRelationshipType = new PartyRelationshipType();
                partyRelationshipType.setPartyRelationshipTypeId("GROUP_ROLLUP");
                partyRelationship.setRelationshipType(partyRelationshipType);
                partyRelationshipRepository.save(partyRelationship);
            }
            
        }
        
        
        AppointmentDTO appointmentDTO = dto.getAppointmentDTO();
        if (appointmentDTO == null) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Appointment details are required.");
        }

        // Set partyId to appointment
        appointmentDTO.setPartyIdTo(patientPartyId);
        appointmentDTO.setPartyId(dto.getPatientDto().getPartyId());
       
        //booking Appointment
        AppointmentDTO  appointmentDTO2 =calendarService.createAppointment(dto.getAppointmentDTO(),true);
        
        if(!Utils.isEmpty(appointmentDTO2.getCalendarId())) {
            //update intake form table
            HealthCarePatientIntakeRequest request = new HealthCarePatientIntakeRequest();
            request.setHealthCarePatientIntakeRequestId(commonService.getNextSequenceValue("HEALTH_CARE_PATIENT_INTAKE_REQUEST_ID"));
            request.setHealthCareVisit(commonService.fetchHealthCareVisit(appointmentDTO2.getVisitId()));
            
            request.setPartyIdFrom(dto.getPatientDto().getPartyId());
            request.setDoctorPartyId(appointmentDTO2.getPartyId());
            request.setPatient(commonService.fetchPatient(appointmentDTO2.getPartyIdTo()));
            request.setEmailId(dto.getPatientDto().getEmail());
            request.setDescription(appointmentDTO2.getDescription());
            patientIntakeFormRequestRepository.save(request);
            
        }
        
        return ResponseDTO.gsonResponse(ResponseDTO.success(dto.getType(),ResponseMessage.UPDATE_SUCCESS));
    }
    
    public List<String> searchLocalities(String searchData) {
        if (searchData != null && searchData.trim().isEmpty()) {
            searchData = null;
        }
        return postalAddressRepository.findLocalitiesBySearch(searchData);
    }
    
 //  @Transactional
//    public List<Map<String, Object>> getAppointments(AppointmentRequestDTO request) {
//        List<Map<String, Object>> appointments = calendarService.findAppointments(request);
//        for (Map<String, Object> appointment : appointments) {
//            appointment.remove("appointments");
//            var isWorking = String.valueOf(appointment.get("isWorking"));
//            var allowWebAppointment = String.valueOf(appointment.get("allowWebAppointment"));      
//            if (!"Y".equalsIgnoreCase(isWorking) && !"Y".equalsIgnoreCase(allowWebAppointment)) {
//          	  appointment.put("timeSlots", List.of());
//            } 
//            var bookedList = calendarRepository.findByPartyIdAndDates(request.getPartyId(), request.getDates())
//                    .stream()
//                    .map(appt -> Map.of(
//                        "fromDate", appt.getFromDate(),
//                        "thruDate", appt.getThruDate()
//                    ))
//                    .toList();
//            appointment.put("bookedList", bookedList);
//         }
//        return appointments;
//    }

    @Transactional
    public List<Map<String, Object>> getAppointments(AppointmentRequestDTO request) {
        List<Map<String, Object>> appointments = calendarService.findAppointments(request);

        for (Map<String, Object> appointment : appointments) {
              appointment.remove("appointments");
	          String isWorking = String.valueOf(appointment.get("isWorking"));
	          String allowWebAppointment = String.valueOf(appointment.get("allowWebAppointment"));      
	          if (!"Y".equalsIgnoreCase(isWorking) || !"Y".equalsIgnoreCase(allowWebAppointment)) {
	        	  appointment.put("timeSlots", List.of());
	          } 
        } 
        var bookedList = calendarRepository.findByPartyIdAndDates(request.getPartyId(), request.getDates())
              .stream()
              .map(appt -> Map.of(
                  "fromDate", appt.getFromDate(),
                  "thruDate", appt.getThruDate()
              ))
              .toList();
        appointments.add(Map.of("bookedList", bookedList));

        return appointments;
    }

}
