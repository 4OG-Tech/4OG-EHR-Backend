package com.health.settings.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.common.repository.DataResourceRepository;
import com.health.common.service.MongoDBService;
import com.health.constants.AppConstants;
import com.health.medicalrecord.repository.HealthCarePartyImageDataResourceRepository;
import com.health.medicalrecord.repository.HealthCarePhysicalExaminationRepository;
import com.health.settings.dto.DeletePatientConsumptionDTO;
import com.health.settings.dto.PatientStorageDTO;
import com.health.settings.repository.HospitalStorageRepository;
import com.health.subscription.repository.PartyFeaturePriceRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class  HospitalStorageService{

	public final HospitalStorageRepository hospitalStorageRepository;
    private final PartyFeaturePriceRepository partyFeaturePriceRepository;
    private final MongoDBService mongoDBService;
    private final DataResourceRepository dataResourceRepository;
    private final HealthCarePartyImageDataResourceRepository partyImageDataResourceRepository;
    private final HealthCarePhysicalExaminationRepository physicalExaminationRepository;

	
    public Page<PatientStorageDTO> getPatientStorageList(
            String searchText, 
            String dateFilter, 
            String fromDate, 
            String thruDate,
            Pageable pageable,
            String sortOrder
    ) {
        String parentId = CurrentUserUtils.getPartyId();

        Map<String, Date> range = Utils.getDateRange(dateFilter, fromDate, thruDate);
        LocalDateTime startDate = range.get("startDate") != null 
                ? Utils.dateToLocalDateTime(range.get("startDate")) 
                : null;
        LocalDateTime endDate = range.get("endDate") != null 
                ? Utils.dateToLocalDateTime(range.get("endDate")) 
                : null;

        Page<Object[]> rawResults = hospitalStorageRepository.fetchPatientStorage(
                parentId, searchText, startDate, endDate, pageable, sortOrder
        );

        List<PatientStorageDTO> dtoList = rawResults.stream()
            .map(row -> {
                PatientStorageDTO dto = new PatientStorageDTO();
                dto.setPatientName(row[0] != null ? row[0].toString() : "");
                dto.setEmail(row[1] != null ? row[1].toString() : "");
                dto.setPatientId(row[2] != null ? row[2].toString() : "");
                dto.setStorageUsed(row[3] != null ? row[3].toString() : "0");
                dto.setLastVisitDate(row[4] != null ? row[4].toString() : "");
                return dto;
            })
            .toList();

        return new PageImpl<>(dtoList, pageable, rawResults.getTotalElements());
    }


	public ResponseEntity<Object> getHospitalStorage(){
		String parentId = CurrentUserUtils.getPartyId();
		String userPlan = CurrentUserUtils.getPlan();
		
		if (userPlan != null) {
            if (userPlan.contains("BASIC")) userPlan = "BASIC";
            else if (userPlan.contains("PREMIUM") && userPlan.contains("PLUS")) userPlan = "PREMIUM_PLUS";
            else if (userPlan.contains("PREMIUM")) userPlan = "PREMIUM";
            else if (userPlan.contains("ENTERPRISE")) userPlan = "ENTERPRISE";
        }
		
		Long totalFileSizeInBytes = hospitalStorageRepository.fetchTotalHospitalFileSize(parentId);
        totalFileSizeInBytes = (totalFileSizeInBytes != null) ? totalFileSizeInBytes : 0L;
        double totalConsumptionGB = totalFileSizeInBytes / (1024.0 * 1024.0 * 1024.0);
		
		Integer userPlanLimit = hospitalStorageRepository.findPlanLimitByPlanName(userPlan);
        Boolean isUnlimited = hospitalStorageRepository.isUnlimitedPlan(userPlan);
        userPlanLimit = (userPlanLimit != null) ? userPlanLimit : 0;
        isUnlimited = (isUnlimited != null) ? isUnlimited : false;

        String activeUsersCount = partyFeaturePriceRepository.countByPartyIdFrom(parentId);
        int totalAllowed = userPlanLimit * Integer.parseInt(activeUsersCount);

        boolean isLimitReached = !isUnlimited && totalConsumptionGB >= totalAllowed;

        // Prepare result
        Map<String, Object> result = new HashMap<>();
        result.put("totalFileSizeInBytes", totalFileSizeInBytes);
        result.put("totalFileSizeInGB", totalConsumptionGB);
        result.put("userPlan", userPlan);
        result.put("userPlanLimit", totalAllowed);
        result.put("isLimitReached", isLimitReached);

        return ResponseEntity.ok(result);
	}
	
	public Map<String, Object> deletePatientStorage(DeletePatientConsumptionDTO deletePatientConsumptionDTO) {
		List<String> patientIds = deletePatientConsumptionDTO.getPatientPartyIds();
	    Map<String, Object> result = new HashMap<>();
	    List<String> deletedDataResourceIds = new ArrayList<>();
	    int totalDeleted = 0;
	    
	    try {
	        // Get all data resource IDs from both tables for the given party IDs
	        List<String> physicalDbResourceIds = hospitalStorageRepository.findPhysicalDataResourceIdsBypartyId(patientIds);
	        List<String> attachDbResourceIds = hospitalStorageRepository.findAttachDataResourceIdsBypartyId(patientIds);
	        
	        
	        // Delete records from database tables
	        if(!physicalDbResourceIds.isEmpty()) {
		        physicalExaminationRepository.deleteByDataResourceIds(physicalDbResourceIds);
	        	dataResourceRepository.deleteAllById(physicalDbResourceIds);	
	        }
	        if(!attachDbResourceIds.isEmpty()) {
	        	partyImageDataResourceRepository.deleteByDataResourceIds(attachDbResourceIds);
	        	dataResourceRepository.deleteAllById(attachDbResourceIds);	
	        }
	        
	        // Delete each file from MongoDB
	        for (String dataResourceId : physicalDbResourceIds) {
	            try {
	                mongoDBService.deleteFileStrict(AppConstants.MONGO_DB_PHY_EXAM, dataResourceId);
	                deletedDataResourceIds.add(dataResourceId);
	                totalDeleted++;
	            } catch (Exception e) {
	                // Log the error but continue with other deletions
	                result.put("error_" + dataResourceId, "Failed to delete: " + e.getMessage());
	            }
	        }
	        for (String dataResourceId : attachDbResourceIds) {
	            try {
	                mongoDBService.deleteFileStrict(AppConstants.MONGO_DB_ATTACH_FILE, dataResourceId);
	                deletedDataResourceIds.add(dataResourceId);
	                totalDeleted++;
	            } catch (Exception e) {
	                // Log the error but continue with other deletions
	                result.put("error_" + dataResourceId, "Failed to delete: " + e.getMessage());
	            }
	        }
	        
	        
	        result.put("success", true);
	        result.put("totalFilesDeleted", totalDeleted);
	        result.put("deletedDataResourceIds", deletedDataResourceIds);
	        
	    } catch (Exception e) {
	        result.put("success", false);
	        result.put("error", "Failed to process deletion: " + e.getMessage());
	    }
	    
	    return result;
	}
	
}