package com.health.medicalrecord.service;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.HealthCareVisitService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.medicalrecord.dto.HealthCareUrologyDTO;
import com.health.medicalrecord.repository.HealthCareUrologyRepository;
import com.health.model.entity.HealthCareUrology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareUrologyService {

    private final HealthCareVisitService healthCareVisitService;
    private final CommonService commonService;
    private final HealthCareAuditService auditService;
    private final HealthCareUrologyRepository healthCareUrologyRepository;

    private static final String MODULE_NAME = "Urology";

    public HealthCareUrologyDTO getUrology(String visitId) {
        if (Utils.isEmpty(visitId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Visit Id is missing or invalid.");
        }
        HealthCareUrology urology = healthCareUrologyRepository.findByHealthCareVisitId(visitId).orElse(null);
        if (urology == null) {
            return null;
        }
        HealthCareUrologyDTO dto = new HealthCareUrologyDTO();
        dto.setHealthCareUrologyId(urology.getHealthCareUrologyId());
        dto.setHealthCareVisitId(urology.getHealthCareVisitId());
        dto.setPartyId(urology.getPartyId());
        dto.setDoctorPartyId(urology.getDoctorPartyId());
        dto.setPresentingComplaint(Utils.convertStringToArray(urology.getPresentingComplaint()));
        dto.setPainLocation(urology.getPainLocation());
        dto.setPainSeverity(urology.getPainSeverity());
        dto.setPainCharacter(urology.getPainCharacter());
        dto.setAggravatingFactors(urology.getAggravatingFactors());
        dto.setVoidingPattern(urology.getVoidingPattern());
        dto.setNocturia(urology.getNocturia());
        dto.setUrineColour(urology.getUrineColour());
        dto.setUrineOdour(urology.getUrineOdour());
        dto.setUrineSediment(urology.getUrineSediment());
        dto.setUrineBlood(urology.getUrineBlood());
        dto.setCreateDated(urology.getCreatedStamp().toString());
	    dto.setLastUpdated(urology.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(urology.getDoctorPartyId()));
        return dto;
    }

    @Transactional
    public ResponseEntity<Object> saveAndUpdateUrology(HealthCareUrologyDTO dto) {
        String visitId = dto.getHealthCareVisitId();
        String patientPartyId = dto.getPartyId();
        String urologyId = dto.getHealthCareUrologyId();
        if (Utils.isEmpty(patientPartyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Patient PartyId is invalid");
        }
        String presentingComplaint = Utils.validateMultiSelectField(500, dto.getPresentingComplaint(), "Presenting Complaint");
        boolean status = false;
        visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);
        HealthCareUrology urology;
        if (Utils.isEmpty(urologyId)) {
            Optional<HealthCareUrology> existingUrology = healthCareUrologyRepository.findByHealthCareVisitId(visitId);
            if (existingUrology.isPresent()) {
                throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS, "Urology record already exists for visit ID: " + visitId);
            }
            urologyId = commonService.getNextSequenceValue("HEALTH_CARE_UROLOGY_ID");
            urology = new HealthCareUrology();
            urology.setHealthCareUrologyId(urologyId);
            status = true;
        } else {
            urology = healthCareUrologyRepository.findById(urologyId)
                    .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Urology record not found!"));
        }
        urology.setHealthCareVisitId(visitId);
        urology.setPartyId(patientPartyId);
        urology.setDoctorPartyId(CurrentUserUtils.getPartyId());
        urology.setPresentingComplaint(presentingComplaint);
        urology.setPainLocation(dto.getPainLocation());
        urology.setPainSeverity(dto.getPainSeverity());
        urology.setPainCharacter(dto.getPainCharacter());
        urology.setAggravatingFactors(dto.getAggravatingFactors());
        urology.setVoidingPattern(dto.getVoidingPattern());
        urology.setNocturia(dto.getNocturia());
        urology.setUrineColour(dto.getUrineColour());
        urology.setUrineOdour(dto.getUrineOdour());
        urology.setUrineSediment(dto.getUrineSediment());
        urology.setUrineBlood(dto.getUrineBlood());
        healthCareUrologyRepository.save(urology);
        dto.setHealthCareUrologyId(urologyId);
        dto.setHealthCareVisitId(visitId);
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId, urologyId);
        if (status) {
            return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
        } else {
            return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
        }
    }

    @Transactional
    public ResponseEntity<Object> deleteUrology(String urologyId) {
        if (Utils.isEmpty(urologyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Urology Id is missing or invalid.");
        }
        Optional<HealthCareUrology> urologyOptional = healthCareUrologyRepository.findById(urologyId);
        if (urologyOptional.isEmpty()) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "The Urology record not found for the given ID.");
        }
        HealthCareUrology urology = urologyOptional.get();
        String visitId = urology.getHealthCareVisitId();
        String patientPartyId = urology.getPartyId();
        healthCareUrologyRepository.delete(urology);
        healthCareVisitService.updateHealthRecord(visitId);
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, urologyId);
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
    }
}