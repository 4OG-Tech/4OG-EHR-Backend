package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareDeliveryDTO;
import com.health.medicalrecord.dto.HealthCareDeliveryNoteAssignDTO;
import com.health.medicalrecord.repository.HealthCareDeliveryNoteAssignRepository;
import com.health.medicalrecord.repository.HealthCareDeliveryRepository;
import com.health.model.entity.HealthCareDelivery;
import com.health.model.entity.HealthCareDeliveryNoteAssign;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import com.health.common.repository.ModuleLabelRepository;

@Service
@RequiredArgsConstructor
public class HealthCareDeliveryService {
	
	private final CommonService commonService;
	private final HealthCareVisitService healthCareVisitService;
	private final HealthCareAuditService auditService;
	private final HealthCareVisitService visitService;
	
	
	private final HealthCareDeliveryRepository healthCareDeliveryRepository;
	private final HealthCareDeliveryNoteAssignRepository healthCareDeliveryNoteAssignRepository;
	private final MedicalrecordLabelService medicalrecordLabelService;
	private final ModuleLabelRepository moduleLabelRepository;
	
	
	private static final String MODULE_NAME="Note";
	
	public List<HealthCareDeliveryDTO> getDeliveryNotes(String healthCareVisitId) {
	    List<Object[]> rows = healthCareDeliveryRepository.findDeliveryNotesByVisitId(healthCareVisitId);

	    List<HealthCareDeliveryDTO> result = new ArrayList<>();

	    for (Object[] row : rows) {
	        HealthCareDeliveryDTO dto = new HealthCareDeliveryDTO();
	        dto.setHealthCareDeliveryId(String.valueOf(row[0]));
	        dto.setHealthCareVisitId(String.valueOf(row[1]));
	        dto.setPatientPartyId(String.valueOf(row[2]));
	        dto.setDeliveryNotes(String.valueOf(row[3]));
	        dto.setCreatedStamp(String.valueOf(row[4]));
	        dto.setLastUpdatedStamp(String.valueOf(row[5]));
	        dto.setUserFullName(String.valueOf(row[6]));
	        Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(dto.getHealthCareDeliveryId(), "DELIVERY_NOTES");
	        dto.setLabels(labLabels);
	        result.add(dto);
	    }

	    return result;
	}
	
	public List<HealthCareDeliveryDTO> getHistoryDeliveryNotes(String patientPartyId) {
		
	    List<Object[]> rows = healthCareDeliveryRepository.findDeliveryNotesByPatientPartyId(patientPartyId);

	    List<HealthCareDeliveryDTO> result = new ArrayList<>();

	    for (Object[] row : rows) {
	        HealthCareDeliveryDTO dto = new HealthCareDeliveryDTO();
	        dto.setHealthCareDeliveryId(String.valueOf(row[0]));
	        dto.setHealthCareVisitId(String.valueOf(row[1]));
	        dto.setPatientPartyId(String.valueOf(row[2]));
	        dto.setDeliveryNotes(String.valueOf(row[3]));
	        result.add(dto);
	    }

	    return result;
	}
	
	public ResponseEntity<Map<String, Object>> getHistoryDeliveryNotes(String patientPartyId,String visitId, String search, Pageable pageable) {
	    
	    if (Utils.isEmpty(patientPartyId)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Patient ID is missing or invalid.");
	    }

	    Page<Object[]> pageData = healthCareDeliveryRepository.searchDeliveryNotesByPatientPartyId(patientPartyId,visitId, search, pageable);
	    Page<HealthCareDeliveryDTO> mappedPage = pageData.map(this::convertToDTO);

	    return Utils.buildPaginatedResponse("deliveryNotes", mappedPage);
	}

	private HealthCareDeliveryDTO convertToDTO(Object[] row) {
	    HealthCareDeliveryDTO dto = new HealthCareDeliveryDTO();
	    dto.setHealthCareDeliveryId(String.valueOf(row[0]));
	    dto.setHealthCareVisitId(String.valueOf(row[1]));
	    dto.setPatientPartyId(String.valueOf(row[2]));
	    dto.setDeliveryNotes(String.valueOf(row[3]));
	    return dto;
	}
	
