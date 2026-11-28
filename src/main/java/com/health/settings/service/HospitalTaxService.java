package com.health.settings.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.model.entity.HospitalTax;
import com.health.model.entity.Product;
import com.health.settings.dto.HospitalTaxDTO;
import com.health.settings.dto.HospitalTaxListDTO;
import com.health.settings.repository.HospitalTaxRepository;
import com.health.settings.repository.ProductRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HospitalTaxService {
	
    private final CommonService commonService;
    private final ProductRepository productRepository;
    private final HospitalTaxRepository hospitalTaxRepository;
    private final HealthCareAuditService auditService;
    
    private static final String MODULE_NAME ="Settings";
	
	public ResponseEntity<Object> saveHospitalTax(HospitalTaxDTO dto) {
		String action ;
				
		if(Utils.isEmpty(dto.getTaxCodeId())) {
			dto.setTaxCodeId(commonService.getNextSequenceValue("TAX_CODE_ID"));
			dto.setProductId(commonService.getNextSequenceValue("PRODUCT_ID"));
            action = "Create";
		} else {
			Optional<HospitalTax> existingTaxOpt = hospitalTaxRepository.findById(dto.getTaxCodeId());
			if (!existingTaxOpt.isPresent()) {
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "Data not found with ID: " + dto.getTaxCodeId());
			} else {
			    HospitalTax existingTax = existingTaxOpt.get();
		        dto.setProductId(existingTax.getProduct().getProductId());
			}
            action = "Update";            
		}
		
	    Product product =  new Product();

	    product.setProductId(dto.getProductId());
	    product.setDescription(dto.getDescription());
	    product.setFixedAmount(dto.getTaxPercentage());
	    productRepository.save(product);

	    // Save or update HospitalTax
	    HospitalTax hospitalTax = new HospitalTax();

	    hospitalTax.setTaxCodeId(dto.getTaxCodeId());
	    hospitalTax.setHospitalPartyId(CurrentUserUtils.getGrandParentId());
	    hospitalTax.setProductId(dto.getProductId());
	    hospitalTax.setSetAsDefault(Boolean.TRUE.equals(dto.getSetAsDefault()) ? "Y" : "N");

	    hospitalTaxRepository.save(hospitalTax);

	    if(action.equals("Create")) {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Create", CurrentUserUtils.getGrandParentId(),null, "Charges/Taxes created");
	        return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
	    } else {
	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Update", CurrentUserUtils.getGrandParentId(),null, "Charges/Taxes edited");
	        return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
	    }
	}
	
	 public Page<HospitalTaxListDTO> getHospitalTaxList(String searchString, Pageable pageable) {
	        String hospitalPartyId = CurrentUserUtils.getGrandParentId();
	        String sanitized = !Utils.isEmpty(searchString) ? searchString.replaceAll("[^a-zA-Z0-9.\\s]", "") : "";
	        return hospitalTaxRepository.findByHospitalPartyIdWithSearch(hospitalPartyId,sanitized,pageable);
	    }
	 
	 @Transactional
	 public ResponseDTO<Object> deleteHospitalTaxes(List<Long> taxCodeIds) {
		    if (Utils.isEmpty(taxCodeIds)) 
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "TaxCodeIds is missing.");		    

		    List<HospitalTax> existingTaxes = hospitalTaxRepository.findByTaxCodeIdIn(taxCodeIds);
		    if (existingTaxes.isEmpty())
		        throw new GlobalException(ResponseMessage.NOT_FOUND, "No records found for the given TaxCodeIds.");

		    List<String> existingTaxCodeIds = existingTaxes.stream().map(HospitalTax::getTaxCodeId).collect(Collectors.toList());
		    List<String> existingProductIds = existingTaxes.stream().map(tax -> tax.getProduct().getProductId()).collect(Collectors.toList());
		    //List<Long> notFoundTaxCodeIds = taxCodeIds.stream().filter(id -> !existingTaxCodeIds.contains(id)).collect(Collectors.toList());

		    hospitalTaxRepository.deleteByTaxCodeIdIn(existingTaxCodeIds);
		    productRepository.deleteByProductIdIn(existingProductIds);

	        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Delete", CurrentUserUtils.getGrandParentId(),null, "Charges/Taxes deleted");
	        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
		}

}