package com.health.medicalrecord.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.calendar.service.CalendarService;
import com.health.common.repository.HealthCareVisitReasonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.ImplantableDeviceRequestDTO;
import com.health.medicalrecord.dto.ImplantableDeviceResponseDTO;
import com.health.medicalrecord.repository.HealthCareImplantableDevicesRepository;
import com.health.model.entity.HealthCareImplantableDevices;
import com.health.model.entity.HealthCareVisit;
import com.health.model.entity.HealthCareVisitReason;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareImplantableDevicesService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	private final CalendarService calendarService;
	
	private final HealthCareImplantableDevicesRepository healthCareImplantableDevicesRepository;
	private final HealthCareVisitReasonRepository healthCareVisitReasonRepository;
	private final HealthCareVisitService visitService;
	
	private static final String MODULE_NAME="Implantable-Device";
	
	
	public List<ImplantableDeviceResponseDTO> getImplantableDevices(String patientPartyId, String visitId) {
        List<Object[]> results = healthCareImplantableDevicesRepository.findImplantableDevicesWithoutVisit(patientPartyId, visitId);

        return results.stream().map(row -> {
            ImplantableDeviceResponseDTO dto = new ImplantableDeviceResponseDTO();
            dto.setHealthCareDeviceId((String) row[0]);
            dto.setHealthCareVisitId((String) row[1]);
            dto.setPatientPartyId((String) row[2]);
            dto.setUidNumber((String) row[3]);
            dto.setUidJson((String) row[4]);
            dto.setNotes((String) row[5]);
            dto.setDiJson((String) row[6]);
            dto.setStatus((String) row[7]);
            dto.setFromDate(calendarService.formatTimestamp(row[8]));
            dto.setThruDate(calendarService.formatTimestamp(row[9]));
            dto.setExpirationDate((String) row[10]);
            dto.setManufactureDate((String) row[11]);
            dto.setCreatedStamp((String)row[12]);
            dto.setLastUpdatedStamp((String)row[13]);
            dto.setUserFullName((String) row[14]);
            return dto;
        }).collect(Collectors.toList());
    }
	
	public List<ImplantableDeviceResponseDTO> getImplantableDevicesByVisit(String visitId) {
        List<Object[]> results = healthCareImplantableDevicesRepository.findImplantableDevicesByVisit(visitId);

        return results.stream().map(row -> {
            ImplantableDeviceResponseDTO dto = new ImplantableDeviceResponseDTO();
            dto.setHealthCareDeviceId((String) row[0]);
            dto.setHealthCareVisitId((String) row[1]);
            dto.setPatientPartyId((String) row[2]);
            dto.setUidNumber((String) row[3]);
            dto.setUidJson((String) row[4]);
            dto.setNotes((String) row[5]);
            dto.setDiJson((String) row[6]);
            dto.setStatus((String) row[7]);
            dto.setFromDate(calendarService.formatTimestamp(row[8]));
            dto.setThruDate(calendarService.formatTimestamp(row[9]));
            dto.setExpirationDate((String) row[10]);
            dto.setManufactureDate((String) row[11]);
            return dto;
        }).collect(Collectors.toList());
    }
	
	public ResponseEntity<Object> saveDevice(ImplantableDeviceRequestDTO dto) {
		
		String visitId = dto.getHealthCareVisitId();
		String devicesId = dto.getHealthCareDeviceId();
		boolean status = false;
		
		if(Utils.isEmpty(visitId)) {
    		visitId = healthCareVisitService.createHealthRecord(dto.getPatientPartyId());
    	}
		
		HealthCareImplantableDevices devices = new HealthCareImplantableDevices();
		
		Optional<HealthCareImplantableDevices> optionalDevices = healthCareImplantableDevicesRepository.findById(devicesId);
        if(optionalDevices.isPresent()) {
        	devices = optionalDevices.get();
        }
        else{
        	devicesId = commonService.getNextSequenceValue("HEALTH_CARE_IMPLANTABLE_DEVICES");
        	devices.setHealthCareDeviceId(devicesId);
        	status = true;
        }
        devices.setHealthCareVisitId(visitId);
        devices.setPartyId(dto.getPatientPartyId());
        devices.setFromDate(dto.getFromDate());
        devices.setUdi(dto.getUidNumber());
        devices.setUdiJson(dto.getUidJson());
        devices.setDiJson(dto.getDiJson());
        devices.setDeviceNotes(dto.getNotes());
        devices.setStatus(dto.getStatus());
        devices.setManufactureDate(dto.getManufactureDate());
        devices.setExpirationDate(dto.getExpirationDate());
        devices.setUpdatedTimestamp(Utils.getSQLTimestamp());
        devices.setUserType(commonService.getUserType(CurrentUserUtils.getRole()));
        devices.setUserFullName(CurrentUserUtils.getFullName());
        
		healthCareImplantableDevicesRepository.save(devices);
		
		ImplantableDeviceResponseDTO deviceResponseDTO = new ImplantableDeviceResponseDTO();
		deviceResponseDTO.setHealthCareDeviceId(devicesId);
		deviceResponseDTO.setHealthCareVisitId(visitId);
		deviceResponseDTO.setPatientPartyId(dto.getPatientPartyId());
		deviceResponseDTO.setUidNumber(dto.getUidNumber());
		deviceResponseDTO.setUidJson(dto.getDiJson());
		deviceResponseDTO.setNotes(dto.getNotes());
		deviceResponseDTO.setDiJson(dto.getDiJson());
		deviceResponseDTO.setExpirationDate(dto.getExpirationDate());
		deviceResponseDTO.setManufactureDate(dto.getManufactureDate());
		
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, dto.getPatientPartyId(), devicesId);

        
        visitService.updateVisit(visitId);
        
		if(status) {
			HealthCareVisitReason healthCareVisitReason = new HealthCareVisitReason();
        	String healthCareVisitReasonId = commonService.getNextSequenceValue("HEALTH_CARE_VISIT_REASON");
        	healthCareVisitReason.setId(healthCareVisitReasonId);	
        	healthCareVisitReason.setDevice(devices);
        	HealthCareVisit healthCareVisit = new HealthCareVisit();
        	healthCareVisit.setHealthCareVisitId(visitId);
        	healthCareVisitReason.setVisit(healthCareVisit);
        	healthCareVisitReasonRepository.save(healthCareVisitReason);
        	return ResponseDTO.gsonResponse(ResponseDTO.created(deviceResponseDTO, ResponseMessage.SAVE_SUCCESS)); 
        }
        else {
        	return ResponseDTO.gsonResponse(ResponseDTO.success(deviceResponseDTO, ResponseMessage.UPDATE_SUCCESS)); 
        }
    }
	
	 	@Transactional
	    public ResponseDTO<Object> deleteDevice(String implantabledeviceId) {

	    	
	    	if (Utils.isEmpty(implantabledeviceId)) {
	            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Device ID is missing or invalid.");
	        }
	    	
	    	Optional <HealthCareImplantableDevices> optionDevices =healthCareImplantableDevicesRepository.findById(implantabledeviceId);
	    	
	    	if(!optionDevices.isPresent()) {
	    		throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Device not found for the provided ID.");
	    	}
	    	HealthCareImplantableDevices devices = optionDevices.get();
	    	
	    	List<Object[]> results  = healthCareVisitReasonRepository.findVisitReasonIdAndVisitIdByDeviceId(implantabledeviceId);
	        if (Utils.isEmpty(results)) {
	            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No visit reason found for the given diagnosis ID.");
	        }
	        Object[] result = results.get(0);

	        String visitReasonId = String.valueOf(result[0]);
	        String visitId = String.valueOf(result[1]);
	        String patientPartyId = devices.getPartyId();
	        
	        healthCareVisitReasonRepository.deleteById(visitReasonId);
	    	healthCareImplantableDevicesRepository.delete(devices);
	    	
	    	visitService.updateVisit(visitId);
	    	
	        auditService.ehrAuditLog(MODULE_NAME,"Delete", visitId, patientPartyId, implantabledeviceId);

	    	
	    	return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
	 }
	 	
	 	public Page<ImplantableDeviceResponseDTO> getPastImplantableDevices(String patientPartyId,String visitId,String type,Pageable pageable) {
	 		 Page<Object[]> page;
	 		if ("cured".equalsIgnoreCase(type)) {
		        page =  healthCareImplantableDevicesRepository.findcurdImplantableDevices(patientPartyId,visitId, pageable);
		    } else if ("uncured".equalsIgnoreCase(type)) {
		        page = healthCareImplantableDevicesRepository.findUncuredImplantableDevices(patientPartyId,visitId, pageable);
		    } else {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Type is invalid or Empty");
		    }

	 	    return page.map(row -> {
	 	    	ImplantableDeviceResponseDTO dto = new ImplantableDeviceResponseDTO();
	 	        dto.setHealthCareDeviceId((String) row[0]);
	 	        dto.setHealthCareVisitId((String) row[1]);
	 	        dto.setPatientPartyId((String) row[2]);
	 	        dto.setUidNumber((String) row[3]);
	 	        dto.setUidJson((String) row[4]);
	 	        dto.setNotes((String) row[5]);
	 	        dto.setDiJson((String) row[6]);
	 	        dto.setStatus((String) row[7]);
	 	        dto.setFromDate(calendarService.formatTimestamp(row[8]));
	            dto.setThruDate(calendarService.formatTimestamp(row[9]));
	            dto.setExpirationDate((String) row[10]);
	            dto.setManufactureDate((String) row[11]);
	 	        return dto;
	 	    });
	 	}

	 	 @Transactional
	     public ResponseEntity<Object> updateOldDevice(ImplantableDeviceRequestDTO dto) {
	         String devicesId = dto.getHealthCareDeviceId();
	         String visitId = dto.getHealthCareVisitId();

	         if (Utils.isEmpty(devicesId)) {
	             throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Devices ID is required.");
	         }
	         
	         Optional<HealthCareImplantableDevices> optionalDevices = healthCareImplantableDevicesRepository.findById(devicesId);
	         if (!optionalDevices.isPresent()) {
	             throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Devices not found for the provided ID.");
	         }

	         HealthCareImplantableDevices devices = optionalDevices.get();
	         devices.setThruDate(Utils.getSQLTimestamp());
	         String patientPartyId = devices.getPartyId();
	         healthCareImplantableDevicesRepository.save(devices);
	         
	         // Build audit log
	         auditService.ehrAuditLog(MODULE_NAME, "Cured", visitId, patientPartyId, devicesId);

	         return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
	     }
}
