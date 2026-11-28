package com.health.medicalrecord.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareAlertDTO;
import com.health.medicalrecord.dto.HealthCareAmendmentDTO;
import com.health.medicalrecord.repository.HealthCareAmendmentRepository;
import com.health.model.entity.HealthCareAlert;
import com.health.model.entity.HealthCareAmendment;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareAmendmentService {
    
    private final CommonService commonService;
    private final HealthCareVisitService healthCareVisitService;
    private final HealthCareAuditService auditService;
    private final HealthCareAmendmentRepository healthCareAmendmentRepository;
    private static final String MODULE_NAME = "Amendment";
    
    @Transactional
    public ResponseEntity<Object> saveandUpdateAmendment(HealthCareAmendmentDTO dto) {

        boolean isUpdate    = !Utils.isEmpty(dto.getHealthCareAmendmentId());
        String action       = isUpdate ? "Update" : "Create";
        String doctorName   = CurrentUserUtils.getFullName();

        if (isUpdate && !healthCareAmendmentRepository.existsById(dto.getHealthCareAmendmentId())) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "Amendment not found.");
        }

        String visitId = Utils.isEmpty(dto.getHealthCareVisitId())
                ? healthCareVisitService.createHealthRecord(dto.getPatientPartyId())
                : healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());

        dto.setHealthCareVisitId(visitId);

        String amendmentId = isUpdate ? dto.getHealthCareAmendmentId() : commonService.getNextSequenceValue("HEALTH_CARE_AMENDMENT");

        HealthCareAmendment amendment = isUpdate ? healthCareAmendmentRepository.findById(amendmentId).get() : new HealthCareAmendment();

        amendment.setHealthCareAmendmentId(amendmentId);
        amendment.setPartyId(dto.getPatientPartyId());
        amendment.setHealthCareVisitId(visitId);
        amendment.setSource(dto.getSource());
        amendment.setNotes(dto.getNotes());
        amendment.setStatus(dto.getStatus());
        amendment.setReason(dto.getReason());
        
        amendment.setUserType("D");
        amendment.setUserFullname(doctorName);
//        amendment.setStatus("ACTIVE");

        healthCareAmendmentRepository.save(amendment);

        auditService.ehrAuditLog(
                MODULE_NAME,
                action,
                visitId,
                dto.getPatientPartyId(),
                amendmentId
        );

        return ResponseDTO.gsonResponse(
                isUpdate ? ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS) : ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)
        );
        
    }
    
    @Transactional
    public ResponseDTO<Object> deleteAmendment(String healthCareAmendmentId) {

        if (Utils.isEmpty(healthCareAmendmentId))
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Amendment ID is missing for delete.");

        HealthCareAmendment amendment = healthCareAmendmentRepository.findById(healthCareAmendmentId)
                .orElseThrow(() -> new GlobalException(ResponseMessage.NOT_FOUND,
                        "No amendment found with the given ID."));

        String visitId = amendment.getHealthCareVisitId();
        String patientPartyId = amendment.getPartyId() != null ? amendment.getPartyId() : null;

        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, healthCareAmendmentId);

        healthCareAmendmentRepository.deleteById(healthCareAmendmentId);

        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    }

    public List<HealthCareAmendmentDTO> getAmendmentByVisitId(String visitId) {
        List<HealthCareAmendment> amendments = healthCareAmendmentRepository.findByHealthCareVisitId(visitId);
        List<HealthCareAmendmentDTO> list = new ArrayList<>();
        for (HealthCareAmendment a : amendments) {
            list.add(mapToDto(a));
        }
        return list;
    }

    public List<HealthCareAmendmentDTO> getAmendmentByPatientId(String patientPartyId) {
        List<HealthCareAmendment> amendments = healthCareAmendmentRepository.findByPartyId(patientPartyId);
        List<HealthCareAmendmentDTO> list = new ArrayList<>();
        for (HealthCareAmendment a : amendments) {
            list.add(mapToDto(a));
        }
        return list;
    }

    private HealthCareAmendmentDTO mapToDto(HealthCareAmendment dto) {
        HealthCareAmendmentDTO amendment = new HealthCareAmendmentDTO();
        amendment.setHealthCareAmendmentId(dto.getHealthCareAmendmentId());
        amendment.setPatientPartyId(dto.getPartyId());
        amendment.setHealthCareVisitId(dto.getHealthCareVisitId());
        amendment.setSource(dto.getSource());
        amendment.setNotes(dto.getNotes());
        amendment.setStatus(dto.getStatus());
        amendment.setReason(dto.getReason());
        amendment.setUserType(dto.getUserType());
        amendment.setUserFullName(dto.getUserFullname());
        dto.setStatus(dto.getStatus());

        return amendment;
    }
    
    
}
