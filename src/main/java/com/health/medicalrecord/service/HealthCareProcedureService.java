package com.health.medicalrecord.service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.common.repository.CptRepository;
import com.health.common.repository.DescriptionSRepository;
import com.health.common.repository.HcpcsRepository;
import com.health.common.repository.HospitalProcedureCodeRepository;
import com.health.common.repository.Icd10PcsRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.ListFavouriteProcedureDTO;
import com.health.medicalrecord.dto.ListProcedureDTO;
import com.health.medicalrecord.dto.ProcedureAssignRequestDTO;
import com.health.medicalrecord.dto.ProcedureDTO;
import com.health.medicalrecord.dto.ProcedureRequestDTO;
import com.health.medicalrecord.repository.HealthCareDeliveryRepository;
import com.health.medicalrecord.repository.HealthCareProcedureAssignRepository;
import com.health.medicalrecord.repository.HealthCareProcedureRepository;
import com.health.model.entity.HealthCareDelivery;
import com.health.model.entity.HealthCareProcedure;
import com.health.model.entity.HealthCareProcedureAssign;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.health.common.repository.ModuleLabelRepository;

@Service
@RequiredArgsConstructor
public class HealthCareProcedureService {

	private final HealthCareProcedureRepository procedureRepo;
	private final HealthCareProcedureAssignRepository procedureAssignRepo;
	private final HealthCareDeliveryRepository deliveryRepo;
	private final Icd10PcsRepository icd10PcsRepo;
	private final DescriptionSRepository descriptionSRepo;
	private final CptRepository cptRepository;
	private final HcpcsRepository hcpcsRepository;
	private final HospitalProcedureCodeRepository hospitalProcedureCodeRepos;
	private final MedicalrecordLabelService medicalrecordLabelService;
	
    private final HealthCareAuditService auditService;
	private final CommonService commonService;
	private final HealthCareVisitService healthCareVisitService;
	private final ModuleLabelRepository moduleLabelRepository;

	private static final String ICD_CODE = "ICD";
	private static final String CPT = "CPT";
	private static final String HCPCS = "HCPCS";
	private static final String SNOMED = "SNOMED";
	private static final String PRO_CODE = "PROCEDURE_CODE";
    private static final String MODULE_NAME = "Procedure";

	
	public ResponseEntity<List<Map<String, Object>>> getProcedureList(String visitId) {
		return ResponseEntity.ok(procedureRepo.findAllProcedureByVisitId(visitId).stream()
	            .map(this::mapToResponse).toList());
	}
	
	public ResponseEntity<List<Map<String, Object>>> getFavouriteProcedureList(String search , String labels) {
		    String role = CurrentUserUtils.getRole();
		    String partyId = CurrentUserUtils.getPartyId();
		    String parentPartyId = CurrentUserUtils.getGrandParentId();
		    List<String> doctorPartyIds = AppConstants.OWNER_ROLES.contains(role) ? List.of(partyId) : List.of(parentPartyId, partyId);
		    
		    if(Utils.isEmpty(labels)) {
		    	List<ListFavouriteProcedureDTO> procedureList = procedureAssignRepo.findAllFavouriteProcedureByPartyId(doctorPartyIds, search);
		    	 List<Map<String, Object>> response = procedureList.stream()
				            .map(p -> {
				                Map<String, Object> map = mapToResponse(p);
				                map.put("dataFrom",
				                        AppConstants.OWNER_ROLES.contains(role)
				                                ? null
				                                : p.getDoctorPartyId().equals(parentPartyId)
				                                    ? AppConstants.OWNER_ROLE
				                                    : AppConstants.DOCTOR_ROLE);
				                return map;
				            }).toList();
				    return ResponseEntity.ok(response);
	        }else {
	        	List<ListFavouriteProcedureDTO> procedureList = procedureAssignRepo.findAllFavouriteProcedureLabelsByPartyId(doctorPartyIds , labels);
	        	 List<Map<String, Object>> response = procedureList.stream()
	 		            .map(p -> {
	 		                Map<String, Object> map = mapToResponse(p);
	 		                map.put("dataFrom",
	 		                        AppConstants.OWNER_ROLES.contains(role)
	 		                                ? null
	 		                                : p.getDoctorPartyId().equals(parentPartyId)
	 		                                    ? AppConstants.OWNER_ROLE
	 		                                    : AppConstants.DOCTOR_ROLE);
	 		                return map;
	 		            }).toList();
	 		    return ResponseEntity.ok(response);
	        }
		    
//		    List<ListFavouriteProcedureDTO> procedureList = procedureAssignRepo.findAllFavouriteProcedureByPartyId(doctorPartyIds, search , labels);
//		    List<Map<String, Object>> response = procedureList.stream()
//		            .map(p -> {
//		                Map<String, Object> map = mapToResponse(p);
//		                map.put("dataFrom",
//		                        AppConstants.OWNER_ROLES.contains(role)
//		                                ? null
//		                                : p.getDoctorPartyId().equals(parentPartyId)
//		                                    ? AppConstants.OWNER_ROLE
//		                                    : AppConstants.DOCTOR_ROLE);
//		                return map;
//		            }).toList();
//		    return ResponseEntity.ok(response);
	}

