package com.health.laborder.service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.health.common.dto.ReadFileDTO;
import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.common.repository.DataResourceRepository;
import com.health.common.service.AsyncMongoService;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.MongoDBService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.laborder.dto.LabFileResponseDTO;
import com.health.laborder.dto.LabOrderListForAdminAndLabTechnicianDTO;
import com.health.laborder.repository.HealthCareLabDataResourceRepository;
import com.health.medicalrecord.repository.HealthCareLabTestOrderRepository;
import com.health.medicalrecord.repository.HealthCareLaboratoryRepository;
import com.health.messages.dto.SendMessageDTO;
import com.health.messages.service.MessagesService;
import com.health.model.entity.DataResource;
import com.health.model.entity.HealthCareLabDataResource;
import com.health.model.entity.HealthCareLabTestOrder;
import com.health.model.entity.HealthCareLaboratory;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class LabOrderService {
	
	private final HealthCareLaboratoryRepository healthCareLaboratoryRepository;
	private final CommonService commonService;
	private final AsyncMongoService asyncMongoService;
	private final HealthCareLabDataResourceRepository healthCareLabDataResourceRepository;
	private final MongoDBService mongoDBService;
	private final DataResourceRepository dataResourceRepository;
	private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepository;
	private final HealthCareLabTestOrderRepository healthCareLabTestOrderRepository;
	private final HealthCareAuditService auditService;
	private final MessagesService messagesService;
	
	private static final String MODULE_NAME = "Lab Order";

	
	// Lab Order List for both Admin & Lab User
	public Page<LabOrderListForAdminAndLabTechnicianDTO> getLabOrderList(
		    String search,
		    String status,
		    String dateFilter,
		    String fromDateStr,
		    String thruDateStr,
		    Pageable pageable
		) {
		
		    String partyId = CurrentUserUtils.getPartyId();
		    String role = CurrentUserUtils.getRole();
		    List<String> labTechIds;

	        if (AppConstants.OWNER_ROLE.equals(role) || AppConstants.ADMIN_ROLE.equals(role)) {
	        	 labTechIds =  healthCareLaboratoryRepository.findAssigneeIdsByPartyIdFrom(partyId);
	        	 status = "Sent";
	        } else {
	        	 String labTechId = auxiliaryUserLoginRepository.findUserLoginIdByPartyId(partyId);
	        	    labTechIds = labTechId != null ? Collections.singletonList(labTechId) : Collections.emptyList();
	        }
		    
		    Map<String, Date> range = Utils.getDateRange(dateFilter, fromDateStr, thruDateStr);
		    Date startDateObj = range.get("startDate");
		    Date endDateObj = range.get("endDate");
		    LocalDate fromDate = (startDateObj == null) ? null : startDateObj.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		    LocalDate toDate = (endDateObj == null) ? null : endDateObj.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();			    
		    String sanitizeSearch = Utils.isEmpty(search) ? null : "%" + search.trim().toLowerCase() + "%";
		    String statusFilter= Utils.isEmpty(status) ? null : "%" +mapFrontendStatusToBackendStatus(status) + "%";
		    String dateFormat = CurrentUserUtils.getDateFormat();
		    
		    Page<Object[]> results = healthCareLaboratoryRepository.findLabOrdersForAdminAndLabTechnician(
		    		statusFilter,labTechIds, sanitizeSearch,  fromDate, toDate, pageable
		    );
		    
		    List<String> labIds = results.stream() .map(obj -> (String) obj[13]).filter(Objects::nonNull).distinct().toList();
		    List<String> labIdsWithFiles = healthCareLabDataResourceRepository.findLabDataResourceIdsByLabIdIn(labIds);
		    List<LabOrderListForAdminAndLabTechnicianDTO> dtos = results.stream().map(obj -> {
		        String labId = (String) obj[13];
		        LabOrderListForAdminAndLabTechnicianDTO dto = new LabOrderListForAdminAndLabTechnicianDTO();
		        dto.setOrderId((String) obj[0]);
		        dto.setOrderDate(obj[1] != null ? Utils.convertDateToUserFormat(obj[1], dateFormat, String.class) : null);
		        dto.setOrganizationName((String) obj[2]);
		        dto.setDoctorName(commonService.formatFullName(new Object[]{obj[3], obj[4], obj[5]}));
		        dto.setPatientName(commonService.formatFullName(new Object[]{obj[6], obj[7], obj[8]}));
		        dto.setEhrId((String) obj[9]);
		        dto.setDescription((String) obj[11]);
		        dto.setLabId((String) obj[13]);
		        dto.setFile(labIdsWithFiles.contains(labId));
		        dto.setStatus(mapLabOrderStatus((String) obj[12]));
		        dto.setDeliveryDate(obj[14] != null ? Utils.convertDateToUserFormat(obj[14], dateFormat, String.class) : null);
		        dto.setLabName((String) obj[16]);
		        dto.setLoincNum(!Utils.isEmpty(obj[10]) ? obj[10].toString() :
	                !Utils.isEmpty(obj[17]) ? obj[17].toString() : null);
		        return dto;
		    }).toList();
		    return new PageImpl<>(dtos, pageable, results.getTotalElements());
		}
	
	
	
	private String mapLabOrderStatus(String rawStatus) {
	    if (rawStatus == null) return null;

	    switch (rawStatus.toLowerCase()) {
	        case "transmitted":
	            return "Pending";
	        case "partially completed":
	            return "Sent";
	        default:
	            return rawStatus;
	    }
	}
	private String mapFrontendStatusToBackendStatus(String status) {
	    if (Utils.isEmpty(status)) return null;

	    switch (status.toLowerCase()) {
	        case "pending":
	            return "transmitted";
	        default:
	            return status.toLowerCase(); // fallback to exact match
	    }
	}


	public ResponseEntity<Object> updateLabOrderStatus(String labID, String newStatus, boolean updateThruDate) {
	    if (Utils.isEmpty(labID))
	        return ResponseEntity.badRequest().body("labID is required");

	    Optional<HealthCareLaboratory> labOrder = healthCareLaboratoryRepository.findById(labID);
	    if (labOrder.isEmpty())
	        return ResponseEntity.badRequest().body("Lab Order not found");

	    HealthCareLaboratory lab = labOrder.get();
	    lab.setStatus(newStatus);
	    if (updateThruDate) {
	        lab.setThruDate(new Timestamp(System.currentTimeMillis()));
	    }
	    healthCareLaboratoryRepository.save(lab);
	    updateTestOrderStatus(lab, newStatus);
	    
	    //Audit Log
	    String description = "Lab "+ newStatus + " the order(" +labID+ ")";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
	    
	    return ResponseDTO.gsonResponse(ResponseDTO.created(labID, ResponseMessage.SAVE_SUCCESS));
	}

	private void updateTestOrderStatus(HealthCareLaboratory lab, String newStatus) {
	    String testOrderId = lab.getHealthCareLabTestOrderId();
	    if (Utils.isEmpty(testOrderId)) {
	    	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"HealthCareLabTestOrderId is required");
	    }

	    Optional<HealthCareLabTestOrder> testOrderOpt = healthCareLabTestOrderRepository.findById(testOrderId);
	    if (testOrderOpt.isEmpty())
	    	throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"No data found with id "+ testOrderId );


	    HealthCareLabTestOrder testOrder = testOrderOpt.get();
	    if ("Accepted".equalsIgnoreCase(newStatus)) {
	        if ("Transmitted".equalsIgnoreCase(testOrder.getStatus())) {
	            testOrder.setStatus("Accepted");
	            healthCareLabTestOrderRepository.save(testOrder);
	        }
	    } else if ("Sent".equalsIgnoreCase(newStatus)) {
	        List<HealthCareLaboratory> relatedLabs =
	                healthCareLaboratoryRepository.findByHealthCareLabTestOrderId(testOrderId);
	        boolean allSent = relatedLabs.stream().allMatch(l -> "Sent".equalsIgnoreCase(l.getStatus()));
	        if (allSent) {
	            testOrder.setStatus("Sent");
	        } else {
	            testOrder.setStatus("Partially completed");
	        }
	        healthCareLabTestOrderRepository.save(testOrder);
	    }
	}
	
	 @Transactional
	    public ResponseEntity<Object> saveLabFile( String healthCareLabId,String fileType, String description, MultipartFile file) {
	       
	        AtomicReference<String> uploadedFileId = new AtomicReference<>(null);
	        LocalDateTime fromDate = LocalDateTime.now();
            Timestamp currentTime = Utils.getSQLTimestamp();
            validateLabFile(healthCareLabId,file);
            Optional<String> visitIdOpt = healthCareLaboratoryRepository.findVisitIdByLabId(healthCareLabId);
            if (visitIdOpt.isEmpty()) {
               throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Health care visit ID not found for the given lab ID");
           }	       
	        try {	        	
	        	
	            String healthCareVisitId = visitIdOpt.get();	    
	            String dataResourceId = commonService.getNextSequenceValue("DATA_RESOURCE_ID");
	            saveDataResourceTable(dataResourceId,currentTime);
	            uploadedFileId.set(dataResourceId);	            
	            String sha256 = asyncMongoService.generateSHA256Async(file.getInputStream()).get();
	            CompletableFuture<Void> uploadFuture = asyncMongoService.uploadAsync(AppConstants.MONGO_DB_LAB, dataResourceId, file);

	            // Save metadata in MySQL
	            HealthCareLabDataResource resource = new HealthCareLabDataResource();
	            resource.setHealthCareLabDataResourceId(dataResourceId);
	            resource.setHealthCareLabId(healthCareLabId);
	            resource.setHealthCareVisitId(healthCareVisitId);
	            resource.setFileName(file.getOriginalFilename());
	            resource.setType(fileType);
	            resource.setHashValue(sha256);
	            resource.setFromDate(fromDate);

	            healthCareLabDataResourceRepository.save(resource);
	            uploadFuture.get(30, TimeUnit.SECONDS);
	            //Audit Log
	            String auditDescription = "Report uploaded for Lab Order.";
	            auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, auditDescription);
				return ResponseDTO.gsonResponse(ResponseDTO.success( Map.of("labOrderFileId", dataResourceId, "healthCareVisitId",healthCareVisitId),ResponseMessage.SAVE_SUCCESS));
	        } catch (Exception e) {
	            if (!Utils.isEmpty(uploadedFileId.get())) {
	                CompletableFuture.runAsync(() ->
	                    mongoDBService.deleteFile(AppConstants.MONGO_DB_LAB, uploadedFileId.get())
	                );
	            }
	            log.error("Error saving lab file", e);
	            throw new GlobalException(e.getMessage());
	        }			
	    }
	 
	 public List<LabFileResponseDTO> getLabFilesByLabId(String healthCareLabId, String search,  Pageable pageable) {
		 String dateFormat = CurrentUserUtils.getDateFormat();
		    List<HealthCareLabDataResource> resources;
		    Page<HealthCareLabDataResource> resourcePage;

		    if (pageable != null) {
		        resourcePage = healthCareLabDataResourceRepository.findByLabIdWithSearch(healthCareLabId, Utils.emptyToNull(search), pageable);
		        resources = resourcePage.getContent();
		    } else {
		        resources = healthCareLabDataResourceRepository.findLabDataByLabId(healthCareLabId);
		    }

		    List<String> resourceIds = resources.stream().map(HealthCareLabDataResource::getHealthCareLabDataResourceId).toList();
		    List<HealthCareLabDataResource> fullResources = healthCareLabDataResourceRepository.findAllByHealthCareLabDataResourceIdIn(resourceIds);
		    List<Object[]> statusList = healthCareLaboratoryRepository.findStatusesByLabIds(fullResources.stream().map(HealthCareLabDataResource::getHealthCareLabId).toList());

		    Map<String, String> statusMap = new HashMap<>();
		    for (Object[] row : statusList) {
		        statusMap.put((String) row[0], (String) row[1]); // labId → status
		    }

		    List<ReadFileDTO> fileList = mongoDBService.getFiles(AppConstants.MONGO_DB_LAB, resourceIds);
		    Map<String, ReadFileDTO> fileMap = fileList.stream()
		            .filter(f -> f.getResourceId() != null)
		            .collect(Collectors.toMap(ReadFileDTO::getResourceId, Function.identity()));
		    return fullResources.stream()
		            .map(res -> {
		                ReadFileDTO fileDTO = fileMap.get(res.getHealthCareLabDataResourceId());
		                return LabFileResponseDTO.builder()
		                    .fileName(res.getFileName())
		                    .fileType(fileDTO != null ? fileDTO.getContentType() : null)
		                    .date(Utils.isEmpty(res.getFromDate()) ? null : Utils.convertDateToUserFormat(res.getFromDate(), dateFormat, String.class))
		                    .fileContent(fileDTO != null ? fileDTO.getFileContent() : null)
		                    .resourceId(res.getHealthCareLabDataResourceId())
		                    .status(mapLabOrderStatus(statusMap.get(res.getHealthCareLabId())))
		                    .build();
		            }).toList();
		}
	 
	 @Transactional
	 public  ResponseEntity<Object> deleteLabFiles(List<String> dataResourceIds) {
	     if (Utils.isEmpty(dataResourceIds)) {
	         throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "No resource IDs provided for deletion.");
	     }

	     List<String> existingIds = healthCareLabDataResourceRepository.findExistingIds(dataResourceIds);
	     if(existingIds.isEmpty()) {
	    	 throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid resource IDs");
	     }
	     List<String> invalidIds = dataResourceIds.stream() .filter(id -> !existingIds.contains(id)) .toList();
	     if (!existingIds.isEmpty()) {
	         healthCareLabDataResourceRepository.deleteAllByHealthCareLabDataResourceIdIn(existingIds);
	         CompletableFuture.runAsync(() ->
	                 mongoDBService.deleteFilesAsync(AppConstants.MONGO_DB_LAB, existingIds)
	         );
	     }

	     Map<String, Object> result = new HashMap<>();
	     result.put("deletedIds", existingIds);
	     result.put("invalidIds", invalidIds);
	     String auditDescription = "Report deleted for Lab Order.";
         auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, auditDescription);
	        return ResponseDTO.gsonResponse(ResponseDTO.success(result, ResponseMessage.DELETE_MESSAGE));
	 }
	 
	 //send Lab	 
	 @Transactional
	 public ResponseEntity<Object> sendLabOrder(Map<String, String> request) {
		 String patientPartyID = "";
		if( Utils.isEmpty(request.get("labPartyId"))) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"LabPartyId is missing");
		}
		if( Utils.isEmpty(request.get("visitId"))) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Visit Id is missing");
		}	
		 
		  String partyId = request.get("labPartyId");
		  String visitId = request.get("visitId");		 
	      String mailId = auxiliaryUserLoginRepository.findUserLoginIdByPartyId(partyId);
		 
	     if (mailId == null) 
	    	 throw new GlobalException (ResponseMessage.BAD_CLIENT_REQUEST,"No userLoginId found for partyId: " + partyId);
	     
	     String labName = auxiliaryUserLoginRepository.findAuxiliaryUserNameByPartyId(partyId);

	     List<String> allLabIdsForVisit = healthCareLaboratoryRepository.findLaboratoryIdsByHealthCareVisitId(visitId);
	     if (allLabIdsForVisit.isEmpty()) 
	         throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "No lab orders found.");
	     
	     HealthCareLaboratory ectractDetail = healthCareLaboratoryRepository.findById(allLabIdsForVisit.get(0))
	    	        .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Lab order not found."));

	     patientPartyID = ectractDetail.getPartyId();

	     List<String> newLabIds = healthCareLaboratoryRepository.findLaboratoryIdsByVisitIdAndStatusNew(visitId);
	     if (newLabIds.isEmpty()) {
	         throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "There are no new order that need to be sent to the lab.");
	     }
	     
	     List<HealthCareLaboratory> labsToUpdate = healthCareLaboratoryRepository.findByHealthCareLaboratoryIdIn(newLabIds);
	     labsToUpdate.forEach(lab -> { 
	    	 lab.setAssigneeId(mailId);lab.setStatus("Transmitted");
	    	 });
	     
	     healthCareLaboratoryRepository.saveAll(labsToUpdate);	     
	     List<String> testOrderIds = labsToUpdate.stream() .map(HealthCareLaboratory::getHealthCareLabTestOrderId).filter(id -> id != null && !id.isEmpty())
	    	        .distinct()
	    	        .toList();	     
	     if (!testOrderIds.isEmpty()) {
	         List<HealthCareLabTestOrder> testOrdersToUpdate = healthCareLabTestOrderRepository.findByHealthCareLabTestOrderIdIn(testOrderIds);
	         testOrdersToUpdate.forEach(order -> order.setStatus("Transmitted"));
	         healthCareLabTestOrderRepository.saveAll(testOrdersToUpdate);
	     }
	     
	     //internal message
	     SendMessageDTO messageDto = new SendMessageDTO();
         messageDto.setPartyIdFrom(CurrentUserUtils.getPartyId());
         messageDto.setPartyIdTo(partyId);
         messageDto.setSubject("Lab Details");
         messageDto.setMessage("<span>Attention! Lab Order prescribed for "+ commonService.getFullNameByPartyId(patientPartyID)+" </span>");
         messagesService.saveMessage(messageDto);
		    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Sent",patientPartyID,null,"Lab order sent to lab (" + labName + ")");
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.LAB_SENT_SUCCESS));
	 }
	
	 //Validation	 
	 private void validateLabFile( String healthCareLabId,MultipartFile file) {		 
		 	if(Utils.isEmpty(healthCareLabId)) {
		 		  throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Required healthCareLabId field");
		 	}		 	    		    
		    if (file == null || file.isEmpty()) {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Required file field.");
		    }
		    String fileName = file.getOriginalFilename();
		    if (fileName == null || !fileName.toLowerCase().matches(".*\\.(txt|doc|docx|pdf|zip|gif|jpe?g|png)$")) {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
		                "Invalid file type. Allowed types: .txt, .doc, .docx, .pdf, .zip, .gif, .jpg, .jpeg, .png");
		    }
		    long maxFileSizeInBytes = 20L * 1024 * 1024; // 20MB
		    if (file.getSize() > maxFileSizeInBytes) {
		        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
		                "File size exceeds the maximum allowed limit of 20MB.");
		    }
		}
	  private void saveDataResourceTable(String dataResourceId, Timestamp currentTime) {
	    	DataResource dataResource = new DataResource();
	        dataResource.setDataResourceId(dataResourceId);
	        dataResource.setDataResourceTypeId("IMAGE_OBJECT");
	        dataResource.setCreatedDate(currentTime);
	        dataResourceRepository.save(dataResource);
	    }	   	  
}
	