package com.health.settings.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.health.common.repository.HospitalProcedureCodeRepository;
import com.health.common.repository.HospitalTestCodeRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.repository.HospitalDrugCodeRepository;
import com.health.model.entity.HospitalDrugCode;
import com.health.model.entity.HospitalItemCode;
import com.health.model.entity.HospitalProcedureCode;
import com.health.model.entity.HospitalTestCode;
import com.health.model.entity.Product;
import com.health.settings.dto.DeleteHospitalCodesDTO;
import com.health.settings.dto.HospitalCodesDTO;
import com.health.settings.repository.HospitalItemCodeRepository;
import com.health.settings.repository.ProductRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HospitalCodesService {
	
	private final CommonService commonService;
	private final ProductRepository productRepository;
	private final HospitalItemCodeRepository hospitalItemCodeRepository;
	private final HospitalProcedureCodeRepository hospitalProcedureCodeRepository;
	private final HospitalDrugCodeRepository hospitalDrugCodeRepository;
	private final HospitalTestCodeRepository hospitalTestCodeRepository;
    private final HealthCareAuditService auditService;
	
	private static final String MODULE_NAME = "Settings";
	private static final String ITEM_SERVICE = "Item/Service";
	private static final String  PROCEDURE= "Procedure";
	private static final String MEDICATION = "Medication";
	private static final String LAB_ORDER = "Lab-Order";

	
	public ResponseEntity<Object> saveCustomCode(@RequestBody HospitalCodesDTO dto) {
		
		if(CurrentUserUtils.getPlan().contains(AppConstants.BASIC)) 
			throw new GlobalException(ResponseMessage.PLAN_RESTRICTED);
			
		if(Utils.isEmpty(dto.getType()))
			throw new GlobalException(ResponseMessage.INVALID_INPUT,"Type is Missing.");
			
		switch (dto.getType().toLowerCase()) {
		    case "itemservice":
		    	return 	saveItemService(dto);
		    case "procedure":
		    	return saveProcedureCode(dto);
		    case "medication":
		    	return saveMedicationCode(dto);
		    case "laborder":
		    	return saveLabOrderCode(dto);
		        default:
		    }
			return null;
	}
	public Page<HospitalCodesDTO> getCustomCode(String type,String search, Pageable pageable) {
        String hospitalPartyId = CurrentUserUtils.getGrandParentId();
		if(Utils.isEmpty(type))
			throw new GlobalException(ResponseMessage.INVALID_INPUT,"Type is Missing.");
			
		switch (type.toLowerCase()) {
		    case "itemservice":
		    	return 	getItemService(hospitalPartyId, search,pageable);
		    case "procedure":
		    	return 	getProcedureCode(hospitalPartyId, search,pageable);
		    case "medication":
		    	return getMedicationCode(hospitalPartyId, search,pageable);
		    case "laborder":
		    	return getLabOrderCode(hospitalPartyId, search,pageable);
		        default:
		        	throw new GlobalException(ResponseMessage.INVALID_INPUT,"Invalid Type.");
		    }
	}
	
	public ResponseEntity<Object> deleteCustomCode(DeleteHospitalCodesDTO dto) {
		if(Utils.isEmpty(dto.getType()))
			throw new GlobalException(ResponseMessage.INVALID_INPUT,"Type is Missing.");
		
		switch (dto.getType().toLowerCase()) {
	    case "itemservice":
	    	return 	deleteItemService(dto);
	    case "procedure":
	    	return 	deleteProcedureCode(dto);
	    case "medication":
	    	return deleteMedicationCode(dto);
	    case "laborder":
	    	return deleteLabOrderCode(dto);
	        default:
	        	throw new GlobalException(ResponseMessage.INVALID_INPUT,"Invalid Type.");
	    }
	}

	// Item/Service Code
	  
	private ResponseEntity<Object> saveItemService(HospitalCodesDTO dto) {
	    String hospitalPartyId = CurrentUserUtils.getGrandParentId();
	    String itemCodeId = dto.getItemCodeId();
	    String itemCode = dto.getItemCode();

	    if (Utils.isEmpty(itemCode)) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Item/Service Code is Missing");

	    if (Utils.isEmpty(dto.getDescription())) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Item/Service name or description is Missing");
	    
	    if (Utils.isEmpty(dto.getPrice())) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Price is Missing");
	
	    boolean isCreate = Utils.isEmpty(itemCodeId) ? true : false;
	    String action = isCreate ? "Create" : "Update";

	    // Check for duplicate code
	    boolean duplicateExists = isCreate
	        ? hospitalItemCodeRepository.existsByItemCodeAndHospitalPartyId(itemCode, hospitalPartyId)
	        : hospitalItemCodeRepository.existsByItemCodeAndHospitalPartyIdAndItemCodeIdNot(itemCode, hospitalPartyId, itemCodeId);

	    if (duplicateExists) {
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Item/Service code already exists.");
	    }

	    // Prepare IDs
	    if (isCreate) {
	        dto.setItemCodeId(commonService.getNextSequenceValue("ITEM_CODE_ID"));
	        dto.setProductId(commonService.getNextSequenceValue("PRODUCT_ID"));
	    } else {
	        HospitalItemCode existing = hospitalItemCodeRepository.findById(itemCodeId).orElseThrow(
	            () -> new GlobalException(ResponseMessage.NOT_FOUND, "Item/Service data not found with ID: " + dto.getItemCodeId())
	        );	
	        dto.setProductId(existing.getProductID());
	    }

	    // Save product
	    Product product = new Product();
	    product.setProductId(dto.getProductId());
	    product.setDescription(dto.getDescription());
	    product.setFixedAmount(dto.getPrice());
	    productRepository.save(product);

	    // Save item code
	    HospitalItemCode item = new HospitalItemCode();
	    item.setItemCodeId(dto.getItemCodeId());
	    item.setProductID(dto.getProductId());
	    item.setItemCode(itemCode);
	    item.setHospitalPartyId(hospitalPartyId);
	    hospitalItemCodeRepository.save(item);

	    // Response
	    Map<String, Object> responseBody = Map.of(
	        "itemCodeId", dto.getItemCodeId(),
	        "productId", dto.getProductId(),
	        "type", dto.getType()
	    );
   
	    if(isCreate) {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,action, CurrentUserUtils.getGrandParentId(),null, ITEM_SERVICE + " code created.");
	    	return ResponseDTO.gsonResponse(ResponseDTO.created(responseBody, ResponseMessage.SAVE_SUCCESS));
	    } else {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,action, CurrentUserUtils.getGrandParentId(),null, ITEM_SERVICE + " code edited.");
	    	return ResponseDTO.gsonResponse(ResponseDTO.success(responseBody, ResponseMessage.UPDATE_SUCCESS));
	    }
	}

	
	private Page<HospitalCodesDTO> getItemService(String hospitalPartyId ,String search, Pageable pageable) {

		 Page<Object[]> resultPage = hospitalItemCodeRepository.searchByItemCode(hospitalPartyId, search, pageable);

		    return resultPage.map(obj -> {
		        HospitalCodesDTO dto = new HospitalCodesDTO();
		        dto.setItemCodeId((String) obj[0]);
		        dto.setItemCode((String) obj[1]);
		        dto.setProductId((String) obj[2]);
		        dto.setHospitalPartyId((String) obj[3]);
		        dto.setDescription((String) obj[4]);
		        dto.setPrice((BigDecimal) obj[5]);
		        dto.setType("item/service");
		        return dto;
	    });

	}
	
	public ResponseEntity<Object> deleteItemService(DeleteHospitalCodesDTO dto) {
	    if (Utils.isEmpty(dto.getIds()) || Utils.isEmpty(dto.getType())) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Invalid type or item IDs.");

	    List<Object[]> rows = hospitalItemCodeRepository.findItemCodeAndProductIdByIds(dto.getIds());

	    if (rows.isEmpty()) 
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No matching item/service records found.");
	    
	    Set<String> foundIds = rows.stream().map(row -> (String) row[0]).collect(Collectors.toSet());
	    List<String> invalidIds = dto.getIds().stream().filter(id -> !foundIds.contains(id)) .toList();
	    List<String> productIds = rows.stream().map(row -> (String) row[1]).filter(Objects::nonNull) .toList();

	    // Proceed with deletion
	    hospitalItemCodeRepository.deleteAllById(new ArrayList<>(foundIds));

	    if (!productIds.isEmpty()) {
	        productRepository.deleteAllById(productIds);
	    }

	    // Construct response
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedItemCodeIds", foundIds);
	    response.put("invalidItemCodeIds", invalidIds);
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Delete", CurrentUserUtils.getGrandParentId(),null, ITEM_SERVICE + " code deleted.");
		return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}
	
	//Procedure Code 
	
	public ResponseEntity<Object> saveProcedureCode(HospitalCodesDTO dto) {
	    String hospitalPartyId = CurrentUserUtils.getGrandParentId();
	    String procedureCodeId = dto.getProcedureCodeId();
	    String procedureCode = dto.getProcedureCode();

	    if (Utils.isEmpty(procedureCode)) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Procedure Code is Missing");

	    if (Utils.isEmpty(dto.getDescription())) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Procedure name or description is Missing");

	    if (Utils.isEmpty(dto.getPrice())) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Price is Missing");

	    boolean isCreate = Utils.isEmpty(procedureCodeId) ? true : false;
	    String action = isCreate ? "Create" : "Update";

	    boolean duplicateExists = isCreate
	        ? hospitalProcedureCodeRepository.existsByProcedureCodeAndHospitalPartyId(procedureCode, hospitalPartyId)
	        : hospitalProcedureCodeRepository.existsByProcedureCodeAndHospitalPartyIdAndIdNot(procedureCode, hospitalPartyId, procedureCodeId);

	    if (duplicateExists) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Procedure code already exists.");

	    HospitalProcedureCode entity = isCreate ? new HospitalProcedureCode()
	        : hospitalProcedureCodeRepository.findById(procedureCodeId)
	            .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND, "Procedure code not found with ID: " + procedureCodeId));

	    if (isCreate) {
	        dto.setProcedureCodeId(commonService.getNextSequenceValue("PROCEDURE_CODE_ID"));
	        entity.setId(dto.getProcedureCodeId());
	    }

	    entity.setProcedureCode(procedureCode);
	    entity.setShortDescription(dto.getDescription());
	    entity.setPrice(dto.getPrice());
	    entity.setHospitalPartyId(hospitalPartyId);

	    hospitalProcedureCodeRepository.save(entity);

	    Map<String, Object> responseBody = Map.of(
	        "procedureCodeId", entity.getId(),
	        "type", dto.getType()
	    );
    
	    if(isCreate) {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,action, CurrentUserUtils.getGrandParentId(),null, PROCEDURE + " code created.");
	    	return ResponseDTO.gsonResponse(ResponseDTO.created(responseBody, ResponseMessage.SAVE_SUCCESS));
	    } else {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,action, CurrentUserUtils.getGrandParentId(),null, PROCEDURE + " code edited.");
	    	return ResponseDTO.gsonResponse(ResponseDTO.success(responseBody, ResponseMessage.UPDATE_SUCCESS));
	    }
	}

	
	private Page<HospitalCodesDTO> getProcedureCode(String hospitalPartyId, String search, Pageable pageable) {

	    Page<Object[]> resultPage = hospitalProcedureCodeRepository.searchByProcedureCodeOrDescription(hospitalPartyId, search, pageable);

	    return resultPage.map(obj -> {
	        HospitalCodesDTO dto = new HospitalCodesDTO();
	        dto.setProcedureCodeId((String) obj[0]); // PROCEDURE_CODE_ID
	        dto.setProcedureCode((String) obj[1]);   // PROCEDURE_CODE
	        dto.setHospitalPartyId((String) obj[2]);
	        dto.setDescription((String) obj[3]); // SHORT_DESCRIPTION
	        dto.setPrice((BigDecimal) obj[4]);
	        dto.setType("procedure");
	        return dto;
	    });
	}
	
	public ResponseEntity<Object> deleteProcedureCode(DeleteHospitalCodesDTO dto) {
	    if (Utils.isEmpty(dto.getIds()) || Utils.isEmpty(dto.getType()))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Invalid type or procedure code IDs.");

	    List<HospitalProcedureCode> existingCodes = hospitalProcedureCodeRepository.findAllById(dto.getIds());

	    if (existingCodes.isEmpty())
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No matching procedure code records found.");

	    Set<String> foundIds = existingCodes.stream().map(HospitalProcedureCode::getId).collect(Collectors.toSet());
	    List<String> invalidIds = dto.getIds().stream().filter(id -> !foundIds.contains(id)).toList();

	    hospitalProcedureCodeRepository.deleteAllById(foundIds);

	    // Construct response
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedProcedureCodeIds", foundIds);
	    response.put("invalidProcedureCodeIds", invalidIds);

        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Delete", CurrentUserUtils.getGrandParentId(),null, PROCEDURE + " code deleted.");
	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

	// Medication code
	
	public ResponseEntity<Object> saveMedicationCode(HospitalCodesDTO dto) {
	    String hospitalPartyId = CurrentUserUtils.getGrandParentId();
	    String medicationCodeId = dto.getMedicationCodeId();
	    String medicationCode = dto.getMedicationCode();

	    if (Utils.isEmpty(medicationCode))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Medication Code is Missing");

	    if (Utils.isEmpty(dto.getDescription()))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Medication name or description is Missing");

	    if (Utils.isEmpty(dto.getPrice()))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Price is Missing");

	    boolean isCreate = Utils.isEmpty(medicationCodeId) ? true : false;
	    String action = isCreate ? "Create" : "Update";

	    // Duplicate check
	    boolean duplicateExists = isCreate
	        ? hospitalDrugCodeRepository.existsByDrugCodeAndHospitalPartyId(medicationCode, hospitalPartyId)
	        : hospitalDrugCodeRepository.existsByDrugCodeAndHospitalPartyIdAndDrugCodeIdNot(medicationCode, hospitalPartyId, medicationCodeId);

	    if (duplicateExists) {
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Medication code already exists.");
	    }

	    if (isCreate) {
	        dto.setMedicationCodeId(commonService.getNextSequenceValue("DRUG_CODE_ID"));
	        dto.setProductId(commonService.getNextSequenceValue("PRODUCT_ID"));
	    } else if (!hospitalDrugCodeRepository.existsById(medicationCodeId)) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Drug data not found with ID: " + medicationCodeId);
	    } else {
	        HospitalDrugCode existing = hospitalDrugCodeRepository.findById(medicationCodeId).orElseThrow(
	            () -> new GlobalException(ResponseMessage.NOT_FOUND, "Drug data not found with ID: " + medicationCodeId)
	        );
	        dto.setProductId(existing.getProduct().getProductId());
	    }

	    Product product = new Product();
	    product.setProductId(dto.getProductId());
	    product.setDescription(dto.getDescription());
	    product.setFixedAmount(dto.getPrice());
	    productRepository.save(product);

	    HospitalDrugCode drugCode = new HospitalDrugCode();
	    drugCode.setDrugCodeId(dto.getMedicationCodeId());
	    drugCode.setProduct(product);
	    drugCode.setHospitalPartyId(hospitalPartyId);
	    drugCode.setDrugCode(medicationCode);
	    drugCode.setCompany(dto.getCompany());
	    drugCode.setStrength(dto.getStrength());

	    hospitalDrugCodeRepository.save(drugCode);

	    Map<String, Object> response = Map.of(
	        "medicationCodeId", dto.getMedicationCodeId(),
	        "productId", dto.getProductId(),
	        "type", dto.getType()
	    );

	    if(isCreate) {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,action, CurrentUserUtils.getGrandParentId(),null, MEDICATION + " code created.");
	    	return ResponseDTO.gsonResponse(ResponseDTO.created(response, ResponseMessage.SAVE_SUCCESS));
	    } else {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,action, CurrentUserUtils.getGrandParentId(),null, MEDICATION + " code edited.");
	    	return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.UPDATE_SUCCESS));
	    }
	}

	public Page<HospitalCodesDTO> getMedicationCode(String hospitalPartyId, String search, Pageable pageable) {
	    search = Utils.isEmpty(search) ? "" : search;

	    Page<Object[]> resultPage = hospitalDrugCodeRepository.searchByMedicationCode(hospitalPartyId, search, pageable);

	    return resultPage.map(obj -> {
	        HospitalCodesDTO dto = new HospitalCodesDTO();
	        dto.setMedicationCodeId((String) obj[0]);      // drugCodeId
	        dto.setMedicationCode((String) obj[1]);        // drugCode
	        dto.setProductId((String) obj[2]);
	        dto.setHospitalPartyId((String) obj[3]);
	        dto.setDescription((String) obj[4]);
	        dto.setStrength((String) obj[5]);
	        dto.setPrice((BigDecimal) obj[6]);
	        dto.setCompany((String) obj[7]);
	        dto.setType("medication");
	        return dto;
	    });
	}

	public ResponseEntity<Object> deleteMedicationCode(DeleteHospitalCodesDTO dto) {
	    if (Utils.isEmpty(dto.getIds()) || Utils.isEmpty(dto.getType()))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Invalid type or medication code IDs.");

	    List<Object[]> rows = hospitalDrugCodeRepository.findDrugCodeAndProductIdByIds(dto.getIds());

	    if (rows.isEmpty())
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No matching medication code records found.");

	    Set<String> foundIds = rows.stream().map(row -> (String) row[0]).collect(Collectors.toSet());
	    List<String> invalidIds = dto.getIds().stream().filter(id -> !foundIds.contains(id)).toList();
	    List<String> productIds = rows.stream().map(row -> (String) row[1]).filter(Objects::nonNull).toList();

	    hospitalDrugCodeRepository.deleteAllById(new ArrayList<>(foundIds));

	    if (!productIds.isEmpty()) 
	        productRepository.deleteAllById(productIds);

	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedMedicationCodeIds", foundIds);
	    response.put("invalidMedicationCodeIds", invalidIds);

        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Delete", CurrentUserUtils.getGrandParentId(),null, MEDICATION + " code deleted.");
	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}
	
	//labOrder
	public ResponseEntity<Object> saveLabOrderCode(HospitalCodesDTO dto) {
	    String hospitalPartyId = CurrentUserUtils.getGrandParentId();
	    String labOrderCodeId = dto.getLabOrderCodeId();
	    String labOrderCode = dto.getLabOrderCode();

	    // Validate required fields
	    if (Utils.isEmpty(labOrderCode))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Lab Order Code is Missing");

	    if (Utils.isEmpty(dto.getDescription()))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Lab Order description is Missing");

	    if (Utils.isEmpty(dto.getPrice()))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Price is Missing");

	    boolean isCreate = Utils.isEmpty(labOrderCodeId) ? true : false;
	    String action = isCreate ? "Create" : "Update";

	    // Duplicate check
	    boolean duplicateExists = isCreate
	        ? hospitalTestCodeRepository.existsByTestCodeAndHospitalCodeId(labOrderCode, hospitalPartyId)
	        : hospitalTestCodeRepository.existsByTestCodeAndHospitalCodeIdAndTestCodeIdNot(labOrderCode, hospitalPartyId, labOrderCodeId);

	    if (duplicateExists) 
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Lab Order code already exists.");

	    if (isCreate) {
	        dto.setLabOrderCodeId(commonService.getNextSequenceValue("TEST_CODE_ID"));
	        dto.setProductId(commonService.getNextSequenceValue("PRODUCT_ID"));
	    } else if (!hospitalTestCodeRepository.existsById(labOrderCodeId)) {
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "Lab order not found with ID: " + labOrderCodeId);
	    } else {
	        HospitalTestCode existing = hospitalTestCodeRepository.findById(labOrderCodeId).orElseThrow(
	            () -> new GlobalException(ResponseMessage.NOT_FOUND, "Lab order not found with ID: " + labOrderCodeId)
	        );
	        dto.setProductId(existing.getProduct() != null ? existing.getProduct().getProductId() : null);
	    }

	    // Save product
	    Product product = new Product();
	    product.setProductId(dto.getProductId());
	    product.setDescription(dto.getDescription());
	    product.setFixedAmount(dto.getPrice());
	    productRepository.save(product);

	    // Save HospitalTestCode
	    HospitalTestCode labOrder = new HospitalTestCode();
	    labOrder.setTestCodeId(dto.getLabOrderCodeId());
	    labOrder.setProduct(product);
	    labOrder.setHospitalCodeId(hospitalPartyId);
	    labOrder.setTestCode(labOrderCode);
	    labOrder.setResult(dto.getResult());
	    labOrder.setResultUnit(dto.getResultUnit());
	    labOrder.setReferenceRange(dto.getReferenceRange());

	    hospitalTestCodeRepository.save(labOrder);

	    Map<String, Object> response = new HashMap<>();
	    response.put("labOrderCodeId", dto.getLabOrderCodeId());
	    response.put("productId", dto.getProductId());
	    response.put("type", dto.getType());

	    if (action.equals("Create")) {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Create", CurrentUserUtils.getGrandParentId(),null, LAB_ORDER + " code created.");
	        return ResponseDTO.gsonResponse(ResponseDTO.created(response, ResponseMessage.SAVE_SUCCESS));
	    } else {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", CurrentUserUtils.getGrandParentId(),null, LAB_ORDER + " code edited.");
	        return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.UPDATE_SUCCESS));
	    }
	}

	public Page<HospitalCodesDTO> getLabOrderCode(String hospitalPartyId, String search, Pageable pageable) {
	    search = Utils.isEmpty(search) ? "" : search;

	    Page<Object[]> resultPage = hospitalTestCodeRepository.searchByLabOrderCode(hospitalPartyId, search, pageable);

	    return resultPage.map(obj -> {
	        HospitalCodesDTO dto = new HospitalCodesDTO();
	        dto.setLabOrderCodeId((String) obj[0]);      // testCodeId
	        dto.setLabOrderCode((String) obj[1]);        // testCode
	        dto.setProductId((String) obj[2]);           // productId
	        dto.setHospitalPartyId((String) obj[3]);     // hospitalPartyId
	        dto.setDescription((String) obj[4]);         // product description
	        dto.setPrice((BigDecimal) obj[5]);           // product fixedAmount
	        dto.setResult((String) obj[6]);              //result
	        dto.setResultUnit((String) obj[7]);          //resultUnit
	        dto.setReferenceRange((String) obj[8]);      //referenceRange
	        dto.setType("laborder");
	        dto.setCodeType("TEST-CODE");
	        return dto;
	    });
	}

	public ResponseEntity<Object> deleteLabOrderCode(DeleteHospitalCodesDTO dto) {
	    if (Utils.isEmpty(dto.getIds()) || Utils.isEmpty(dto.getType()))
	        throw new GlobalException(ResponseMessage.INVALID_INPUT, "Invalid type or lab order code IDs.");

	    List<Object[]> rows = hospitalTestCodeRepository.findTestCodeAndProductIdByIds(dto.getIds());

	    if (rows.isEmpty())
	        throw new GlobalException(ResponseMessage.NOT_FOUND, "No matching lab order code records found.");

	    Set<String> foundIds = rows.stream().map(row -> (String) row[0]).collect(Collectors.toSet());
	    List<String> invalidIds = dto.getIds().stream().filter(id -> !foundIds.contains(id)).toList();
	    List<String> productIds = rows.stream().map(row -> (String) row[1]).filter(Objects::nonNull).toList();

	    hospitalTestCodeRepository.deleteAllById(new ArrayList<>(foundIds));

	    if (!productIds.isEmpty())
	        productRepository.deleteAllById(productIds);
	    
	    hospitalDrugCodeRepository.deleteAllById(new ArrayList<>(foundIds));

	    if (!productIds.isEmpty()) 
	        productRepository.deleteAllById(productIds);

	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedLabOrderCodeIds", foundIds);
	    response.put("invalidLabOrderCodeIds", invalidIds);

        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Delete", CurrentUserUtils.getGrandParentId(),null, LAB_ORDER + " code deleted.");
	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

}