	@Transactional
	public ResponseEntity<Object> saveProcedure(ProcedureRequestDTO dto) {
	    Timestamp currentTime = Utils.getSQLTimestamp();
	    String action;
	    String healthCareVisitId;
	    String procedureId;

	    // CREATE Flow
	    if (Utils.isEmpty(dto.getHealthCareProcedureId())) {
	        action = "Create";

	        HealthCareProcedure procedure = new HealthCareProcedure();
	        validateAndSetProcedureCode(dto, procedure);

	        procedureId = commonService.getNextSequenceValue("HEALTH_CARE_PROCEDURE");
	        String deliveryId = commonService.getNextSequenceValue("HEALTH_CARE_DELIVERY");

	        healthCareVisitId = Utils.isEmpty(dto.getHealthCareVisitId())
	                ? healthCareVisitService.createHealthRecord(dto.getPatientId())
	                : healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());

	        HealthCareDelivery delivery = new HealthCareDelivery();
	        delivery.setId(deliveryId);
	        delivery.setHealthCareVisitId(healthCareVisitId);
	        delivery.setPatientId(dto.getPatientId());
	        delivery.setFromDate(currentTime);
	        deliveryRepo.save(delivery);

	        procedure.setHealthCareProcedureId(procedureId);
	        procedure.setHealthCareDeliveryId(deliveryId);
	        procedure.setFromDate(currentTime);
	        procedure.setDescription(dto.getProcedureNotes());
	        procedure.setStatus(Utils.isEmpty(dto.getStatus()) ? "Select" : dto.getStatus());
	        procedure.setUpdatedTimestamp(currentTime);
	        procedure.setUserType(resolveUserType());
	        procedure.setUserFullname(CurrentUserUtils.getFullName());
	        procedureRepo.save(procedure);
	    } else {
	        action = "Update";
	        procedureId = dto.getHealthCareProcedureId();

	        procedureRepo.findById(procedureId).ifPresentOrElse(procedure -> {
		        procedure.setIcd10PcsId(null);
		        procedure.setCptId(null);
		        procedure.setHcpcsId(null);
		        procedure.setSnomedCt(null);
		        procedure.setProcedureCodeId(null);
		        procedure.setProcedureCode(null);
		        procedure.setPrice(null);
		        procedure.setShortDescription(null);

		        validateAndSetProcedureCode(dto, procedure);
		        procedure.setStatus(Utils.isEmpty(dto.getStatus()) ? "Select" : dto.getStatus());
		        procedure.setDescription(dto.getProcedureNotes());
		        procedure.setUpdatedTimestamp(currentTime);
		        procedure.setUserType(resolveUserType());
		        procedure.setUserFullname(CurrentUserUtils.getFullName());
		        procedureRepo.save(procedure);
		        
				Object[] visitAndPatientId = deliveryRepo.findVisitAndPatientByDeliveryId(procedure.getHealthCareDeliveryId()).get(0);
		        dto.setHealthCareVisitId(visitAndPatientId[0].toString());
		        dto.setPatientId(visitAndPatientId[1].toString());
	        }, () -> {
	        	throw new GlobalException(ResponseMessage.UPDATE_FAILED);
	        });
	        healthCareVisitId = healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());
	    }

	    if ("true".equalsIgnoreCase(dto.getAddFavourites())) {
	    	
	        addFavouriteProcedure(new ProcedureAssignRequestDTO(null, dto.getCodeType(), dto.getCodeId(), dto.getProcedureCode(), dto.getShortDescription(), dto.getPrice(), dto.getProcedureNotes()),dto.getLabels());
	    }

	    auditService.ehrAuditLog(MODULE_NAME, action, healthCareVisitId, dto.getPatientId(), procedureId);

	    return "Create".equals(action) ? ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("healthCareVisitId", healthCareVisitId, "procedureId", procedureId), ResponseMessage.SAVE_SUCCESS))
	    		: ResponseDTO.gsonResponse(ResponseDTO.success(Map.of("healthCareVisitId", healthCareVisitId), ResponseMessage.UPDATE_SUCCESS));
	}

	public ResponseEntity<Object> createFavouriteProcedure(ProcedureAssignRequestDTO requestDTO) {
		addFavouriteProcedure(requestDTO,List.of());
		if(Utils.isEmpty(requestDTO.getHealthCareProcedureAssignId())) {
			String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
			return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.SAVE_SUCCESS));
		} else {
			String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
    	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
			return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
		}
	}

	private void addFavouriteProcedure(ProcedureAssignRequestDTO requestDTO,List<String> labels) {
	    String doctorPartyId = CurrentUserUtils.getPartyId();
	    boolean isDuplicate = false;
		HealthCareProcedureAssign assign = new HealthCareProcedureAssign();
		assign.setIcd10PcsId(null);
		assign.setCptId(null);
		assign.setHcpcsId(null);
		assign.setSnomedCt(null);
		assign.setProcedureCodeId(null);
		assign.setProcedureCode(null);
		assign.setPrice(null);
		assign.setShortDescription(null);
		validateAndSetProcedureCode(requestDTO, assign);		
		if(Utils.isEmpty(requestDTO.getHealthCareProcedureAssignId())) {
			assign.setHealthCareProcedureAssignId(commonService.getNextSequenceValue("HEALTH_CARE_PROCEDURE_ASSIGN"));
			assign.setDoctorId(doctorPartyId);
			assign.setDescription(requestDTO.getProcedureNotes());
		} else {
			procedureAssignRepo.findById(requestDTO.getHealthCareProcedureAssignId()).ifPresentOrElse(procedureAssign -> {
				assign.setHealthCareProcedureAssignId(procedureAssign.getHealthCareProcedureAssignId()); 
				assign.setDoctorId(CurrentUserUtils.getPartyId());
				assign.setDescription(requestDTO.getProcedureNotes());
			}, () -> {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
			});
		}
		if (Utils.isEmpty(assign.getProcedureCodeId())
				&& Utils.isEmpty(assign.getIcd10PcsId())
				&& Utils.isEmpty(assign.getCptId())
				&& Utils.isEmpty(assign.getHcpcsId())
				&& Utils.isEmpty(assign.getSnomedCt())) {

				// Custom procedure check — all code IDs are null
				isDuplicate = procedureAssignRepo.existsCustomProcedureDescriptionOnly(
					doctorPartyId,
					assign.getHealthCareProcedureAssignId(),
					assign.getShortDescription()
				);
			} else {
				// Normal check
				isDuplicate = procedureAssignRepo.existsDuplicateProcedure(
					doctorPartyId,
					assign.getHealthCareProcedureAssignId(),
					assign.getIcd10PcsId(),
					assign.getCptId(),
					assign.getHcpcsId(),
					assign.getSnomedCt(),
					assign.getProcedureCodeId(),
					null
				);
			}
//		boolean isDuplicate = procedureAssignRepo.existsDuplicateProcedure( doctorPartyId,assign.getHealthCareProcedureAssignId(),assign.getIcd10PcsId(),assign.getCptId(), assign.getHcpcsId(),
//			                   assign.getSnomedCt(),assign.getProcedureCodeId(), Utils.isEmpty(assign.getProcedureCodeId()) ? assign.getShortDescription() : null
//			);
		if (isDuplicate) {
		    throw new GlobalException(ResponseMessage.FAVOURITE_ITEM_ALREADY_EXISTS,"Procedure already exists in favorites.");
		}
		procedureAssignRepo.save(assign);
		//List<String> labels1 = dto.getLabels();
        
    	medicalrecordLabelService.saveLabels(assign.getHealthCareProcedureAssignId(), "PROCEDURE", labels);
	}

	private <T> void validateAndSetProcedureCode(ProcedureDTO dto, T target) {
		String codeType = dto.getCodeType();
		String codeId = dto.getCodeId();
		String shortDescription = dto.getShortDescription();
		String description = dto.getProcedureNotes();

		if (Utils.isEmpty(codeId)) {
			// Special character validation for shortDescription when codeId is empty
			if (!Utils.isEmpty(shortDescription)) {
				if(shortDescription.length() > 200) {
					throw new GlobalException(ResponseMessage.INVALID_CODE_DESCRIPTION);
				}
			} else {
				throw new GlobalException(ResponseMessage.CODE_ID_NOT_FOUND);
			}
		} else {
			if (CurrentUserUtils.getPlan().contains("BASIC")) {
			    String procudeId = target instanceof HealthCareProcedure p
			            ? p.getHealthCareProcedureId() : target instanceof HealthCareProcedureAssign a
			                    ? a.getHealthCareProcedureAssignId()
			                    : null;
				
				if (Utils.isEmpty(procudeId)) {
			        throw new GlobalException(ResponseMessage.CODE_RESTRICTED_BY_PLAN);
			    }
			}
			switch (codeType) {
				case ICD_CODE -> validateCode(icd10PcsRepo.existsByIcd10PcsId(codeId), ResponseMessage.INVALID_ICD_CODE);
	            case CPT -> validateCode(cptRepository.existsByCptId(codeId), ResponseMessage.INVALID_CPT_CODE);
	            case HCPCS -> validateCode(hcpcsRepository.existsByHcpcsId(codeId), ResponseMessage.INVALID_HCPCS_CODE);
	            case SNOMED -> validateCode(descriptionSRepo.existsByConceptId(codeId), ResponseMessage.INVALID_SNOMED_CODE);
	            case PRO_CODE -> validateCode(hospitalProcedureCodeRepos.existsById(codeId), ResponseMessage.INVALID_PROCEDURE_CODE);
	            default -> throw new IllegalArgumentException("Unsupported code type: " + codeType);
			}
		}
		
		if (target instanceof HealthCareProcedure p) {
			mapToProcedure(dto, p);
		} else if (target instanceof HealthCareProcedureAssign a) {
			mapToAssign(dto, a);
		}

		// Trim description to 5000 characters if needed
		if (!Utils.isEmpty(description)) {
			dto.setProcedureNotes(description.length() > 5000 ? description.substring(0, 5000) : description);
		}
	}

	private void mapToProcedure(ProcedureDTO dto, HealthCareProcedure procedure) {
		switch (dto.getCodeType()) {
			case ICD_CODE -> procedure.setIcd10PcsId(dto.getCodeId());
			case CPT -> procedure.setCptId(dto.getCodeId());
			case HCPCS -> procedure.setHcpcsId(dto.getCodeId());
			case SNOMED -> procedure.setSnomedCt(dto.getCodeId());
			case PRO_CODE -> {
				procedure.setProcedureCodeId(dto.getCodeId());
				procedure.setProcedureCode(dto.getProcedureCode());
				procedure.setPrice(dto.getPrice());
			}
			default -> procedure.setDescription(dto.getProcedureNotes());
		}
		procedure.setShortDescription(dto.getShortDescription());
	}

	private void mapToAssign(ProcedureDTO dto, HealthCareProcedureAssign assign) {
		switch (dto.getCodeType()) {
			case ICD_CODE -> assign.setIcd10PcsId(dto.getCodeId());
			case CPT -> assign.setCptId(dto.getCodeId());
			case HCPCS -> assign.setHcpcsId(dto.getCodeId());
			case SNOMED -> assign.setSnomedCt(dto.getCodeId());
			case PRO_CODE -> {
				assign.setProcedureCodeId(dto.getCodeId());
				assign.setProcedureCode(dto.getProcedureCode());
				assign.setPrice(dto.getPrice());
			}
			default -> assign.setDescription(dto.getProcedureNotes());
		}
		assign.setShortDescription(dto.getShortDescription());
	}

	private void validateCode(boolean exists, ResponseMessage errorMessage) {
		if (!exists) {
			throw new GlobalException(errorMessage);
		}
	}

	private String resolveUserType() {
		String role = CurrentUserUtils.getRole();
		return switch (role) {
			case AppConstants.OWNER_ROLE, AppConstants.DOCTOR_ROLE -> "D";
			case AppConstants.USER_ROLE -> "U";
			default -> "O";
		};
	}
	
	private <T> Map<String, Object> mapToResponse(T target) {
        Map<String, Object> map = new HashMap<>();
        if (target instanceof ListFavouriteProcedureDTO p) {
            map.put("procedureAssignId", p.getProcedureAssignId());
            map.put("procedureNotes", p.getProcedureNotes());
            populateCodeDetails(p, map);
        } else if (target instanceof ListProcedureDTO a) {
            map.put("procedureId", a.getProcedureId());
            map.put("status", a.getStatus());
            map.put("procedureNotes", a.getProcedureNotes());
            populateCodeDetails(a, map);
            map.put("createdStamp", a.getCreatedStamp());
            map.put("lastUpdatedStamp", a.getLastUpdatedStamp());
            map.put("userFullName", a.getUserFullname());
            Set<String> labLabels = moduleLabelRepository.findLabelsByModuleAssignId(a.getProcedureId(), "PROCEDURE");
            map.put("labels", labLabels);
        }
        return map;
	}
	
	private void populateCodeDetails(Object dto, Map<String, Object> map) {
        CodeDetail detail = extractCodeDetail(dto);
        if (!Utils.isEmpty(detail)) {
            map.put("codeType", detail.codeType());
            map.put("codeId", detail.codeId());
            map.put("shortDescription", detail.shortDescription());
            map.put("price", detail.price());
            if (!Utils.isEmpty(detail.procedureCode())) {
                map.put("procedureCode", detail.procedureCode());
            }
        }
    }
	
	private CodeDetail extractCodeDetail(Object dto) {
	    String icd = null, cpt = null, hcpcs = null, snomed = null, procedureCodeId = null, procedureCode = null, shortDesc = null;
	    BigDecimal price = BigDecimal.ZERO;

	    if (dto instanceof ListProcedureDTO code) {
	        icd = code.getIcd();
	        cpt = code.getCpt();
	        hcpcs = code.getHcpcs();
	        snomed = code.getSnomed();
	        procedureCodeId = code.getProcedureCodeId();
	        procedureCode = code.getProcedureCode();
	        shortDesc = code.getShortDescription();
	        price = !Utils.isEmpty(code.getPrice()) ? code.getPrice() : BigDecimal.ZERO;
	    } else if (dto instanceof ListFavouriteProcedureDTO code) {
	        icd = code.getIcd();
	        cpt = code.getCpt();
	        hcpcs = code.getHcpcs();
	        snomed = code.getSnomed();
	        procedureCodeId = code.getProcedureCodeId();
	        procedureCode = code.getProcedureCode();
	        shortDesc = code.getShortDescription();
	        price = !Utils.isEmpty(code.getPrice()) ? code.getPrice() : BigDecimal.ZERO;
	    }

	    // Priority order: ICD > CPT > HCPCS > SNOMED > Procedure Code
	    if (!Utils.isEmpty(icd)) {
	        return new CodeDetail(ICD_CODE, icd, icd10PcsRepo.findShortDesByIcdId(icd), price, null);
	    } else if (!Utils.isEmpty(cpt)) {
	        return new CodeDetail(CPT, cpt, cptRepository.findShortDesByCptId(cpt), price, null);
	    } else if (!Utils.isEmpty(hcpcs)) {
	        return new CodeDetail(HCPCS, hcpcs, hcpcsRepository.findShortDesByHcpcsId(hcpcs), price, null);
	    } else if (!Utils.isEmpty(snomed)) {
	        return new CodeDetail(SNOMED, snomed, descriptionSRepo.findShortDesBySnomedId(snomed), price, null);
	    } else {
	        return new CodeDetail(PRO_CODE, procedureCodeId, shortDesc, price, procedureCode);
	    }
	}
	
	private record CodeDetail(
            String codeType,
            String codeId,
            String shortDescription,
            BigDecimal price,
            String procedureCode
    ) {}
	
	@Transactional
	public ResponseEntity<Object> deleteProcedure(String procedureId) {
		procedureRepo.findById(procedureId).ifPresentOrElse(procedure -> {
			procedureRepo.deleteByHealthCareProcedureId(procedure.getHealthCareProcedureId());
			Object[] visitAndPatientId = deliveryRepo.findVisitAndPatientByDeliveryId(procedure.getHealthCareDeliveryId()).get(0);
			deliveryRepo.deleteById(procedure.getHealthCareDeliveryId());   
			//Audit
			auditService.ehrAuditLog(MODULE_NAME, "Delete", Utils.isEmpty(visitAndPatientId[0]) ? null : visitAndPatientId[0].toString(), 
	        		Utils.isEmpty(visitAndPatientId[1]) ? null : visitAndPatientId[1].toString(), procedureId);
			healthCareVisitService.updateHealthRecord(visitAndPatientId[0].toString());
		}, () -> {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST);
        });
		return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
	}
	
	@Transactional
	public ResponseEntity<Object> deleteFavouriteProcedures(List<String> procedureAssignIds) {
	    if (Utils.isEmpty(procedureAssignIds)) 
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Procedure Assign IDs are missing");

	    List<HealthCareProcedureAssign> existingRecords = procedureAssignRepo.findAllById(procedureAssignIds);
	    if (existingRecords.isEmpty()) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND,"No matching Procedure Assign records found.");

	    Set<String> foundIds = existingRecords.stream().map(HealthCareProcedureAssign::getHealthCareProcedureAssignId) .collect(Collectors.toSet());
	    List<String> invalidIds = procedureAssignIds.stream().filter(id -> !foundIds.contains(id)) .toList();
	    procedureAssignRepo.deleteAllById(foundIds);
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedProcedureAssignIds", foundIds);
	    response.put("invalidProcedureAssignIds", invalidIds);
	    
	    //Audit Log
	    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(foundIds.size() > 1 ? "s" : "")+" deleted.";
	   	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

	
	public Page<Map<String, Object>> getProcedureHistory(String healthCareVisitId, String patientId, String search, Pageable pageable) {
		return procedureRepo.findAllProcedureByPartyId(healthCareVisitId, patientId, search, pageable)
                .map(this::mapToResponse);
	}
	
	public ResponseEntity<List<Map<String, Object>>> getCustomProcedureCode(String search) {
		return ResponseEntity.ok(commonService.medicalCodeResponseMapping(
				 hospitalProcedureCodeRepos.searchCustomProcedureCode(search, CurrentUserUtils.getGrandParentId(),false,Pageable.unpaged()), 
				 true));
	}
	
}
