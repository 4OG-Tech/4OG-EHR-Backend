package com.health.medicalrecord.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.calendar.repository.CalendarRepository;
import com.health.common.repository.HealthCareVisitReasonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.FavouriteVisitReasonDTO;
import com.health.medicalrecord.dto.HealthCareVisitReasonDTO;
import com.health.medicalrecord.dto.HealthCareVisitReasonResponseDTO;
import com.health.medicalrecord.repository.HealthCareClinicalHistoryRepository;
import com.health.medicalrecord.repository.HealthCareVisitReasonAssignRepository;
import com.health.model.entity.HealthCareCalendar;
import com.health.model.entity.HealthCareVisit;
import com.health.model.entity.HealthCareVisitReason;
import com.health.model.entity.HealthCareVisitReasonAssign;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;
import com.health.common.repository.ModuleLabelRepository;

@Service
@RequiredArgsConstructor
public class HealthCareVisitReasonService {
	
    private final HealthCareVisitReasonRepository healthCareVisitReasonRepository;
    private final HealthCareVisitReasonAssignRepository healthCareVisitReasonAssignRepository;
    private final HealthCareClinicalHistoryRepository healthCareClinicalHistoryRepository;
    private final CalendarRepository calendarRepository;
	private final CommonService commonService;
	private final HealthCareVisitService healthCareVisitService;
    private final HealthCareAuditService auditService;
    private final MedicalrecordLabelService medicalrecordLabelService;
    private final ModuleLabelRepository moduleLabelRepository;

    private static final String MODULE_NAME = "Visit-Reason";
    
	@Transactional
	public HealthCareVisitReasonDTO createOrUpdateVisitReason(HealthCareVisitReasonDTO dto) {
	    
		String visitId = dto.getVisitId();
	    boolean status = false;
	    
	    if (Utils.isEmpty(visitId)) {
	        visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
	    }
	    
	    if(Utils.isEmpty(dto.getVisitReasonId())) {
	    	  status = true;
	    }

	    HealthCareVisit visit = new HealthCareVisit();
	    visit.setHealthCareVisitId(visitId);

	    // Try to find an existing record for this visit
	    
	    PageRequest pageRequest = PageRequest.of(0, 1); // only 1 record
	    List<HealthCareVisitReason> results = healthCareVisitReasonRepository.findLatestByVisitIdWithNullFields(visitId, pageRequest);

	    Optional<HealthCareVisitReason> existing = results.stream().findFirst();

	    HealthCareVisitReason reason = existing.orElseGet(() -> {
	        HealthCareVisitReason newReason = new HealthCareVisitReason();
	        newReason.setId(commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON"));
	        newReason.setVisit(visit);
	        return newReason;
	    });

	    String appointmentType = (dto.getAppointmentType() != null && !dto.getAppointmentType().isEmpty())
	        ? dto.getAppointmentType()
	        : null;

	    reason.setDescription(dto.getDescription());
	    reason.setTriage(appointmentType);
	    reason.setHistoryOfPresentIllness(dto.getHistoryOfPresentIllness());
	    reason.setUserFullName(CurrentUserUtils.getFullName());

	    if(appointmentType.equalsIgnoreCase("Custom")) {
	        if (CurrentUserUtils.getPlan().contains("BASIC")) {
	            throw new GlobalException(ResponseMessage.CUSTOM_CODE_RESTRICTED_BY_PLAN);
	        }
        	reason.setTriageDesc(dto.getAppointmentTypeDesc());
        }else {
        	reason.setTriageDesc(null);
        }
	    HealthCareVisitReason saved = healthCareVisitReasonRepository.save(reason);
	    
	    // Check HealthCareCalendar Table to update it.
	    Optional<HealthCareCalendar> healthCareCalendar = calendarRepository.findByVisitId(visitId);
	    if(healthCareCalendar.isPresent()) {
		    HealthCareCalendar appointment = healthCareCalendar.get();
		    String appointmentDescription = dto.getDescription() != null
		            ? dto.getDescription().replaceAll("<[^>]*>", "").trim()
		            : null;
		    appointment.setDescription(appointmentDescription);
		    appointment.setAppointmentType(appointmentType);
		    if(appointmentType.equalsIgnoreCase("Custom")) {
		    	appointment.setAppointmentDesc(dto.getAppointmentTypeDesc());
	        }else {
	        	appointment.setAppointmentDesc(null);
	        }
		    calendarRepository.save(appointment);
	    }
	    
	    HealthCareVisitReasonDTO response = new HealthCareVisitReasonDTO();
	    response.setVisitId(visitId);
	    response.setVisitReasonId(saved.getId());
	    response.setPatientPartyId(dto.getPatientPartyId());
	    response.setAppointmentType(saved.getTriage());
	    response.setAppointmentTypeDesc(saved.getTriageDesc());
	    response.setDescription(saved.getDescription());
	    response.setHistoryOfPresentIllness(saved.getHistoryOfPresentIllness());
	    	    
	    healthCareVisitService.updateVisit(visitId);
	    if(dto.isAddFavourites()) {
	    	FavouriteVisitReasonDTO favouriteVisitReasonDTO = new FavouriteVisitReasonDTO();
			favouriteVisitReasonDTO.setVisitReason(dto.getDescription());
			favouriteVisitReasonDTO.setVisitType(appointmentType);
			if(appointmentType.equalsIgnoreCase("Custom")) {
				favouriteVisitReasonDTO.setVisitTypeDesc(dto.getAppointmentTypeDesc());
	        }
			
			saveFavoriteVisitReason(favouriteVisitReasonDTO , (List<String>) dto.getLabels());
		}
	    
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), saved.getId());

        
	    return response;
	}

