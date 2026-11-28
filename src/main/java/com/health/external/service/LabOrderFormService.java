package com.health.external.service;

import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.external.dto.LabOrderFormRequestDTO;
import com.health.external.dto.LabOrderUserDetailsResponseDTO;
import com.health.external.repository.HospitalUserDetailsRepository;
import com.health.external.repository.LabOrderFormRepository;
import com.health.model.entity.LabOrderForm;
import com.health.util.CurrentUserUtils;

@Service
@RequiredArgsConstructor
public class LabOrderFormService {
    
    private final CommonService commonService;
    private final LabOrderFormRepository labOrderFormRepository;
    private final HospitalUserDetailsRepository hospitalUserDetailsRepository;


    public LabOrderForm createLabOrderForm(LabOrderFormRequestDTO dto) {
        LabOrderForm form = new LabOrderForm();
        String labOrderId = commonService.getNextSequenceValue("LAB_ORDER_ID");
        form.setLabOrderFormId(labOrderId);
        form.setPartyIdFrom(CurrentUserUtils.getPartyId());
        form.setPartyIdTo(dto.getPartyId());
        form.setFirstName(dto.getFirstName());
        form.setLastName(dto.getLastName());
        form.setEmailId(dto.getEmailId());
        form.setNpi(dto.getNpi());
        form.setLabOrderStatus("Form_Submitted");

        return labOrderFormRepository.save(form);
    }

    public Map<String, Object> deleteLabOrderForm(String labOrderFormId) {
        labOrderFormRepository.deleteById(labOrderFormId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User deleted successfully");
        response.put("status", true);
        return response;
        
    }
    
    public List<LabOrderForm> getAllForms() {
        return labOrderFormRepository.findByPartyIdFrom(CurrentUserUtils.getPartyId());
    }
    
    public List<LabOrderUserDetailsResponseDTO> getUserDetails(String searchString) {
        String partyId = CurrentUserUtils.getPartyId();
        return hospitalUserDetailsRepository.getLabUserDetailsByPartyId(partyId, searchString);
    }
    
}
