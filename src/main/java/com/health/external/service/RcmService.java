package com.health.external.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;


import com.health.common.service.CommonService;
import com.health.external.dto.RcmEnrollmentDto;
import com.health.external.dto.RcmEnrollmentGetDto;
import com.health.external.dto.RcmUserDetailsResponseDTO;
import com.health.external.repository.HospitalUserDetailsRepository;
import com.health.external.repository.RcmEnrollmentRepository;
import com.health.model.entity.RcmEnrollmentForm;
import com.health.util.CurrentUserUtils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RcmService {
    
    private final HospitalUserDetailsRepository hospitalUserDetailsRepository;
    private final RcmEnrollmentRepository rcmEnrollmentRepo;
    private final CommonService commonService;
    
    public List<RcmUserDetailsResponseDTO> getUserDetails(String searchString) {
        
        String partyId = CurrentUserUtils.getPartyId();
        return hospitalUserDetailsRepository.getRcmUserDetailsByPartyId(partyId, searchString);
    }

    @Transactional
    public void saveEnrollmentUser(RcmEnrollmentDto dto) {
        
        String partyIdFrom = CurrentUserUtils.getPartyId();

        RcmEnrollmentForm enrollment = new RcmEnrollmentForm();
        
        enrollment.setEnrollmentFormId(commonService.getNextSequenceValue("RCM_ENROLLMENT_ID"));
        enrollment.setPartyIdFrom(partyIdFrom);
        enrollment.setPartyId(dto.getPartyId());
        enrollment.setFirstName(dto.getFirstName());
        enrollment.setLastName(dto.getLastName());
        enrollment.setUserLoginId(dto.getUserLoginId());
        enrollment.setNpiNumber(dto.getNpiNumber());
        enrollment.setAddress1(dto.getAddress1());
        enrollment.setAddress2(dto.getAddress2());
        enrollment.setCity(dto.getCity());
        enrollment.setStateProvinceGeoId(dto.getState());
        enrollment.setPostalCode(dto.getZipCode());
        enrollment.setCountryGeoId(dto.getCountry());   
        
        enrollment.setStatusId("Not_Submitted");
        
        rcmEnrollmentRepo.save(enrollment);

    }
    
    @Transactional
    public boolean deleteEnrollment(String enrollmentId) {
        if (rcmEnrollmentRepo.existsById(enrollmentId)) {
            rcmEnrollmentRepo.deleteById(enrollmentId);
            return true;
        }
        return false;
    }

    public List<RcmEnrollmentGetDto> getByPartyIdFrom() {
        String partyIdFrom = CurrentUserUtils.getPartyId();
        List<RcmEnrollmentForm> entities = rcmEnrollmentRepo.findByPartyIdFrom(partyIdFrom);
        
        return entities.stream()
                .map(entity -> RcmEnrollmentGetDto.builder()
                        .enrollmentId(entity.getEnrollmentFormId())
                        .firstName(entity.getFirstName())
                        .lastName(entity.getLastName())
                        .userLoginId(entity.getUserLoginId())
                        .statusId(entity.getStatusId())
                        .build())
                .collect(Collectors.toList());
    }
    
    public Map<String, Object> rcmFormFinalize() {
        String partyIdFrom = CurrentUserUtils.getPartyId();
        int status = rcmEnrollmentRepo.updateFormStatusByPartyIdFrom(partyIdFrom);

        Map<String, Object> response = new HashMap<>();
        if (status > 0) {
            response.put("message", "Form submitted successfully");
            response.put("status", true);
        } else {
            response.put("message", "No form found to submit or already submitted");
            response.put("status", false);
        }
        return response;
    }
    
}