//	public List<HealthCareVisitReasonResponseDTO> getVisitReasonsByVisitId(String visitId) {
//	    
//	    PageRequest pageRequest = PageRequest.of(0, 1); // Limit to 1 result
//	    List<HealthCareVisitReasonResponseDTO> results = healthCareVisitReasonRepository.findLatestVisitReasonByHealthCareVisitId(visitId, pageRequest);
//
//	   // Optional<HealthCareVisitReasonResponseDTO> lastRow = results.stream().findFirst();
//
//	    return results.isEmpty() ? Collections.emptyList() : results;
//	    
//        //return healthCareVisitReasonRepository.findVisitReasonByHealthCareVisitId(visitId);
//    }
	
	public List<HealthCareVisitReasonResponseDTO> getVisitReasonsByVisitId(String visitId) {
        PageRequest pageRequest = PageRequest.of(0, 1);
        List<HealthCareVisitReasonResponseDTO> results = healthCareVisitReasonRepository
                .findLatestVisitReasonByHealthCareVisitId(visitId, pageRequest);

        if (results.isEmpty()) {
            return Collections.emptyList();
        }

        HealthCareVisitReasonResponseDTO dto = results.get(0);

        if (dto.getHistoryOfPresentIllness() == null || dto.getHistoryOfPresentIllness().trim().isEmpty()) {
            List<Object[]> clinicalHistoryRows = healthCareClinicalHistoryRepository
                    .findClinicalHistoryByVisitId(visitId); 

            if (!clinicalHistoryRows.isEmpty()) {
                Object[] row = clinicalHistoryRows.get(0); 
                String fallbackHpi = (String) row[4]; 
                dto.setHistoryOfPresentIllness(fallbackHpi);
            }
        }
         Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getVisitReasonId(), "VISIT_REASON");
         dto.setLabels(labLabels);
        return List.of(dto);
    }
	
	public ResponseDTO<Object> deleteVisitReason(String healthCareVisitReasonId) {
	    if (Utils.isEmpty(healthCareVisitReasonId)) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Visit Reason ID is required.");
	    else if(!healthCareVisitReasonRepository.existsById(healthCareVisitReasonId)) 
	    	throw new GlobalException(ResponseMessage.NOT_FOUND, "Visit Reason data not found with ID: " + healthCareVisitReasonId);
	    
	    String visitId = "";
        String patientPartyId = "";
	    List<Object[]> results = healthCareVisitReasonRepository.findVisitsByVisitReasonId(healthCareVisitReasonId);
	    for (Object[] row : results) {
	        visitId = (String) row[0];
	        patientPartyId = (String) row[1];
	    }
	    
	    healthCareVisitReasonRepository.deleteById(healthCareVisitReasonId);
	    auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, healthCareVisitReasonId);

	    return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
	}
	
	//favourite
	
	@Transactional
	public ResponseEntity<Object> saveFavoriteVisitReason(FavouriteVisitReasonDTO dto , List<String> labels) {

	    String doctorPartyId = CurrentUserUtils.getPartyId();
	    String visitReasonId = dto.getVisitReasonAssignId();
	    boolean isNew = Utils.isEmpty(visitReasonId);

	    // Prepare values for check
	    String triage = Utils.isEmpty(dto.getVisitType()) ? "" : dto.getVisitType().trim();
	    String triageDesc = "Custom".equalsIgnoreCase(triage) && !Utils.isEmpty(dto.getVisitTypeDesc()) ? dto.getVisitTypeDesc().trim()
	    					: null;
	    if("Custom".equalsIgnoreCase(triage)) {
	    	 if (CurrentUserUtils.getPlan().contains("BASIC")) {
	             throw new GlobalException(ResponseMessage.CUSTOM_CODE_RESTRICTED_BY_PLAN);
	         }
	    }
	   
	    HealthCareVisitReasonAssign assign;
	    String generatedId = visitReasonId;

	    if (isNew) {
	        assign = new HealthCareVisitReasonAssign();
	        generatedId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON_ASSIGN");
	        assign.setId(generatedId);
	        assign.setDoctorPartyId(doctorPartyId);
	    } else {
	        assign = healthCareVisitReasonAssignRepository.findById(visitReasonId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Data not found with this ID: " + visitReasonId));
	    }

	    // Set fields
	    assign.setVisitReason(dto.getVisitReason());
	    assign.setTriage(triage);
	    assign.setTriageDesc(triageDesc);

	    healthCareVisitReasonAssignRepository.save(assign);
	    
	    medicalrecordLabelService.saveLabels(assign.getId(), "VISIT_REASON", labels);

	    if(isNew) {
	    	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
	    	return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.SAVE_SUCCESS));
	    } else {
	    	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
	    	return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
	    }
	   
	}	
	public List<FavouriteVisitReasonDTO> getFavouriteVisitReasons(String search , String labels) {
	    String role = CurrentUserUtils.getRole();
	    String partyId = CurrentUserUtils.getPartyId();
	    String parentPartyId = CurrentUserUtils.getGrandParentId();
	
	    List<String> doctorPartyIds =  AppConstants.OWNER_ROLES.contains(role)
	            ? List.of(partyId)
	            : List.of(parentPartyId, partyId);
	
	    if(Utils.isEmpty(labels)) {
	    	List<HealthCareVisitReasonAssign> visitReasonAssignList = healthCareVisitReasonAssignRepository.findFavouriteVisitReason(doctorPartyIds, search);
	    	
		    return visitReasonAssignList.stream().map(vr -> {
		        FavouriteVisitReasonDTO dto = new FavouriteVisitReasonDTO();
		        dto.setVisitReasonAssignId(vr.getId());
		        dto.setVisitReason(vr.getVisitReason());
		        dto.setVisitType(vr.getTriage());
		        dto.setVisitTypeDesc(vr.getTriageDesc());
		        dto.setDataFrom(
		        		AppConstants.OWNER_ROLES.contains(role)
		                ? null
		                : vr.getDoctorPartyId().equals(parentPartyId) ?  AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE
		        );
		        return dto;
		    }).collect(Collectors.toList());
        }else {
        	List<HealthCareVisitReasonAssign> visitReasonAssignList = healthCareVisitReasonAssignRepository.findFavouriteLabelsVisitReason(doctorPartyIds , labels);
        	
    	    return visitReasonAssignList.stream().map(vr -> {
    	        FavouriteVisitReasonDTO dto = new FavouriteVisitReasonDTO();
    	        dto.setVisitReasonAssignId(vr.getId());
    	        dto.setVisitReason(vr.getVisitReason());
    	        dto.setVisitType(vr.getTriage());
    	        dto.setVisitTypeDesc(vr.getTriageDesc());
    	        dto.setDataFrom(
    	        		AppConstants.OWNER_ROLES.contains(role)
    	                ? null
    	                : vr.getDoctorPartyId().equals(parentPartyId) ?  AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE
    	        );
    	        return dto;
    	    }).collect(Collectors.toList());
        }

//	    List<HealthCareVisitReasonAssign> visitReasonAssignList = healthCareVisitReasonAssignRepository.findFavouriteVisitReason(doctorPartyIds, search , labels);
//	
//	    return visitReasonAssignList.stream().map(vr -> {
//	        FavouriteVisitReasonDTO dto = new FavouriteVisitReasonDTO();
//	        dto.setVisitReasonAssignId(vr.getId());
//	        dto.setVisitReason(vr.getVisitReason());
//	        dto.setVisitType(vr.getTriage());
//	        dto.setVisitTypeDesc(vr.getTriageDesc());
//	        dto.setDataFrom(
//	        		AppConstants.OWNER_ROLES.contains(role)
//	                ? null
//	                : vr.getDoctorPartyId().equals(parentPartyId) ?  AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE
//	        );
//	        return dto;
//	    }).collect(Collectors.toList());
	}
	

	@Transactional
	public ResponseEntity<Object> deleteFavoriteVisitReason(FavouriteVisitReasonDTO dto) {

	    if (Utils.isEmpty(dto.getVisitReasonAssignIds())) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit Reason Assign IDs are missing.");

	    List<HealthCareVisitReasonAssign> existingRecords = healthCareVisitReasonAssignRepository.findAllById(dto.getVisitReasonAssignIds());

	    if (existingRecords.isEmpty()) 
	        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Visit Reason Assign records found.");

	    Set<String> foundIds = existingRecords.stream().map(HealthCareVisitReasonAssign::getId).collect(Collectors.toSet());
	    List<String> invalidIds = dto.getVisitReasonAssignIds().stream().filter(id -> !foundIds.contains(id)).toList();
	    healthCareVisitReasonAssignRepository.deleteAllById(foundIds);
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedVisitReasonAssignIds", foundIds);
	    response.put("invalidVisitReasonAssignIds", invalidIds);

	    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);
	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}


}
