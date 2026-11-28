package com.health.external.service;

import com.health.model.entity.BillingProvider;
import com.health.model.entity.PartyGroup;
import com.health.users.repository.PartyGroupRepository;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.BillingProviderRequestDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.repository.BillingProviderRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BillingProviderService {

    private final BillingProviderRepository billingProviderRepository;
    private final PartyGroupRepository partyGroupRepository;
    
    private final CommonService commonService;
    private final HealthCareAuditService auditService;
    
    private static final String MODULE_NAME = "Insurance";
    private static final String BILLING_MODULE_NAME = "Billing Provider";
    
    
    public BillingProviderRequestDTO getBillingProvider() {
        
        Optional <BillingProvider> optionalProvider =billingProviderRepository.findByPartyIdFrom(CurrentUserUtils.getGrandParentId());
        if(optionalProvider.isEmpty()) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Billing Provider not found.");
        }
        BillingProvider billingProvider = optionalProvider.get();
        
        
        BillingProviderRequestDTO dto = new BillingProviderRequestDTO();
        dto.setBillingProviderId(billingProvider.getBillingProviderId());
        dto.setProviderFirstName(billingProvider.getProviderFirstName());
        dto.setProviderLastName(billingProvider.getProviderLastName());
        dto.setOrganizationName(partyGroupRepository.findGroupNameByPartyId(CurrentUserUtils.getParentId()));
        dto.setDbaName(billingProvider.getDbaName());
        dto.setMobileCountryCode(billingProvider.getMobileCountryCode());
        dto.setMobileNumber(billingProvider.getMobileNumber());
        dto.setNpiType(billingProvider.getNpiType());
        dto.setNpiNumber(billingProvider.getNpiNumber());
        dto.setTaxIdType(billingProvider.getTaxIdType().name());  // Assuming TaxIdType is an enum
        dto.setTaxIdNumber(billingProvider.getTaxIdNumber());
        dto.setTaxonomyCode(billingProvider.getTaxonomyCode());
        dto.setAddressLine1(billingProvider.getAddressLine1());
        dto.setAddressLine2(billingProvider.getAddressLine2());
        dto.setCity(billingProvider.getCity());
        dto.setPostalCode(billingProvider.getPostalCode());
        dto.setStateProvinceGeoId(billingProvider.getStateProvinceGeoId());
        dto.setCountryGeoId(billingProvider.getCountryGeoId());
        dto.setSubmitterFirstName(billingProvider.getSubmitterFirstName());
        dto.setSubmitterLastName(billingProvider.getSubmitterLastName());
        dto.setSubmitterOrganizationName(billingProvider.getSubmitterOrganizationName());
        dto.setSubmitterMobileCountryCode(billingProvider.getSubmitterMobileCountryCode());
        dto.setSubmitterMobileNumber(billingProvider.getSubmitterMobileNumber());
        dto.setServiceCode(billingProvider.getServiceCode());
        dto.setCurrency(billingProvider.getCurrency());
        dto.setStatus(billingProvider.getStatus());
        return dto;

        
    }
    
    public ResponseEntity<Object> saveAndUpdateBillingProvider(BillingProviderRequestDTO dto) {
        
        
        boolean status = false;
        
        Optional<BillingProvider> billingProvider = billingProviderRepository.findById(dto.getBillingProviderId());
        
        BillingProvider provider;
        if(billingProvider.isPresent()) {
            provider = billingProvider.get();
        }
        else {
            provider = new BillingProvider();
            provider.setBillingProviderId(commonService.getNextSequenceValue("BILLING_PROVIDER_ID"));
            status = true;
        }
        
        provider.setPartyIdFrom(CurrentUserUtils.getGrandParentId());
        provider.setPartyId(CurrentUserUtils.getPartyId());
        provider.setProviderFirstName(dto.getProviderFirstName());
        provider.setProviderLastName(dto.getProviderLastName());
        
        Optional<PartyGroup> optionalPartyGroup = partyGroupRepository.findByPartyId(CurrentUserUtils.getParentId());
        PartyGroup partyGroup;
        if(optionalPartyGroup.isEmpty()) {
            partyGroup = new PartyGroup();
            partyGroup.setPartyId(CurrentUserUtils.getParentId());
            partyGroup.setGroupName(dto.getOrganizationName());
        }
        else {
            partyGroup = optionalPartyGroup.get();
            partyGroup.setGroupName(dto.getOrganizationName());
        }
        partyGroupRepository.save(partyGroup);
        provider.setOrgName(partyGroup.getGroupName());
        provider.setDbaName(dto.getDbaName());
        if (!Utils.isEmpty(dto.getMobileNumber())) {
//            Map<String, String> phoneDetails = Utils.getPhoneNumberDetails(dto.getMobileCountryCode() + dto.getMobileNumber(), dto.getMobileCountryCode());
            provider.setMobileCountryCode(dto.getMobileCountryCode());
//            provider.setMobileNumber(phoneDetails.get("nationalNumber"));
            provider.setMobileNumber(dto.getMobileNumber());
        }
        provider.setMobileCountryCode(dto.getMobileCountryCode());
        provider.setMobileNumber(dto.getMobileNumber());
        provider.setNpiNumber(dto.getNpiNumber());
        provider.setNpiType(dto.getNpiType());
        provider.setTaxIdType(BillingProvider.TaxIdType.valueOf(dto.getTaxIdType()));
        provider.setTaxIdNumber(dto.getTaxIdNumber());
        provider.setTaxonomyCode(dto.getTaxonomyCode());
        provider.setAddressLine1(dto.getAddressLine1());
        provider.setAddressLine2(dto.getAddressLine2());
        provider.setCity(dto.getCity());
        provider.setPostalCode(dto.getPostalCode());
        provider.setStateProvinceGeoId(dto.getStateProvinceGeoId());
        provider.setCountryGeoId(dto.getCountryGeoId());
        provider.setSubmitterFirstName(dto.getSubmitterFirstName());
        provider.setSubmitterLastName(dto.getSubmitterLastName());
        provider.setSubmitterOrganizationName(dto.getSubmitterOrganizationName());
        
        if (!Utils.isEmpty(dto.getSubmitterMobileNumber())) {
//            Map<String, String> phoneDetails = Utils.getPhoneNumberDetails(dto.getPrimaryMobileCountryCode() + dto.getPrimaryMobileNumber(), dto.getPrimaryMobileCountryCode());
            provider.setSubmitterMobileCountryCode(dto.getSubmitterMobileCountryCode());
//            provider.setPrimaryMobileNumber(phoneDetails.get("nationalNumber"));
            provider.setSubmitterMobileNumber(dto.getSubmitterMobileNumber());
        }

        provider.setServiceCode(dto.getServiceCode());
        provider.setCurrency(dto.getCurrency());

        
        billingProviderRepository.save(provider);
        
        dto.setBillingProviderId(provider.getBillingProviderId());
        
        String description = provider.getProviderFirstName()+" "+provider.getProviderLastName()+" - "+BILLING_MODULE_NAME;
        
        if(status) {
            description += " created.";
            auditService.commonAuditLog(MODULE_NAME,BILLING_MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
           return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)); 
        }
        else {
            description += " edited.";
            auditService.commonAuditLog(MODULE_NAME,BILLING_MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
           return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS)); 
        }
    }
    
    
    public ResponseEntity<Object> deleteBillingProvider(String billingProviderId) {
        
        Optional<BillingProvider> billingProvider = billingProviderRepository.findById(billingProviderId);
        
        if(billingProvider.isEmpty()) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Billing Provider not found with ID: " + billingProviderId);
        }
        
        billingProviderRepository.deleteById(billingProviderId);
        
        String description = billingProvider.get().getProviderFirstName()+" "+billingProvider.get().getProviderFirstName()+" - "+BILLING_MODULE_NAME+" deleted.";
        auditService.commonAuditLog(MODULE_NAME,BILLING_MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);
        
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
    }
    

    
}
