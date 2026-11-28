package com.health.medicalrecord.service;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.repository.ModuleLabelRepository;
import com.health.common.repository.PartyLabelRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.SendMailAsync;
import com.health.laborder.dto.LabFileResponseDTO;
import com.health.laborder.repository.HealthCareLabDataResourceRepository;
import com.health.laborder.service.LabOrderService;
import com.health.medicalrecord.dto.FavoriteLabDTO;
import com.health.medicalrecord.dto.HealthCareLabEmailAssignRequestDTO;
import com.health.medicalrecord.dto.HealthCareResultDTO;
import com.health.medicalrecord.dto.LabEmailInfoDTO;
import com.health.medicalrecord.dto.LabOrderResponseWrapperDTO;
import com.health.medicalrecord.dto.LabTestOrderDTO;
import com.health.medicalrecord.dto.SendEmailLabDTO;
import com.health.medicalrecord.repository.HealthCareLabEmailAssignRepository;
import com.health.medicalrecord.repository.HealthCareLabEmailListRepository;
import com.health.medicalrecord.repository.HealthCareLabTestOrderRepository;
import com.health.medicalrecord.repository.HealthCareLaboratoryRepository;
import com.health.medicalrecord.repository.HealthCareLoincAssignRepository;
import com.health.medicalrecord.repository.HealthCareResultsRepository;
import com.health.messages.dto.SendMessageDTO;
import com.health.messages.service.MessagesService;
import com.health.model.entity.HealthCareLabTestOrder;
import com.health.model.entity.HealthCareLaboratory;
import com.health.model.entity.HealthCareLoincAssign;
import com.health.model.entity.HealthCareResults;
import com.health.model.entity.LabEmailAssign;
import com.health.model.entity.LabEmailList;
import com.health.model.entity.ModuleLabel;
import com.health.model.entity.ModuleLabelIdCK;
import com.health.model.entity.PartyLabel;
import com.health.model.entity.PartyLabelIdCK;
import com.health.model.entity.UserLogin;
import com.health.patient.repository.PatientRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareLabOrderService {
	
    private final CommonService commonService;
    private final HealthCareLaboratoryRepository healthCareLaboratoryRepo;
    private final HealthCareLabTestOrderRepository healthCareLabTestOrderRepo;
	private final HealthCareVisitService healthCareVisitService;
    private final HealthCareResultsRepository healthCareResultsRepository;
    private final PatientRepository patientRepository;
    private final HealthCareLoincAssignRepository healthCareLoincAssignRepo;
	private final HealthCareAuditService auditService;   
	private final HealthCareLabEmailListRepository healthCareLabEmailListRepo;
	private final UserLoginRepository userLoginRepository;
	private final MessagesService messagesService;
	private final PersonRepository personRepository;
    private final SendMailAsync sendMailAsync;
    private final HealthCareLabEmailAssignRepository healthCareLabEmailAssignRepository;
    private final LabOrderService labOrderService;
    private final HealthCareLabDataResourceRepository healthCareLabDataResourceRepository;
    private final MedicalrecordLabelService medicalrecordLabelService;

    private static final String MODULE_NAME = "Lab Order";
	
	@Transactional
	public ResponseEntity<Object> saveLabOrder(LabTestOrderDTO labTestOrderDTO) {
	    Timestamp now = Utils.getSQLTimestamp();
	    String labId;
	    String newOrderId = ""; 
	    Boolean isUpdate = false;
		String action = "";
	    String doctorId = CurrentUserUtils.getPartyId();
	    String doctorName = CurrentUserUtils.getFullName();
	   
	    if (Utils.isEmpty(labTestOrderDTO.getHealthCareLaboratoryId())) {
	    	if (!Utils.isEmpty(labTestOrderDTO.getCodeId()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) 
	    		throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);	    	
	    	
	    	labId = commonService.getNextSequenceValue("HEALTH_CARE_LABORATORY");
            action = "Create";
	    }
	    else {
	    	labId = labTestOrderDTO.getHealthCareLaboratoryId();
            action = "Update";
	    	newOrderId = labTestOrderDTO.getTestOrderId();
	    	isUpdate = true;
        }
	    if (Utils.isEmpty(labTestOrderDTO.getPartyId())) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
	    else if (!patientRepository.existsById(labTestOrderDTO.getPartyId())) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");
	    
	    String visitId = Utils.isEmpty(labTestOrderDTO.getHealthCareVisitId())
				? healthCareVisitService.createHealthRecord(labTestOrderDTO.getPartyId())
				:healthCareVisitService.updateHealthRecord(labTestOrderDTO.getHealthCareVisitId());
	    
	    labTestOrderDTO.setHealthCareVisitId(visitId);
	    Optional<HealthCareLabTestOrder> existingOrder =   healthCareLabTestOrderRepo.findByHealthCareVisitIdAndStatus(visitId, "New");

    	if (existingOrder.isPresent()) {
    		newOrderId = existingOrder.get().getHealthCareLabTestOrderId();
    	} else {
    		newOrderId = commonService.getNextSequenceValue("HEALTH_CARE_LAB_TEST_ORDER");
    		HealthCareLabTestOrder labTestOrder = new HealthCareLabTestOrder();
	        labTestOrder.setHealthCareLabTestOrderId(newOrderId);
	        labTestOrder.setHealthCareVisitId(visitId);
	        labTestOrder.setFromDate(now);
	        labTestOrder.setStatus("New"); 
	        labTestOrder.setUserFullname(CurrentUserUtils.getFullName());
	        healthCareLabTestOrderRepo.save(labTestOrder);
    	}
        // Save lab
    	  HealthCareLaboratory lab;
    	    if (isUpdate) {
    	        lab = healthCareLaboratoryRepo.findById(labId)
    	                .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Lab record not found for update"));
    	    } else {
    	        lab = new HealthCareLaboratory();
    	        lab.setHealthCareLaboratoryId(labId);
    	        lab.setStatus("New"); //  // Only set "New" on create
    	    }
        lab.setHealthCareLaboratoryId(labId);
        lab.setShortDescription(labTestOrderDTO.getDescription());
        lab.setHealthCareLabTestOrderId(newOrderId);
        lab.setDescription(labTestOrderDTO.getNotes());
        lab.setDiagnosticImage(labTestOrderDTO.getDiagnosticImage());
        lab.setFromDate(now);
        lab.setUpdatedTimestamp(now);
        lab.setUserType("D");
        lab.setUserFullname(doctorName);
        lab.setDoctorPartyId(doctorId);
        lab.setPartyId(labTestOrderDTO.getPartyId());
        lab.setHealthCareVisitId(visitId);
        lab.setPrice(Utils.isEmpty(labTestOrderDTO.getPrice()) ? BigDecimal.ZERO.setScale(2) : new BigDecimal(labTestOrderDTO.getPrice()).setScale(2));
        lab.setUserFullname(CurrentUserUtils.getFullName());
        
        labTestOrderDTO.setHealthCareLaboratoryId(labId);
        switch (labTestOrderDTO.getCodeType()) {
            case "LOINC-NUM" -> lab.setLoincNum(labTestOrderDTO.getCodeId());
            case "TEST-CODE" -> lab.setTestCode(labTestOrderDTO.getCodeId());
            default -> {         
                lab.setLoincNum(null);
                lab.setTestCode(null);
            }
        }
	    healthCareLaboratoryRepo.save(lab);
	    
	    if ("true".equalsIgnoreCase(labTestOrderDTO.getAddFavourites())) {
	        FavoriteLabDTO favDto = new FavoriteLabDTO();
	        favDto.setLabId(labId);
	        favDto.setDescription(labTestOrderDTO.getDescription());
	        favDto.setNotes(labTestOrderDTO.getNotes());
	        favDto.setCodeId(labTestOrderDTO.getCodeId());
	        favDto.setCodeType(labTestOrderDTO.getCodeType());
	        favDto.setPrice(labTestOrderDTO.getPrice());
	        
//	        List<String> labels = labTestOrderDTO.getLabels();
//	        
//	        medicalrecordLabelService.saveLabels(favDto.getLabAssignId(), "TEST_ORDER", labels);
	        
	        saveFavoriteLab(favDto);
            List<String> labels = labTestOrderDTO.getLabels();
	        
	        medicalrecordLabelService.saveLabels(favDto.getLabAssignId(), "TEST_ORDER", labels);
	    }
        auditService.ehrAuditLog(MODULE_NAME, action, visitId,labTestOrderDTO.getPartyId(),labId);
		if(isUpdate) 
			return ResponseDTO.gsonResponse(ResponseDTO.success(labTestOrderDTO, ResponseMessage.UPDATE_SUCCESS)); 
	    else 
	    	return ResponseDTO.gsonResponse(ResponseDTO.created(labTestOrderDTO, ResponseMessage.SAVE_SUCCESS)); 
	}

	


	@Transactional
	public ResponseDTO<Object> deleteLabOrder(String healthCareLaboratoryId) {
		if (Utils.isEmpty(healthCareLaboratoryId)) 
			throw new GlobalException(ResponseMessage.NOT_FOUND, "Lab ID is missing");
		    
	    Optional<HealthCareLaboratory> labOpt = healthCareLaboratoryRepo.findById(healthCareLaboratoryId);
	    if (labOpt.isEmpty()) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No record found for the given Lab ID");
	    
	    Object[] auditData = healthCareLaboratoryRepo.findVisitIdAndPartyIdByLabId(healthCareLaboratoryId).get(0);
	    if (Utils.isEmpty(auditData)  || auditData.length != 2)
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Failed to fetch visit or party data for Lab ID: " + healthCareLaboratoryId);

	    String visitId = Utils.isEmpty(auditData[0]) ? null : auditData[0].toString();
	    String patientPartyId = Utils.isEmpty(auditData[1]) ? null : auditData[1].toString();
	    
	    List<HealthCareLaboratory> labsByVisit = healthCareLaboratoryRepo.findByHealthCareVisitId(visitId);
	    if (labsByVisit.size() == 1) {
	        healthCareLabEmailAssignRepository.deleteByHealthCareVisitId(visitId);	        
	    }
	
	    HealthCareLaboratory lab = labOpt.get();
	    String orderId = lab.getHealthCareLabTestOrderId();
	    healthCareLabDataResourceRepository.deleteByHealthCareLabId(healthCareLaboratoryId);

	    if (healthCareResultsRepository.existsByHealthCareLaboratoryId(healthCareLaboratoryId)) {
	    	healthCareResultsRepository.deleteByHealthCareLaboratoryId(healthCareLaboratoryId);
	    }
	    healthCareLaboratoryRepo.deleteById(healthCareLaboratoryId);
	    boolean otherLabsExist = healthCareLaboratoryRepo.existsByHealthCareLabTestOrderId(orderId);
	    if (!otherLabsExist) {
	        healthCareLabTestOrderRepo.deleteById(orderId);
	    }
	    auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, healthCareLaboratoryId);

        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
	}
	
	
	 public Object getLabOrderByVisitId(String visitId, boolean isFull ) {
	        List<HealthCareLaboratory> labTests = healthCareLaboratoryRepo.findByHealthCareVisitId(visitId);
	        List<String> labLabels = healthCareLaboratoryRepo.findLabelsByModuleAssignId(visitId);
	        List<LabTestOrderDTO> labOrderList = labTests.stream()
	            .map(this::mapToLabOrderDTO)
	            .collect(Collectors.toList());

	        if (isFull) {
	            List<LabEmailInfoDTO> emailInfos = getLabEmailInfoByVisitId(visitId);
	            LabOrderResponseWrapperDTO wrapper = new LabOrderResponseWrapperDTO();
	            wrapper.setLabOrderDetail(labOrderList);
	            wrapper.setLabReportDetail(emailInfos);
	           // wrapper.setLabels(labLabels);
	            if(!Utils.isEmpty(labOrderList) || !Utils.isEmpty(emailInfos)) {
		            return List.of(wrapper);
	            } else {
	            	return List.of();
	            }	         
	        } else {
	            return labOrderList;
	        }
	    }
	// New dedicated method in your service
	 public List<String> getEHRLabels(String moduleName) {
		 String organizationPartyId = CurrentUserUtils.getGrandParentId();
	     return healthCareLaboratoryRepo.findLabelsByPartyId(organizationPartyId, moduleName);
	 } 
	 
	 

	 private LabTestOrderDTO mapToLabOrderDTO(HealthCareLaboratory lab) {
		    LabTestOrderDTO dto = new LabTestOrderDTO();
		    List<LabFileResponseDTO> labReports = labOrderService.getLabFilesByLabId(lab.getHealthCareLaboratoryId(), null, null);
		   // HealthCareLoincAssign fav = new HealthCareLoincAssign();
		   // List<String> labLabels = healthCareLaboratoryRepo.findLabelsByModuleAssignId(HealthCareLoincAssign);

		    dto.setTestOrderId(lab.getHealthCareLabTestOrderId());
		    dto.setHealthCareLaboratoryId(lab.getHealthCareLaboratoryId());
		
		    String description = lab.getShortDescription();
		    if (Utils.isEmpty(description) && !Utils.isEmpty(lab.getLoincNum())) {
		        description = healthCareLaboratoryRepo.findByLOINCCode(lab.getLoincNum());
		    }
		    dto.setDescription(description);

		    dto.setNotes(lab.getDescription());
		    dto.setDiagnosticImage(lab.getDiagnosticImage());
		    dto.setPartyId(lab.getPartyId());
		    dto.setHealthCareVisitId(lab.getHealthCareVisitId());
		    dto.setPrice(lab.getPrice() != null ? lab.getPrice().toPlainString() : null);
		    dto.setStatus(Utils.isEmpty(lab.getStatus()) ? null : getFormattedStatus(lab.getStatus()));
		    dto.setLabRepots(labReports);
		    dto.setCreatedStamp(lab.getCreatedStamp() != null ? lab.getCreatedStamp().toString() : null);
		    dto.setLastUpdatedStamp(lab.getUpdatedTimestamp() != null ? lab.getUpdatedTimestamp().toString() : null);
		    dto.setUserFullname(lab.getUserFullname());
//	        FavoriteLabDTO favdto = new FavoriteLabDTO();
//		    dto.setLabels(favdto.getLabAssignId());

		    // CodeType handling
		    if (!Utils.isEmpty(lab.getLoincNum())) {
		        dto.setCodeType("LOINC-NUM");
		        dto.setCodeId(lab.getLoincNum());
		    } else if (!Utils.isEmpty(lab.getTestCode())) {
		        dto.setCodeType("TEST-CODE");
		        dto.setCodeId(lab.getTestCode());
		    } else {
		        dto.setCodeType("FREE-TEXT");
		        dto.setCodeId("");
		    }

		    // Results
		    List<Object[]> results = healthCareResultsRepository.findResultsByLabId(lab.getHealthCareLaboratoryId());
		    List<HealthCareResultDTO> resultDTOs = results.stream().map(row -> {
		        HealthCareResultDTO resultDTO = new HealthCareResultDTO();
		        resultDTO.setResultId(Utils.isEmpty(row[0]) ? null : (String) row[0]);
		        resultDTO.setResultVal(Utils.isEmpty(row[1]) ? null : (String) row[1]);
		        resultDTO.setUnit(Utils.isEmpty(row[2]) ? null : (String) row[2]);
		        resultDTO.setCuratedRange(Utils.isEmpty(row[3]) ? null : (String) row[3]);
		        resultDTO.setAbnormal(Utils.isEmpty(row[4]) ? null : row[4].toString());
		        resultDTO.setLabId(Utils.isEmpty(row[5]) ? null : (String) row[5]);
		        resultDTO.setLoincNum(Utils.isEmpty(row[6]) ? null : (String) row[6]);
		        resultDTO.setTestCodeNum(Utils.isEmpty(row[7]) ? null : (String) row[7]);
		        resultDTO.setShortDescription(Utils.isEmpty(row[8]) ? null : (String) row[8]);
		        resultDTO.setDescription(Utils.isEmpty(row[9]) ? null : (String) row[9]);
		        resultDTO.setFromDate(row[10] != null ? row[10].toString() : null); // Timestamp, no need for Utils.isEmpty
		        resultDTO.setVisitId(Utils.isEmpty(row[11]) ? null : (String) row[11]);
		        resultDTO.setPatientPartyId(Utils.isEmpty(row[12]) ? null : (String) row[12]);
		        resultDTO.setCreatedStamp(row[13] != null ? row[13].toString() : null);
		        resultDTO.setLastUpdatedStamp(row[14] != null ? row[14].toString() : null);
		        resultDTO.setUserFullName(Utils.isEmpty(row[15]) ? null : (String) row[15]);
		        return resultDTO;
		    }).toList();

		    dto.setResults(resultDTOs);
		    return dto;
		}


	    private List<LabEmailInfoDTO> getLabEmailInfoByVisitId(String visitId) {
	        List<Object[]> rows = healthCareLabEmailListRepo.findLabEmailInfoByVisitId(visitId);
	        List<LabEmailInfoDTO> emailList = new ArrayList<>();
	        for (Object[] row : rows) {
	            LabEmailInfoDTO dto = new LabEmailInfoDTO();
	            String mobileCountryCode = (String) row[4];
	            String contactNumber = (String) row[2];
	            String countryCode = !Utils.isEmpty((String) row[3]) ? (String) row[3] : "US";
	            String phone = mobileCountryCode + contactNumber;
	            dto.setLabName((String) row[0]);
	            dto.setUserLoginId((String) row[1]);
	            dto.setContactNumber(Utils.getFormatedPhoneNumber(phone, countryCode));
	            emailList.add(dto);
	        }
	        return emailList;
	    }


	public ResponseEntity<Object> saveTestResult(HealthCareResultDTO healthCareResultDTO) {
	    String visitId = null;
		if(Utils.isEmpty(healthCareResultDTO.getLabId()))
        	throw new GlobalException(ResponseMessage.NOT_FOUND,"Lab ID is missing");
		else {
			Optional<String> labIdOpt = healthCareLaboratoryRepo.findVisitIdByLabId(healthCareResultDTO.getLabId());
			if (!labIdOpt.isPresent()) {
			    throw new GlobalException(ResponseMessage.NOT_FOUND, "No record found for the given Lab ID.");
			}
			visitId = labIdOpt.get();
		}
		
		if (Utils.isEmpty(healthCareResultDTO.getPatientPartyId())) 
		    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
		else if (!patientRepository.existsById(healthCareResultDTO.getPatientPartyId())) 
		    throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");
		
	    if (Utils.isEmpty(healthCareResultDTO.getResultId())) {
	    	 healthCareResultDTO.setResultId(commonService.getNextSequenceValue("health_care_results"));
	    } else if(!healthCareResultsRepository.existsById(healthCareResultDTO.getResultId())){
	 	    throw new GlobalException(ResponseMessage.NOT_FOUND, "No result found with the given ID.");
	    }
		
        HealthCareResults healthCareResults = new HealthCareResults();
        healthCareResults.setHealthCareResultId(healthCareResultDTO.getResultId());
        healthCareResults.setResult(healthCareResultDTO.getResultVal());
        healthCareResults.setResultUnit(healthCareResultDTO.getUnit());
        healthCareResults.setReferenceRange(healthCareResultDTO.getCuratedRange());
        healthCareResults.setAbnormal(healthCareResultDTO.getAbnormal());
        healthCareResults.setResultLoincNum(healthCareResultDTO.getLoincNum());
        healthCareResults.setTestCode(healthCareResultDTO.getTestCodeNum());
        healthCareResults.setShortDescription(healthCareResultDTO.getShortDescription());
        healthCareResults.setDescription(healthCareResultDTO.getDescription());
        healthCareResults.setFromDate(Utils.getSQLTimestamp());
        healthCareResults.setPartyId(healthCareResultDTO.getPatientPartyId());
        healthCareResults.setHealthCareVisitId(visitId);
        healthCareResults.setHealthCareLaboratoryId(healthCareResultDTO.getLabId());
        healthCareResults.setUserFullName(CurrentUserUtils.getFullName());
        healthCareResultsRepository.save(healthCareResults);
        healthCareResultDTO.setTestCodeNum(healthCareResults.getTestCode());
        healthCareResultDTO.setVisitId(visitId);
    	return ResponseDTO.gsonResponse(ResponseDTO.created(healthCareResultDTO, ResponseMessage.SAVE_SUCCESS)); 
	}

	public ResponseEntity<Object> updateTestResult(HealthCareResultDTO healthCareResultDTO) {
	    if (Utils.isEmpty(healthCareResultDTO.getResultId())) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Result ID is missing for update.");
	    
	    Optional<HealthCareResults> resultOpt = healthCareResultsRepository.findById(healthCareResultDTO.getResultId());
	    if (!resultOpt.isPresent()) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No result found with the given ID.");
	    
	    HealthCareResults healthCareResults = resultOpt.get();
	    if (Utils.isEmpty(healthCareResultDTO.getLabId()))
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Lab ID is missing");
	    
	    Optional<String> labIdOpt = healthCareLaboratoryRepo.findVisitIdByLabId(healthCareResultDTO.getLabId());
	    if (!labIdOpt.isPresent()) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No record found for the given Lab ID.");
	    
	    String visitId = labIdOpt.get();
	    if (Utils.isEmpty(healthCareResultDTO.getPatientPartyId())) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
	    else if (!patientRepository.existsById(healthCareResultDTO.getPatientPartyId())) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");
	   
	    healthCareResults.setResult(healthCareResultDTO.getResultVal());
	    healthCareResults.setResultUnit(healthCareResultDTO.getUnit());
	    healthCareResults.setReferenceRange(healthCareResultDTO.getCuratedRange());
	    healthCareResults.setAbnormal(healthCareResultDTO.getAbnormal());
	    healthCareResults.setResultLoincNum(healthCareResultDTO.getLoincNum());
	    healthCareResults.setTestCode(healthCareResultDTO.getTestCodeNum());
	    healthCareResults.setShortDescription(healthCareResultDTO.getShortDescription());
	    healthCareResults.setDescription(healthCareResultDTO.getDescription());
	    healthCareResults.setHealthCareVisitId(visitId);
	    healthCareResults.setHealthCareLaboratoryId(healthCareResultDTO.getLabId());
	    healthCareResults.setPartyId(healthCareResultDTO.getPatientPartyId());
	    healthCareResults.setUserFullName(CurrentUserUtils.getFullName());
	    healthCareResultsRepository.save(healthCareResults);
	    healthCareResultDTO.setVisitId(visitId);
	    healthCareResultDTO.setResultId(healthCareResults.getHealthCareResultId());
	    return ResponseDTO.gsonResponse(ResponseDTO.success(healthCareResultDTO, ResponseMessage.UPDATE_SUCCESS));
	}

	public ResponseDTO<Object> deleteLabResult(String resultId) {
	    if (Utils.isEmpty(resultId)) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Result ID is missing for delete.");
	    
	    Optional<HealthCareResults> resultOpt = healthCareResultsRepository.findById(resultId);
	    if (!resultOpt.isPresent()) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No lab result found with the given ID.");
	    
	    healthCareResultsRepository.deleteById(resultId);
        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
	}

    //Favorite

	public ResponseEntity<Object> saveFavoriteLab(FavoriteLabDTO dto) {
	    String doctorId = CurrentUserUtils.getPartyId();
	    HealthCareLoincAssign fav = new HealthCareLoincAssign();
	    Boolean isNew = Utils.isEmpty(dto.getLabAssignId());
	    
	    if(Utils.isEmpty(dto.getLabAssignId())) {
	    	if (!Utils.isEmpty(dto.getCodeId()) && CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) 
	    		throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
	    	
	    	dto.setLabAssignId(commonService.getNextSequenceValue("HEALTH_CARE_LOINC_ASSIGN"));
	    	 long count = healthCareLoincAssignRepo.checkDuplicateFavoriteLab( doctorId,Utils.isEmpty(dto.getCodeId()) ? null : dto.getCodeId(),
	    			 dto.getDescription());
	    	 if (count > 0) 
	    		 throw new GlobalException(ResponseMessage.SAVE_FAILED, "lab already exists in favorite.");
	    	 
	    }
	    	
	    fav.setHealthCareLoincAssignId(dto.getLabAssignId());
	    fav.setDescription(dto.getNotes());
	    fav.setDoctorPartyId(doctorId);  // Use plain ID if entity reference not needed
	    fav.setShortDescription(dto.getDescription());
	    fav.setPrice(Utils.isEmpty(dto.getPrice()) ? BigDecimal.ZERO.setScale(2) :
	        new BigDecimal(dto.getPrice()).setScale(2));

	    switch (dto.getCodeType()) {
	        case "LOINC-NUM" -> fav.setLoincNum(dto.getCodeId());
	        case "TEST-CODE" -> {
	            fav.setTestCodeId(dto.getCodeId());
	            fav.setTestCode(dto.getCodeId());
	        }
	    }
	    
//	    List<String> labels = dto.getLabels();
//        
//        medicalrecordLabelService.saveLabels(dto.getLabAssignId(), "TEST_ORDER", labels);
	    
	    healthCareLoincAssignRepo.save(fav);
	    if(isNew) {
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

	public List<FavoriteLabDTO> getFavouriteLabOrders(String searchString , String labels) {
		String role = CurrentUserUtils.getRole();
        String partyId = CurrentUserUtils.getPartyId();
        String parentPartyId = CurrentUserUtils.getGrandParentId();
        List<String> doctorPartyIds;
        if (AppConstants.OWNER_ROLES.contains(role)) {
            doctorPartyIds = List.of(partyId);
        } else {
            doctorPartyIds = List.of(parentPartyId, partyId);
        }
        
        List<Object[]> results = null;
        
        if(Utils.isEmpty(labels)) {
            results = healthCareLoincAssignRepo.getFavoriteLabs(doctorPartyIds, searchString);
        }else {
            results = healthCareLoincAssignRepo.getLabelFavoriteLabs(doctorPartyIds , labels);
        }
	    
	    return results.stream().map(result -> {
	        FavoriteLabDTO dto = new FavoriteLabDTO();
	        
	        String labAssignId = (String) result[0]; // HEALTH_CARE_LOINC_ASSIGN_ID
	        String loincNum = (String) result[1];    // LOINC_NUM
	        String testCodeId = (String) result[2];  // TEST_CODE_ID
	        String shortDescription = (String) result[3]; // SHORT_DESCRIPTION
	        String description = (String) result[4]; // NOTES (DESCRIPTION)
	        BigDecimal price = (BigDecimal) result[5]; // PRICE	     
	        String doctorPartyId = (String) result[6];
	        String codeType = Utils.isEmpty(loincNum) ? (Utils.isEmpty(testCodeId) ? "FREE-TEXT" : "TEST-CODE") : "LOINC-NUM";
            String codeId = Utils.isEmpty(loincNum) ? (Utils.isEmpty(testCodeId) ? null : testCodeId) : loincNum;
           
	        dto.setLabAssignId(labAssignId);
	        dto.setCodeType(codeType);
	        dto.setCodeId(codeId);
	        dto.setDescription(shortDescription);
	        dto.setNotes(description);
	        dto.setPrice(price != null ? price.toString() : "0.00");
	        dto.setDataFrom(
	        		AppConstants.OWNER_ROLES.contains(role)
	                ? null
	                : doctorPartyId.equals(parentPartyId) ?  AppConstants.OWNER_ROLE : AppConstants.DOCTOR_ROLE
	        );
	        
	        return dto;
	    }).collect(Collectors.toList());
	}
	
	 @Transactional
	 public ResponseEntity<Object> deleteFavoriteLabOrder(FavoriteLabDTO dto) {
	     if (Utils.isEmpty(dto.getLabAssignIds())) {
	         throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Favorite Lab Assign IDs are missing");
	     }

	     List<HealthCareLoincAssign> existingRecords = healthCareLoincAssignRepo.findAllById(dto.getLabAssignIds());

	     if (existingRecords.isEmpty()) 
	         throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No matching Favorite Lab Assign records found.");
	     

	     Set<String> foundIds = existingRecords.stream().map(HealthCareLoincAssign::getHealthCareLoincAssignId).collect(Collectors.toSet());
	     List<String> invalidIds = dto.getLabAssignIds().stream().filter(id -> !foundIds.contains(id)).toList();

	     healthCareLoincAssignRepo.deleteAllById(foundIds);

	     Map<String, Object> response = new HashMap<>();
	     response.put("deletedFavoriteLabAssignIds", foundIds);
	     response.put("invalidFavoriteLabAssignIds", invalidIds);
	     
	   //Audit Log
	     String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	     auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

	     return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	 }

	 
	 //Past History 
	
	public Page<FavoriteLabDTO> getPastLabOrders(String patientPartyId, String visitId, String search, Pageable pageable) {
	    Page<Object[]> results = healthCareLaboratoryRepo.getPastLabOrders(patientPartyId, visitId, search, pageable);

	    return results.map(r -> {
	        String loincNum = (String) r[0];
	        String testCode = (String) r[1];
	        String shortDesc = (String) r[2];
	        BigDecimal price = (BigDecimal) r[3];
	        String notes = (String) r[4];
	        String labId = (String) r[5];

	        FavoriteLabDTO dto = new FavoriteLabDTO();
	        String codeId = Utils.isEmpty(loincNum) ? (Utils.isEmpty(testCode) ? null : testCode) : loincNum;

	        dto.setLabId(labId);
	        dto.setCodeId(codeId);
	        dto.setCodeType(!Utils.isEmpty(loincNum) ? "LOINC-NUM" : !Utils.isEmpty(testCode) ? "TEST-CODE" : "FREE-TEXT");
	        dto.setDescription(shortDesc);
	        dto.setNotes(notes);
	        dto.setPrice(price != null ? price.toString() : "0.00");

	        return dto;
	    });
	}

	//save new lab fav user |
	  public ResponseEntity<Object> saveNewFavoriteLab(HealthCareLabEmailAssignRequestDTO dto) {
            String partyIdFrom = CurrentUserUtils.getPartyId();	 
            boolean isNew = false;
            
            if(Utils.isEmpty(dto.getEmailLab())) 
	        	  throw new GlobalException(ResponseMessage.NOT_FOUND,"Email Id is Missing.");           
            
            if(Utils.isEmpty(dto.getNameLab())) 
            	throw new GlobalException(ResponseMessage.NOT_FOUND,"Lab Name is Missing.");
		  
//		    Utils.validPhoneNumber(dto.getMobile(), dto.getCountryCode());
	    	Utils.validateEmail(dto.getEmailLab());
	    	Utils.validateAndTrimLength(dto.getNameLab(), 60,"Lab Name");
	        
	    	String labId = Utils.isEmpty(dto.getLabId()) ? null : dto.getLabId();
	    	
	    	if (healthCareLabEmailListRepo.existsByLabNameAndPartyId(dto.getNameLab(), partyIdFrom, labId)) {
    	        throw new GlobalException(ResponseMessage.USER_NAME_ALREADY_EXISTS, "Name already exists for this user.");
    		}

	    	if (healthCareLabEmailListRepo.existsByEmailAndPartyId(dto.getEmailLab(), partyIdFrom, labId)) {
    	        throw new GlobalException(ResponseMessage. EMAIL_ALREADY_EXISTS, "Email already exists for this user.");
    	    }
    		if (healthCareLabEmailListRepo.existsByPhoneAndPartyId(dto.getMobile(), partyIdFrom,labId)) {
    	        throw new GlobalException(ResponseMessage.MOBILE_NUMBER_EXISTS, "Phone number already exists for this user.");
    	    }
    		
    		 if (Utils.isEmpty(dto.getLabId())) {
    			 isNew = true;
    			 dto.setLabId(commonService.getNextSequenceValue("HEALTH_LAB_ID"));
    		 }

	        LabEmailList entity = new LabEmailList();
        	
        	entity.setLabId(dto.getLabId());
 	        entity.setPartyIdFrom(partyIdFrom);
 	        entity.setUserLoginId(dto.getEmailLab());
 	        entity.setLabName(dto.getNameLab());
 	        entity.setContactNumber(dto.getMobile());
 	        entity.setMobileCountryCode(dto.getMobileCountryCode());
 	        entity.setCountryCode(dto.getCountryCode());
 	     
 	        healthCareLabEmailListRepo.save(entity);
            if(isNew) {
                return ResponseDTO.gsonResponse(ResponseDTO.created(dto,ResponseMessage.SAVE_SUCCESS));    
            } else {
                return ResponseDTO.gsonResponse(ResponseDTO.success(dto,ResponseMessage.UPDATE_SUCCESS));    
            } 
	    }
	  
	 //get lab user 
	  public List<HealthCareLabEmailAssignRequestDTO> getLabContactsBySearchString(String partyIdFrom, String searchString) {
		  String sanitizedSearchString = "";
		  if (!Utils.isEmpty(searchString)) {
			  sanitizedSearchString = searchString.replaceAll("[^a-zA-Z0-9@._\\-]", "");
		    }

		    List<Object[]> results = healthCareLabEmailListRepo.findLabContactsByPartyIdFrom(partyIdFrom, sanitizedSearchString);
		    List<HealthCareLabEmailAssignRequestDTO> dtoList = new ArrayList<>();
		    
		    for (Object[] obj : results) {
		    	HealthCareLabEmailAssignRequestDTO dto = new HealthCareLabEmailAssignRequestDTO();
		        // Lab contacts can be saved without a phone, so these columns may be null
		        String phoneNumber = obj[3] != null ? obj[3].toString() : "";
		        String mobileCountryCode = obj[4] != null ? obj[4].toString() : "";
		        String countryCode = obj[5] != null ? obj[5].toString() : "";
		        dto.setLabId(obj[0] != null ? obj[0].toString() : "");
		        dto.setEmailLab(obj[1] != null ? obj[1].toString() : "");
		        dto.setNameLab(obj[2] != null ? obj[2].toString() : "");
		        dto.setMobile(Utils.isEmpty(phoneNumber) ? "" : Utils.getFormatedPhoneNumber(countryCode + phoneNumber, Utils.isEmpty(mobileCountryCode) ? "US" : mobileCountryCode));
		        dto.setMobileCountryCode(mobileCountryCode);
		        dto.setCountryCode(countryCode);
		        dto.setPhoneNumber(phoneNumber);

		        dtoList.add(dto);
		    }
		    return dtoList;
		}

	// Delete favorite lab user
	  public ResponseDTO<Object> deleteFavoriteLab(String labId) {
	      String partyIdFrom = CurrentUserUtils.getPartyId();
	      
	      if (Utils.isEmpty(labId)) 
	          throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Lab Id is Missing.");

	      LabEmailList existingLab = healthCareLabEmailListRepo.findByLabIdAndPartyIdFrom(labId, partyIdFrom)
	          .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "No such lab exists to delete."));

	      healthCareLabEmailListRepo.delete(existingLab);
	      return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
	  }

	public ResponseEntity<Object> sendLabToTechnician(SendEmailLabDTO dto) {
		    dto.setDoctorPartyId(CurrentUserUtils.getPartyId());
		    Timestamp now = Utils.getSQLTimestamp();
		    List<Object[]> getPatientName = personRepository.findPersonNameByPartyId(dto.getPatientPartyId());
		    List<Object[]> patientDetail = personRepository.findSexualOrientationAndBirthDate(dto.getPatientPartyId());
	    	dto.setPatientEmail(userLoginRepository.findOnlyUserLoginId(dto.getPatientPartyId()));

		    if (!Utils.isEmpty(getPatientName)) {
		        dto.setPatientName(commonService.formatFullName(getPatientName.get(0)));
		    	dto.setFormattedPatientPartyId("UhiD: " + Utils.formatPartyId(dto.getPatientPartyId()));
		    }
		    
		    if (patientDetail != null) {
		    	 Object[] detail = patientDetail.get(0);
		        String code = !Utils.isEmpty(detail[0]) ? detail[0].toString() : "";
		        String gender = code.equals("F") ? "Female" : code.equals("M") ? "Male" : code.equals("O") ? "Others" : "-";
		        LocalDate birthDate = detail[1] != null ? ((java.sql.Date) detail[1]).toLocalDate() : null;
		        
		       dto.setPatientAge(birthDate != null ? Utils.calculateAge(birthDate) : "-");
		       dto.setPatientGender(gender);                                                                
		    }
		    
		    List<Object[]> getDoctorName = personRepository.findPersonNameByPartyId(CurrentUserUtils.getPartyId());
	    	dto.setDoctorName(commonService.formatFullName(getDoctorName.get(0)));

		    Optional<LabEmailList> labDetailsOpt = healthCareLabEmailListRepo.findByLabIdAndPartyIdFrom(dto.getLabId(), dto.getDoctorPartyId());
		    if (!labDetailsOpt.isPresent()) 
		       throw new GlobalException(ResponseMessage.NOT_FOUND, "Lab details not found.");

		    LabEmailList labDetails = labDetailsOpt.get();
		    dto.setLabName(labDetails.getLabName()); // Fetching labName
		    dto.setLabEmail(labDetails.getUserLoginId()); // Lab's email
		    String phone = labDetails.getMobileCountryCode()+labDetails.getContactNumber();
		    dto.setLabPhone(Utils.getFormatedPhoneNumber(phone, labDetails.getCountryCode()));


		    String internalMessage ="<span>Attention! Lab Order prescribed for "+dto.getPatientName()+" to the "+dto.getLabName()+". </span>";
		    String messageSubject = "Lab Details";
		   
		    boolean isInternalUser = userLoginRepository.existsByUserLoginId(dto.getLabEmail());
		    dto.setLabOrderList(getEmailLabOrderListByVisitId(dto.getHealthCareVisitId()));
		    try {
		    	    saveLabEmailAssignment(dto);
		    		sendMailAsync.sendEmailLabMailAsync(dto);
		    		if(!Utils.isEmpty(dto.getPatientEmail())) 
		    			sendMailAsync.sendEmailLabPatientMailAsync(dto);		    		
		    	} catch (Exception e) {
		    	//throw new 
		        //log.error("Failed to send email to technician {}", email, e);
		    }

		     //Send internal message only if technician is an internal user
		    if (isInternalUser) {
		        Optional<UserLogin> technicianLoginOpt = userLoginRepository.findByUserLoginId(dto.getLabEmail());
		        dto.setLabPartyId(technicianLoginOpt.get().getParty().getPartyId());
		        
	            SendMessageDTO messageDto = new SendMessageDTO();
	            messageDto.setPartyIdFrom(dto.getDoctorPartyId());
	            messageDto.setPartyIdTo(dto.getLabPartyId());
	            messageDto.setSubject(messageSubject);
	            messageDto.setMessage(internalMessage);
	            messagesService.saveMessage(messageDto);
		    }
		    
		    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Sent",dto.getPatientPartyId(),null,"Lab order sent to email. Lab (" +  dto.getLabName() + ")");
	    	return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.SAVE_SUCCESS)); 
	}
	private void saveLabEmailAssignment(SendEmailLabDTO dto) {	
	    boolean exists = healthCareLabEmailAssignRepository .existsByLabIdAndHealthCareVisitId(dto.getLabId(), dto.getHealthCareVisitId());
	    if (!exists) {
	    	 LabEmailAssign assign = new LabEmailAssign();
	 	    assign.setLabAssignId(commonService.getNextSequenceValue("LAB_ASSIGN_ID"));
	 	    assign.setLabId(dto.getLabId());
	 	    assign.setPartyIdFrom(dto.getDoctorPartyId());
	 	    assign.setPartyIdTo(dto.getPatientPartyId());
	 	    assign.setHealthCareVisitId(dto.getHealthCareVisitId());

	 	    healthCareLabEmailAssignRepository.save(assign);
	    }
	}

	public List<String> getEmailLabOrderListByVisitId(String visitId) {
	    List<HealthCareLaboratory> labTests = healthCareLaboratoryRepo.findByHealthCareVisitId(visitId);
	    if (Utils.isEmpty(labTests)) 
            throw new GlobalException(ResponseMessage.NOT_FOUND,"No data found in lab order");

	    return labTests.stream().map(lab -> {
	        String shortDescription = lab.getShortDescription();
	        
	        if (!Utils.isEmpty(lab.getLoincNum())) {
	            return lab.getLoincNum() + " - " + shortDescription;
	        } else if (!Utils.isEmpty(lab.getTestCode())) {
	            return lab.getTestCode() + " - " + shortDescription;
	        } else {
	            return shortDescription;
	        }
	    }).collect(Collectors.toList());
	}
	
	//Helper Methods
	
	  public static String getFormattedStatus(String status) {
	        			
	        switch (status.toLowerCase()) {
	            case "new":
	                return "New";
	            case "transmitted":
	                return "Sent";
	            case "accepted":
	                return "Accepted";
	            case "sent":
	                return "Received";
	            default:
	                // fallback to capitalizing first letter
	                return status;
	        }
	    }

	
}