	@Transactional
    public ResponseEntity<Object> saveDeliveryNotes(HealthCareDeliveryDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
    	String deliveryId = dto.getHealthCareDeliveryId();
    	String patientPartyId = dto.getPatientPartyId();
    	boolean status = false;
    	
    	
		if(Utils.isEmpty(deliveryId)) {
			deliveryId="";
		}
    	
       	if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
       	
       	HealthCareDelivery deliveryNotes = new HealthCareDelivery();
       	
 	    Optional<HealthCareDelivery> optionalDeliveryNotes = healthCareDeliveryRepository.findById(deliveryId);
        if(optionalDeliveryNotes.isPresent()) {
        	deliveryNotes = optionalDeliveryNotes.get();
          }
        else{
        	deliveryId = commonService.getNextSequenceValue("HEALTH_CARE_DELIVERY");
        	deliveryNotes.setId(deliveryId);
     	    status = true;
         }
        
        deliveryNotes.setHealthCareVisitId(visitId);
        deliveryNotes.setPatientId(patientPartyId);
        deliveryNotes.setDeliveryNotes(dto.getDeliveryNotes());
        deliveryNotes.setFromDate(Utils.getSQLTimestamp());
        deliveryNotes.setUserType(commonService.getUserType(CurrentUserUtils.getRole()));
        deliveryNotes.setUserFullName(CurrentUserUtils.getFullName());
        
        healthCareDeliveryRepository.save(deliveryNotes);
        
        visitService.updateVisit(visitId);
        
        dto.setHealthCareVisitId(visitId);
        dto.setHealthCareDeliveryId(deliveryId);
        
        if(dto.isAddFavourites()) {
        	HealthCareDeliveryNoteAssignDTO healthCareDeliveryNoteAssignDTO = new HealthCareDeliveryNoteAssignDTO();
        	healthCareDeliveryNoteAssignDTO.setDeliveryNotes(dto.getDeliveryNotes());
        	
        	saveFavouriteDeliveryNotes(healthCareDeliveryNoteAssignDTO);
        	
            List<String> labels = dto.getDeliverylabels();
	        
        	medicalrecordLabelService.saveLabels(healthCareDeliveryNoteAssignDTO.getHealthCareDeliveryNoteAssignId(), "DELIVERY_NOTES", labels);
        }
        
        // Build audit log
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), deliveryId);

        if(status) {
         	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
         }
         else {
         	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
         }
		
	}
	
	
	public List<HealthCareDeliveryNoteAssignDTO> getDeliveryNoteAssigns(String search , String labels) {
		String role = CurrentUserUtils.getRole();
	    String partyId = CurrentUserUtils.getPartyId();
	    String parentPartyId = CurrentUserUtils.getGrandParentId();

	    List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role)
	            ? List.of(partyId)
	            : List.of(parentPartyId, partyId);
        if(Utils.isEmpty(labels)) {
        	List<Object[]> rows = healthCareDeliveryNoteAssignRepository
        	        .findFavoriteDeliveryNotesWithSearch(doctorPartyIds, search);

        	    return rows.stream()
        	               .map(this::mapToDeliveryNoteAssignDTO)
        	               .collect(Collectors.toList());
        }else {
        	List<Object[]> rows = healthCareDeliveryNoteAssignRepository
        	        .findFavoriteDeliveryNotesLabelsWithSearch(doctorPartyIds , labels);

        	    return rows.stream()
        	               .map(this::mapToDeliveryNoteAssignDTO)
        	               .collect(Collectors.toList());
        }
	}

	private HealthCareDeliveryNoteAssignDTO mapToDeliveryNoteAssignDTO(Object[] row) {
	    String role = CurrentUserUtils.getRole();
	    String parentPartyId = CurrentUserUtils.getGrandParentId();
	    String doctorPartyIdInRow = (String) row[2];

	    HealthCareDeliveryNoteAssignDTO dto = new HealthCareDeliveryNoteAssignDTO();
	    dto.setHealthCareDeliveryNoteAssignId((String) row[0]);
	    dto.setDeliveryNotes((String) row[1]);
	    dto.setDataFrom(
        		AppConstants.OWNER_ROLES.contains(role)
                ? null
                :doctorPartyIdInRow.equals(parentPartyId) ?  AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE
        );
	    return dto;
	}


	
   public  ResponseEntity<Object> saveFavouriteDeliveryNotes(HealthCareDeliveryNoteAssignDTO dto) {
		
		String deliveryNoteAssignId = dto.getHealthCareDeliveryNoteAssignId();
		boolean status = false;
		
		if(Utils.isEmpty(deliveryNoteAssignId)) {
			deliveryNoteAssignId ="";
		}
		
		HealthCareDeliveryNoteAssign deliveryNoteAssign = new HealthCareDeliveryNoteAssign();
		Optional<HealthCareDeliveryNoteAssign> optionalDeliveryNoteAssign = healthCareDeliveryNoteAssignRepository.findById(deliveryNoteAssignId);
        if(optionalDeliveryNoteAssign.isPresent()) {
        	deliveryNoteAssign = optionalDeliveryNoteAssign.get();
        }
        else{
        	deliveryNoteAssignId = commonService.getNextSequenceValue("HEALTH_CARE_DELIVERY_NOTE_ASSIGN");
        	deliveryNoteAssign.setHealthCareDeliveryNoteAssignId(deliveryNoteAssignId);
        	status = true;
        }
        
        deliveryNoteAssign.setDoctor(commonService.fetchPartyId(CurrentUserUtils.getPartyId()));
        deliveryNoteAssign.setDeliveryNotes(dto.getDeliveryNotes());
		
        healthCareDeliveryNoteAssignRepository.save(deliveryNoteAssign);
        dto.setHealthCareDeliveryNoteAssignId(deliveryNoteAssignId);
		
        if(status) {
        	//Audit Log
        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
         	return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
         } else {
        	//Audit Log
        	 String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
        	 auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
         	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
         }
		
	}

		@Transactional
		public ResponseDTO<Object> deleteDeliveryNotes(String deliveryNotesId) {
			
			if (Utils.isEmpty(deliveryNotesId)) {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Delivery Notes ID is missing or invalid.");
		    }
			
			
			HealthCareDelivery deliveryNotes = healthCareDeliveryRepository.findById(deliveryNotesId)
		            .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Delivery Notes not found for the provided ID."));
		
			String visitId = deliveryNotes.getHealthCareVisitId();
			String patientPartyId = deliveryNotes.getPatient().getPartyId();			
			healthCareDeliveryRepository.delete(deliveryNotes);
			
			visitService.updateVisit(visitId);
			
	        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, deliveryNotesId);
			
			return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
			
		}
		
		@Transactional
	    public ResponseDTO<Object> deleteFavouriteDeliveryNotes(HealthCareDeliveryNoteAssignDTO dto) {
			List<String> idsToDelete = dto.getHealthCareDeliveryNoteAssignIds();

		    if (Utils.isEmpty(idsToDelete)) 
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Delivery Notes Assign ID is missing or invalid.");

		    List<HealthCareDeliveryNoteAssign> entities = healthCareDeliveryNoteAssignRepository.findAllById(idsToDelete);
		    if (Utils.isEmpty(entities)) 
		        throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Delivery Notes found for the provided IDs.");
		    
		    Set<String> foundIds = entities.stream().map(HealthCareDeliveryNoteAssign::getHealthCareDeliveryNoteAssignId).collect(Collectors.toSet());
		    List<String> invalidIds = idsToDelete.stream().filter(id -> !foundIds.contains(id)).toList();

		    healthCareDeliveryNoteAssignRepository.deleteAllById(foundIds);

		    Map<String, Object> response = new HashMap<>();
		    response.put("deletedDeliveryNoteAssignIds", foundIds);
		    response.put("invalidDeliveryNoteAssignIds", invalidIds);
		    

		    //Audit Log
		    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
		    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

		    return ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE);
		}
	
}
