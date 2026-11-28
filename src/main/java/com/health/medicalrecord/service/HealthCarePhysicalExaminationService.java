package com.health.medicalrecord.service;

import java.io.BufferedInputStream;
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

import com.health.common.dto.FileUploadResponse;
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
import com.health.medicalrecord.dto.ListFavPhysicalExaminationDTO;
import com.health.medicalrecord.dto.ListPhysicalExaminationDTO;
import com.health.medicalrecord.repository.HealthCarePhysicalExaminationAssignRepository;
import com.health.medicalrecord.repository.HealthCarePhysicalExaminationRepository;
import com.health.model.entity.DataResource;
import com.health.model.entity.HealthCarePhysicalExamination;
import com.health.model.entity.HealthCarePhysicalExaminationAssign;
import com.health.patient.repository.PatientRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCarePhysicalExaminationService {
	
    private final HealthCarePhysicalExaminationRepository physicalExaminationRepository;
    private final HealthCarePhysicalExaminationAssignRepository physicalExaminationAssignRepository;
    private final DataResourceRepository dataResourceRepository;
    private final PatientRepository patientRepo;
    private final HealthCareVisitRepository healthCareVisitRepo;

	private final MongoDBService mongoDBService;
    private final CommonService commonService;
    private final HealthCareAuditService auditService;
    private final HealthCareVisitService healthCareVisitService;
    private final AsyncMongoService asyncMongoService;
    
    private static final String MODULE_NAME = "Physical Examination";
    
    
    public ResponseEntity<List<Map<String, Object>>> getListPhysicalExamination(String healthCareVisitId) {
        // Step 1: Fetch physical examination data from DB
    	commonService.validateExistence(healthCareVisitId, healthCareVisitRepo::findById);
        List<ListPhysicalExaminationDTO> list = physicalExaminationRepository.findAllPhysicalExaminationByVisitId(healthCareVisitId);

        // Step 2: Extract resource IDs
        List<String> resourceIds = list.stream()
                .map(ListPhysicalExaminationDTO::getDataResourceId)
                .filter(Objects::nonNull).toList();

        // Step 3: Fetch files from MongoDB
        List<ReadFileDTO> fileList = mongoDBService.getFiles(AppConstants.MONGO_DB_PHY_EXAM, resourceIds);

        // Step 4: Map resourceId to corresponding ReadFileDTO using list index (order-preserved)
        Map<String, ReadFileDTO> fileMap = fileList.stream()
                .filter(file -> file.getResourceId() != null)
                .collect(Collectors.toMap(ReadFileDTO::getResourceId, Function.identity()));

        // Step 5: Combine DB + file info into response
        List<Map<String, Object>> response = new ArrayList<>();
        for (ListPhysicalExaminationDTO dto : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("imageId", dto.getImageId());
            item.put("dataResourceId", dto.getDataResourceId());
            item.put("fileName", dto.getFileName());
            item.put("type", dto.getType());
            item.put("bodyPart", dto.getBodyPart());
            item.put("physicalFinding", dto.getPhysicalFinding());
            item.put("physicalNotes", dto.getPhysicalNotes());
            item.put("hashValue", dto.getHashValue());
            item.put("createdStamp", dto.getCreatedStamp());
            item.put("lastUpdatedStamp", dto.getLastUpdatedStamp());
            item.put("userFullName", dto.getUserFullName());

            // Attach file info if available
            ReadFileDTO fileDTO = fileMap.get(dto.getDataResourceId());
            if (!Utils.isEmpty(fileDTO)) {
                // Consider skipping fileContent if not needed in frontend to reduce payload size
                item.put("fileContent", fileDTO.getFileContent()); // optional
                item.put("contentType", fileDTO.getContentType());
                item.put("fileSize", fileDTO.getFileSize());
            }

            response.add(item);
        }

        return ResponseEntity.ok(response);
    }
    
    @Transactional
    public ResponseEntity<Object> savePhysicalExamination(String imageId, String patientPartyId,
            String healthCareVisitId, String finding, String notes, String bodyPart, String addFavourites,
            MultipartFile file) {

        Timestamp currentTime = Utils.getSQLTimestamp();
        String action;
        String finalImageId;
        AtomicReference<String> uploadedDataResourceId = new AtomicReference<>(null);
        AtomicReference<String> visitIdRef = new AtomicReference<>(null);
        List<CompletableFuture<?>> asyncOperations = new ArrayList<>();
        
        if (Utils.isEmpty(imageId)) {
            // CREATE
            action = "Create";
            
            ResponseEntity<Object> validationRes = validatePhysicalExamination(finding, notes, bodyPart, file);
            if(!Utils.isEmpty(validationRes)) {
            	return validationRes;
            }
            
            finalImageId = commonService.getNextSequenceValue("HEALTH_CARE_IMAGE_DATA_RESOURCE");

            commonService.validateExistence(patientPartyId, patientRepo::findById);
            
            String finalHealthCareVisitId = Utils.isEmpty(healthCareVisitId)
                    ? healthCareVisitService.createHealthRecord(patientPartyId)
                    : healthCareVisitService.updateHealthRecord(healthCareVisitId);

            visitIdRef.set(finalHealthCareVisitId);

            var physicalExamination = new HealthCarePhysicalExamination();
            physicalExamination.setImageId(finalImageId);
            physicalExamination.setPatientPartyId(patientPartyId);
            physicalExamination.setHealthCareVisitId(finalHealthCareVisitId);
            physicalExamination.setPartyIdFrom(CurrentUserUtils.getGrandParentId());
            physicalExamination.setType("Physical Image Attachment");
            physicalExamination.setUserFullName(CurrentUserUtils.getFullName());

            try {
                if (Utils.isValidFile(file)) {
                    String dataResourceId = commonService.getNextSequenceValue("DATA_RESOURCE_ID");

                    //String sha256Hash = asyncMongoService.generateSHA256Async(file.getInputStream()).get();
                    CompletableFuture<Void> uploadFuture = asyncMongoService.uploadAsync(AppConstants.MONGO_DB_PHY_EXAM, dataResourceId, file);
                    asyncOperations.add(uploadFuture);
                    uploadedDataResourceId.set(dataResourceId);
                    
                    saveDataResourceTable(dataResourceId, currentTime);
                    setImageMetadata(physicalExamination, file, null, dataResourceId);
                } else {
                    physicalExamination.setFileSize(0L);
                }

                setCommonFields(physicalExamination, finding, notes, bodyPart, currentTime);
                physicalExaminationRepository.save(physicalExamination);

            } catch (Exception e) {
                if (!Utils.isEmpty(uploadedDataResourceId.get())) {
                    try {
                    	CompletableFuture.runAsync(() -> 
                    		mongoDBService.deleteFile(AppConstants.MONGO_DB_PHY_EXAM, uploadedDataResourceId.get())
                    	);
                    } catch (Exception rollbackEx) {
                        log.error("Failed to rollback MongoDB file upload during create failure", rollbackEx);
                    }
                }
                log.error("Create physical examination failed", e);
                throw new GlobalException(e.getMessage());
            }

        } else {
        	// UPDATE
        	action = "Update";
        	finalImageId = imageId;
        	
            ResponseEntity<Object> validationRes = validatePhysicalExamination(finding, notes, bodyPart, file);
            if(!Utils.isEmpty(validationRes)) {
            	return validationRes;
            }

        	physicalExaminationRepository.findById(imageId).ifPresentOrElse(physicalExam -> {
        	    String oldDataResourceId = physicalExam.getDataResourceId();
                String oldHashValue = physicalExam.getHashValue();
                String oldFileName = physicalExam.getFileName();
                Long oldFileSize = physicalExam.getFileSize();
        	    ReadFileDTO oldFileDTO = new ReadFileDTO();
        	    MultipartFile oldFile = null;
        	    boolean fileUpdated = false;

                physicalExam.setFileName(null);
                physicalExam.setHashValue(null);
                physicalExam.setFileSize(null);
                
        	    try {
    	            String dataResourceIdToUse = oldDataResourceId;
        	        if (Utils.isValidFile(file)) {
        	        	String newHash = mongoDBService.generateSHA256Hash(new BufferedInputStream(file.getInputStream(), 1024 * 1024));
                        if (!newHash.equals(oldHashValue)) {
                        	if (!Utils.isEmpty(oldDataResourceId)) {
                                CompletableFuture<MultipartFile> futureFile = asyncMongoService.getAndSetFile(AppConstants.MONGO_DB_PHY_EXAM, oldDataResourceId, oldFileDTO);
                                oldFile = futureFile.get();
                                // Delete old file async
                                mongoDBService.deleteFile(AppConstants.MONGO_DB_PHY_EXAM, oldDataResourceId);
                        	} else {
            	                dataResourceIdToUse = commonService.getNextSequenceValue("DATA_RESOURCE_ID");
                        	}

                        	CompletableFuture<Void> uploadFuture = asyncMongoService.uploadAsync(AppConstants.MONGO_DB_PHY_EXAM, dataResourceIdToUse, file);
                        	asyncOperations.add(uploadFuture);
                        	uploadedDataResourceId.set(dataResourceIdToUse);

            	            if (Utils.isEmpty(oldDataResourceId)) {
    	                        saveDataResourceTable(dataResourceIdToUse, currentTime);
            	            }
            	            
            	            setImageMetadata(physicalExam, file, newHash, dataResourceIdToUse);
            	            fileUpdated = true;
                        } else {
                        	physicalExam.setFileName(oldFileName);
                        	physicalExam.setHashValue(oldHashValue);
                        	physicalExam.setFileSize(oldFileSize);
                        }
        	        }
        	        
        	        physicalExam.setDataResourceId(file == null || file.isEmpty() ? null : dataResourceIdToUse);
        	        setCommonFields(physicalExam, finding, notes, bodyPart, currentTime);
        	        physicalExam.setUserFullName(CurrentUserUtils.getFullName());
        	        physicalExaminationRepository.save(physicalExam);
        	        if ((file == null || file.isEmpty()) && !Utils.isEmpty(oldDataResourceId)) {
                        dataResourceRepository.deleteById(oldDataResourceId);
                	}
        	        visitIdRef.set(healthCareVisitService.updateHealthRecord(physicalExam.getHealthCareVisitId()));
        	    } catch (Exception ex) {
        	        if (fileUpdated && Utils.isValidFile(oldFile) && !Utils.isEmpty(oldDataResourceId)) {
        	            try {
        	            	CompletableFuture<Void> uploadFuture = asyncMongoService.uploadAsync(AppConstants.MONGO_DB_PHY_EXAM, oldDataResourceId, oldFile);
        	            	asyncOperations.add(uploadFuture);
        	            } catch (Exception rollbackEx) {
        	                log.error("MongoDB rollback failed after update error", rollbackEx);
        	            }
        	        }
        	        log.error("Update physical examination failed", ex);
        	        throw new GlobalException(ex.getMessage());
        	    }

        	}, () -> {
        	    throw new GlobalException(ResponseMessage.UPDATE_FAILED);
        	});
        }

        if ("true".equalsIgnoreCase(addFavourites)) {
            saveOrUpdateFavouritePhysicalExamination(null, finding, notes, bodyPart, file);
        }

        auditService.ehrAuditLog(MODULE_NAME, action, visitIdRef.get(), patientPartyId, finalImageId);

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
                ? ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("imageId", finalImageId, "healthCareVisitId", visitIdRef.get()), ResponseMessage.SAVE_SUCCESS))
                : ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("healthCareVisitId", visitIdRef.get()), ResponseMessage.UPDATE_SUCCESS));
    }

    @Transactional
    public ResponseEntity<Object> deletePhysicalExamination(String imageId) {
        physicalExaminationRepository.findById(imageId).ifPresentOrElse(image -> {
        	String resourceId = image.getDataResourceId();
            physicalExaminationRepository.deleteById(imageId);
            //Audit
            healthCareVisitService.updateHealthRecord(image.getHealthCareVisitId());
            auditService.ehrAuditLog(MODULE_NAME, "Delete", image.getHealthCareVisitId(), image.getPatientPartyId(), imageId);
            if (!Utils.isEmpty(resourceId)) {
                dataResourceRepository.deleteById(resourceId);
                CompletableFuture.runAsync(() -> 
	                mongoDBService.deleteFile(AppConstants.MONGO_DB_PHY_EXAM, resourceId)
	            );
            }
        }, () -> {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
        });
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
    }
    
    public ResponseEntity<List<Map<String, Object>>> getListFavouritePhysicalExamination(String search) {
        // Step 1: Fetch physical examination data from DB
        List<ListFavPhysicalExaminationDTO> list = physicalExaminationAssignRepository.findAllFavouritePhysicalExaminationByPartyId(CurrentUserUtils.getGrandParentId(), search);

        // Step 2: Extract resource IDs
        List<String> resourceIds = list.stream()
                .map(ListFavPhysicalExaminationDTO::getDataResourceId)
                .filter(Objects::nonNull).toList();

        // Step 3: Fetch files from MongoDB
        List<ReadFileDTO> fileList = mongoDBService.getFiles(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN, resourceIds);

        // Step 4: Map resourceId to corresponding ReadFileDTO using list index (order-preserved)
        Map<String, ReadFileDTO> fileMap = new HashMap<>();
        for (int i = 0; i < resourceIds.size(); i++) {
            fileMap.put(resourceIds.get(i), fileList.get(i));
        }

        // Step 5: Combine DB + file info into response
        List<Map<String, Object>> response = new ArrayList<>();
        for (ListFavPhysicalExaminationDTO dto : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("assignId", dto.getAssignId());
            item.put("dataResourceId", dto.getDataResourceId());
            item.put("fileName", dto.getFileName());
            item.put("bodyPart", dto.getBodyPart());
            item.put("physicalFinding", dto.getPhysicalFinding());
            item.put("physicalNotes", dto.getPhysicalNotes());

            // Attach file info if available
            ReadFileDTO fileDTO = fileMap.get(dto.getDataResourceId());
            if (!Utils.isEmpty(fileDTO)) {
                // Consider skipping fileContent if not needed in frontend to reduce payload size
                item.put("fileContent", fileDTO.getFileContent()); // optional
                item.put("contentType", fileDTO.getContentType());
                item.put("fileSize", fileDTO.getFileSize());
            }
            response.add(item);
        }
        return ResponseEntity.ok(response);
    }
    
    @Transactional
    public ResponseEntity<Object> saveFavouritePhysicalExamination(String assignId, String finding, String notes, String bodyPart, MultipartFile file) {
    	ResponseEntity<Object> validationRes = validatePhysicalExamination(finding, notes, bodyPart, file);
        if(Utils.isEmpty(validationRes)) {
        	return validationRes;
        }
        String action = saveOrUpdateFavouritePhysicalExamination(assignId, finding, notes, bodyPart, file);
        return "Create".equals(action)
                ? ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.SAVE_SUCCESS))
                : ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
    }
    
    @Transactional
    private String saveOrUpdateFavouritePhysicalExamination(String assignId, String finding, String notes, String bodyPart, MultipartFile file) {
        Timestamp currentTime = Utils.getSQLTimestamp();
        String action;
        String uploadedDataResourceId = null;

        if (Utils.isEmpty(assignId)) {
            // CREATE FLOW with rollback support
            action = "Create";
            String physicalExamAssignId = commonService.getNextSequenceValue("HEALTH_CARE_PHYSICAL_EXAMINATION_ASSIGN");

            try {
                HealthCarePhysicalExaminationAssign phyExamAssign = new HealthCarePhysicalExaminationAssign();

                if (file != null && !file.isEmpty()) {
                    String dataResourceId = commonService.getNextSequenceValue("DATA_RESOURCE_ID");

                    FileUploadResponse fileUpload = mongoDBService.uploadFile(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN, dataResourceId, file);
                    uploadedDataResourceId = dataResourceId;
                    
                    saveDataResourceTable(dataResourceId, currentTime);

                    phyExamAssign.setDataResourceId(fileUpload.getDataResourceId());
                    phyExamAssign.setFileName(fileUpload.getFileName());
                    phyExamAssign.setFileSize(fileUpload.getFileSize());
                }

                phyExamAssign.setHealthCarePhysicalExaminationAssignId(physicalExamAssignId);
                phyExamAssign.setPhysicalNotes(notes);
                phyExamAssign.setBodyPart(bodyPart);
                phyExamAssign.setPhysicalFinding(finding);
                phyExamAssign.setDoctorPartyId(CurrentUserUtils.getGrandParentId());
                physicalExaminationAssignRepository.save(phyExamAssign);

            } catch (Exception e) {
                if (!Utils.isEmpty(uploadedDataResourceId)) {
                    try {
                        mongoDBService.deleteFile(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN, uploadedDataResourceId);
                    } catch (Exception deleteEx) {
                        log.error("Failed to rollback MongoDB file upload during create failure", deleteEx);
                    }
                }
                throw e;
            }

        } else {
            // UPDATE FLOW (as previously refactored)
            action = "Update";

            physicalExaminationAssignRepository.findById(assignId).ifPresentOrElse(phyExam -> {
                String oldDataResourceId = phyExam.getDataResourceId();
                ReadFileDTO oldFileDTO = mongoDBService.getFile(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN, oldDataResourceId);
                MultipartFile oldFile = mongoDBService.convertToMultipartFile(oldFileDTO);
                boolean fileUpdated = false;

                try {
                    phyExam.setPhysicalFinding(finding);
                    phyExam.setPhysicalNotes(notes);
                    phyExam.setBodyPart(bodyPart);
                    
                    if(!Utils.isEmpty(oldDataResourceId)) {
                        mongoDBService.deleteFileStrict(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN, oldDataResourceId);
                        phyExam.setDataResourceId(null);
                        phyExam.setFileName(null);
                        phyExam.setFileSize(null);
                    }

                    if (file != null && !file.isEmpty()) {
                        FileUploadResponse fileUpload = mongoDBService.uploadFile(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN,
                                oldDataResourceId, file);

                        phyExam.setDataResourceId(fileUpload.getDataResourceId());
                        phyExam.setFileName(fileUpload.getFileName());
                        phyExam.setFileSize(fileUpload.getFileSize());

                        fileUpdated = true;
                    }

                    physicalExaminationAssignRepository.save(phyExam);

                } catch (Exception ex) {
                    if (fileUpdated && (file != null && !file.isEmpty())) {
                        try {
                            mongoDBService.uploadFile(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN,
                                    oldDataResourceId, oldFile);
                        } catch (Exception rollbackEx) {
                            log.error("MongoDB rollback failed after update error", rollbackEx);
                        }
                    }
                    throw ex;
                }

            }, () -> {
                throw new GlobalException(ResponseMessage.UPDATE_FAILED);
            });
        }

        return action;
    }
    
    @Transactional
	public ResponseEntity<Object> deleteFavouritePhysicalExamination(String physicalExamAssignId) {
		physicalExaminationAssignRepository.findById(physicalExamAssignId).ifPresentOrElse(assign -> {
			String resourceId = assign.getDataResourceId();
            if (!Utils.isEmpty(resourceId)) {
                dataResourceRepository.deleteById(resourceId);
            }
			physicalExaminationAssignRepository.deleteById(physicalExamAssignId);
            if (!Utils.isEmpty(resourceId)) {
                mongoDBService.deleteFileStrict(AppConstants.MONGO_DB_PHY_EXAM_ASSIGN, resourceId);
            }
        }, () -> {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
        });
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}
    
    private ResponseEntity<Object> validatePhysicalExamination(String finding, String notes, String bodyPart, MultipartFile file) {
    	if(Utils.isEmpty(finding) && Utils.isEmpty(notes) && Utils.isEmpty(bodyPart) && (file == null || file.isEmpty()))
    		return ResponseEntity.ok("No input provided.");
    	
    	if (file != null && !file.isEmpty()) {
    		String fileName = file.getOriginalFilename();
    		if(!fileName.toLowerCase().matches(".*\\.(jpeg|jpg|png)$")) {
        		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid file type. Only jpeg, jpg, or png files are allowed.");
    		}
    		
        	long maxFileSizeInBytes = 20L * 1024 * 1024;
            if (file.getSize() > maxFileSizeInBytes) {
                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "File size exceeds the maximum allowed limit of 20MB.");
            }
    	}
		return null;
    }
    
    private void setCommonFields(HealthCarePhysicalExamination exam, String finding, String notes, String bodyPart, Timestamp fromDate) {
        exam.setPhysicalFinding(finding);
        exam.setPhysicalNotes(notes);
        exam.setBodyPart(bodyPart);
        exam.setFromDate(fromDate);
    }

    private void setImageMetadata(HealthCarePhysicalExamination exam, MultipartFile file, String sha256Hash, String dataResourceId) {
        exam.setDataResourceId(dataResourceId);
        exam.setFileName(file.getOriginalFilename());
        exam.setHashValue(sha256Hash);
        exam.setFileSize(file.getSize());
    }
    
    private void saveDataResourceTable(String dataResourceId, Timestamp currentTime) {
    	DataResource dataResource = new DataResource();
        dataResource.setDataResourceId(dataResourceId);
        dataResource.setDataResourceTypeId("IMAGE_OBJECT");
        dataResource.setCreatedDate(currentTime);
        dataResourceRepository.save(dataResource);
    }
    
}
