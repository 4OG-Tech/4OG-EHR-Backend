package com.health.medicalrecord.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.health.common.dto.ReadFileDTO;
import com.health.common.repository.DataResourceRepository;
import com.health.common.repository.HealthCareVisitRepository;
import com.health.common.service.AsyncMongoService;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.common.service.MongoDBService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.ListAttachFileDTO;
import com.health.medicalrecord.repository.HealthCarePartyImageDataResourceRepository;
import com.health.model.entity.DataResource;
import com.health.model.entity.HealthCarePartyImageDataResource;
import com.health.patient.repository.PatientRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCareAttachFileService {
	
    private final HealthCarePartyImageDataResourceRepository healthCarePartyImageDataResourceRepo;
    private final DataResourceRepository dataResourceRepository;
    private final PatientRepository patientRepo;
    private final HealthCareVisitRepository healthCareVisitRepo;

	private final MongoDBService mongoDBService;
    private final CommonService commonService;
    private final HealthCareAuditService auditService;
    private final HealthCareVisitService healthCareVisitService;
    private final AsyncMongoService asyncMongoService;

    private static final String MODULE_NAME = "Documents/Attach File";
    
    public ResponseEntity<List<Map<String, Object>>> getListAttachFileWithVisitId(String healthCareVisitId) {
    	validateSubscriptionPlan();
    	commonService.validateExistence(healthCareVisitId, healthCareVisitRepo::findById);
        List<ListAttachFileDTO> list = healthCarePartyImageDataResourceRepo.findAllAttachFileByVisitId(healthCareVisitId);
        return getListAttachFile(list);
    }
    
    public ResponseEntity<List<Map<String, Object>>> getListAttachFile(List<ListAttachFileDTO> list) {
        // Step 1: Fetch physical examination data from DB
    	

        // Step 2: Extract resource IDs
        List<String> resourceIds = list.stream()
                .map(ListAttachFileDTO::getDataResourceId)
                .filter(Objects::nonNull).toList();

        // Step 3: Fetch files from MongoDB
        List<ReadFileDTO> fileList = mongoDBService.getFiles(AppConstants.MONGO_DB_ATTACH_FILE, resourceIds);

        // Step 4: Map resourceId to corresponding ReadFileDTO using list index (order-preserved)
        Map<String, ReadFileDTO> fileMap = fileList.stream()
                .filter(file -> file.getResourceId() != null)
                .collect(Collectors.toMap(ReadFileDTO::getResourceId, Function.identity()));

        // Step 5: Combine DB + file info into response
        List<Map<String, Object>> response = new ArrayList<>();
        for (ListAttachFileDTO dto : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("attachFileId", dto.getAttachFileId());
            item.put("dataResourceId", dto.getDataResourceId());
            item.put("reportType", dto.getReportType());
            item.put("source", dto.getSource());
            item.put("fileDescription", dto.getFileDescription());
            item.put("hashValue", dto.getHashValue());
            item.put("createdStamp", dto.getCreatedStamp());
            item.put("lastUpdatedStamp", dto.getLastUpdatedStamp());
            item.put("userFullName", dto.getUserFullName());

            // Attach file info if available
            ReadFileDTO fileDTO = fileMap.get(dto.getDataResourceId());
            if (!Utils.isEmpty(fileDTO)) {
                item.put("fileName", fileDTO.getFileName());
                item.put("fileContent", fileDTO.getFileContent()); // optional
                item.put("contentType", fileDTO.getContentType());
                item.put("fileSize", fileDTO.getFileSize());
            }
            response.add(item);
        }
        return ResponseEntity.ok(response);
    }
    
    @Transactional
    public ResponseEntity<Object> saveAttachFile(String attachFileId, String patientPartyId,
            String healthCareVisitId, String reportType, String source, String fileDescription,
            MultipartFile file) {
    	
    	validateSubscriptionPlan();
    	
        Timestamp currentTime = Utils.getSQLTimestamp();
        String action;
        String finalAttachFileId;        
        AtomicReference<String> uploadedDataResourceId = new AtomicReference<>(null);
        AtomicReference<String> visitIdRef = new AtomicReference<>(null);
        List<CompletableFuture<?>> asyncOperations = new ArrayList<>();

        validateAttachFile(reportType, fileDescription, source, file);

        if (Utils.isEmpty(attachFileId)) {
            // CREATE
            action = "Create";
            finalAttachFileId = commonService.getNextSequenceValue("HEALTH_CARE_IMAGE_DATA_RESOURCE");

            commonService.validateExistence(patientPartyId, patientRepo::findById);

            String finalHealthCareVisitId = Utils.isEmpty(healthCareVisitId)
                    ? healthCareVisitService.createHealthRecord(patientPartyId)
                    : healthCareVisitService.updateHealthRecord(healthCareVisitId);

            visitIdRef.set(finalHealthCareVisitId);

            var partyImageDataResource = new HealthCarePartyImageDataResource();
            partyImageDataResource.setImageId(finalAttachFileId);
            partyImageDataResource.setPatientId(patientPartyId);
            partyImageDataResource.setHealthCareVisitId(finalHealthCareVisitId);
            partyImageDataResource.setType("Visit File Attachment");
            partyImageDataResource.setUserFullName(CurrentUserUtils.getFullName());

            try {
                if (Utils.isValidFile(file)) {
                    String dataResourceId = commonService.getNextSequenceValue("DATA_RESOURCE_ID");
                    
                    String sha256Hash = asyncMongoService.generateSHA256Async(file.getInputStream()).get();
                    CompletableFuture<Void> uploadFuture = asyncMongoService.uploadAsync(AppConstants.MONGO_DB_ATTACH_FILE, dataResourceId, file);
                    asyncOperations.add(uploadFuture);
                    uploadedDataResourceId.set(dataResourceId);
                    
                    saveDataResourceTable(dataResourceId, currentTime);

                    setFileMetadata(partyImageDataResource, file, sha256Hash, dataResourceId);
                } else {
                    partyImageDataResource.setFileSize(0L);
                }

                setCommonFields(partyImageDataResource, reportType, fileDescription, source, currentTime);
                healthCarePartyImageDataResourceRepo.save(partyImageDataResource);

            } catch (Exception e) {
                if (!Utils.isEmpty(uploadedDataResourceId.get())) {
                    try {
                    	CompletableFuture.runAsync(() -> 
                        	mongoDBService.deleteFile(AppConstants.MONGO_DB_ATTACH_FILE, uploadedDataResourceId.get())
                    	);
                    } catch (Exception rollbackEx) {
                        log.error("Mongo rollback failed during create attach file", rollbackEx);
                    }
                }
                log.error("Create attach file failed", e);
                throw new GlobalException(e.getMessage());
            }
        } else {
            // UPDATE
            action = "Update";
            finalAttachFileId = attachFileId;

            healthCarePartyImageDataResourceRepo.findById(attachFileId).ifPresentOrElse(attachFile -> {
                String oldDataResourceId = attachFile.getDataResourceId();                
                String oldHashValue = attachFile.getHashValue();
                String oldFileName = attachFile.getFileName();
                Long oldFileSize = attachFile.getFileSize();
                ReadFileDTO oldFileDTO = new ReadFileDTO();
                MultipartFile oldFile = null;
                boolean fileUpdated = false;
                
                attachFile.setFileName(null);
                attachFile.setHashValue(null);
                attachFile.setFileSize(null);
                
                validateAttachFile(reportType, fileDescription, source, file);
                
                try {
                    String dataResourceIdToUse = oldDataResourceId;
                    if (Utils.isValidFile(file)) {
                    	String newHash = mongoDBService.generateSHA256Hash(file.getInputStream());
                        if (!newHash.equals(oldHashValue)) {
                        	if (!Utils.isEmpty(oldDataResourceId)) {
                                CompletableFuture<MultipartFile> futureFile = asyncMongoService.getAndSetFile(AppConstants.MONGO_DB_ATTACH_FILE, oldDataResourceId, oldFileDTO);
                                oldFile = futureFile.get();
                                // Delete old file async
                                mongoDBService.deleteFile(AppConstants.MONGO_DB_ATTACH_FILE, oldDataResourceId);
                        	} else {
            	                dataResourceIdToUse = commonService.getNextSequenceValue("DATA_RESOURCE_ID");
                        	}
                        	
                        	CompletableFuture<Void> uploadFuture = asyncMongoService.uploadAsync(AppConstants.MONGO_DB_ATTACH_FILE, dataResourceIdToUse, file);
                        	asyncOperations.add(uploadFuture);
                        	uploadedDataResourceId.set(dataResourceIdToUse);

                            
                            if (Utils.isEmpty(oldDataResourceId)) {
    	                        saveDataResourceTable(dataResourceIdToUse, currentTime);
                            }
                            
                            setFileMetadata(attachFile, file, newHash, dataResourceIdToUse);
                            fileUpdated = true;
                        } else {
                        	attachFile.setFileName(oldFileName);
                            attachFile.setHashValue(oldHashValue);
                            attachFile.setFileSize(oldFileSize);
                        }
                    }
                    
                    attachFile.setDataResourceId(file == null || file.isEmpty() ? null : dataResourceIdToUse);
                    setCommonFields(attachFile, reportType, fileDescription, source, currentTime);
                    attachFile.setUserFullName(CurrentUserUtils.getFullName());
                    healthCarePartyImageDataResourceRepo.save(attachFile);
                	if ((file == null || file.isEmpty()) && !Utils.isEmpty(oldDataResourceId)) {
                        dataResourceRepository.deleteById(oldDataResourceId);
                	}
                    visitIdRef.set(healthCareVisitService.updateHealthRecord(attachFile.getHealthCareVisitId()));
                } catch (Exception ex) {
                    if (fileUpdated && Utils.isValidFile(oldFile) && !Utils.isEmpty(oldDataResourceId)) {
                        try {
                        	CompletableFuture<Void> uploadFuture = asyncMongoService.uploadAsync(AppConstants.MONGO_DB_ATTACH_FILE, oldDataResourceId, oldFile);
                        	asyncOperations.add(uploadFuture);
                        } catch (Exception rollbackEx) {
                            log.error("Rollback failed while restoring old MongoDB file for attach file", rollbackEx);
                        }
                    }
                    log.error("Update attach file failed", ex);
                    throw new GlobalException(ex.getMessage());
                }

            }, () -> {
                throw new GlobalException(ResponseMessage.UPDATE_FAILED);
            });
        }

        auditService.ehrAuditLog(MODULE_NAME, action, visitIdRef.get(), patientPartyId, finalAttachFileId);

        if (!asyncOperations.isEmpty()) {
            try {
                CompletableFuture.allOf(asyncOperations.toArray(new CompletableFuture[0]))
                    .get(30, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                log.error("Async operations timed out", e);
            } catch (InterruptedException | ExecutionException e) {
                log.error("Async operations failed", e);
                throw new GlobalException("File processing failed");
            }
        }
        
        return "Create".equals(action)
                ? ResponseDTO.gsonResponse(ResponseDTO.success(
                        Map.of("attachFileId", finalAttachFileId, "healthCareVisitId", visitIdRef.get()),
                        ResponseMessage.SAVE_SUCCESS))
                : ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    }

    @Transactional
    public ResponseEntity<Object> deleteAttachFile(String attachFileId) {
    	validateSubscriptionPlan();
    	healthCarePartyImageDataResourceRepo.findById(attachFileId).ifPresentOrElse(file -> {
        	String resourceId = file.getDataResourceId();
            healthCarePartyImageDataResourceRepo.deleteById(attachFileId);
            //Audit
            healthCareVisitService.updateHealthRecord(file.getHealthCareVisitId());
            auditService.ehrAuditLog(MODULE_NAME, "Delete", file.getHealthCareVisitId(), file.getPatientId(), attachFileId);
            if (!Utils.isEmpty(resourceId)) {
                dataResourceRepository.deleteById(resourceId);
                CompletableFuture.runAsync(() -> 
	                mongoDBService.deleteFile(AppConstants.MONGO_DB_ATTACH_FILE, resourceId)
	            );
            }
        }, () -> {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
        });
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
    }
    
    private void validateAttachFile(String reportType, String fileDescription, String source, MultipartFile file) {
    	List<String> reportTypes = List.of("Other", "patientimage", "OldPatient", "ECG", "Blood Report", 
    			"MRI", "Sonogram", "Scan", "weblink", "Xray", "Report"); 
    	
        if(Utils.isEmpty(reportType) || !reportTypes.contains(reportType))
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid or missing attachment type.");
    	if ("weblink".equalsIgnoreCase(reportType)) {
            String urlRegex = "^(https?|ftp):\\/\\/[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(\\:[0-9]{1,5})?(\\/.*)?$";
            if (Utils.isEmpty(fileDescription) || !fileDescription.matches(urlRegex)) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid or missing web link.");
            }
            if(Utils.isValidFile(file)) 
            	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "File shouldn't be present on the attachment type of web link.");
        } else {
            if (file == null || file.isEmpty())
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Required file field.");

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

        if (!Utils.isEmpty(source) && source.length() > 2000)
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Max length of source is 2000 characters.");
    }
    
    private void setCommonFields(HealthCarePartyImageDataResource attach, String reportType, String fileDescription, String source, Timestamp fromDate) {
    	attach.setReportType(reportType);
    	attach.setFileDesc(fileDescription);
    	attach.setSource(source);
    	attach.setFromDate(fromDate);
    }

    private void setFileMetadata(HealthCarePartyImageDataResource attach, MultipartFile file, String sha256Hash, String dataResourceId) {
    	attach.setDataResourceId(dataResourceId);
    	attach.setFileName(file.getOriginalFilename());
    	attach.setHashValue(sha256Hash);
    	attach.setFileSize(file.getSize());
    }
    
    private void saveDataResourceTable(String dataResourceId, Timestamp currentTime) {
    	DataResource dataResource = new DataResource();
        dataResource.setDataResourceId(dataResourceId);
        dataResource.setDataResourceTypeId("IMAGE_OBJECT");
        dataResource.setCreatedDate(currentTime);
        dataResourceRepository.save(dataResource);
    }
    
    private void validateSubscriptionPlan() {
    	if(AppConstants.BASIC.equals(Utils.formatSubscriptionPlan(CurrentUserUtils.getPlan())))
    		throw new GlobalException(ResponseMessage.PLAN_RESTRICTED);
    }
    
}
