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
import com.health.medicalrecord.dto.HealthCareGastroenterologyDTO;
import com.health.medicalrecord.repository.HealthCareGastroenterologyRepository;
import com.health.model.entity.HealthCareGastroenterology;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareGastroenterologyService {

    private final HealthCareVisitService healthCareVisitService;
    private final CommonService commonService;
    private final HealthCareAuditService auditService;
    private final HealthCareGastroenterologyRepository healthCareGastroenterologyRepository;
    private static final String MODULE_NAME = "Gastroenterology";

    public HealthCareGastroenterologyDTO getGastroenterology(String visitId) {
        if (Utils.isEmpty(visitId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Visit Id is missing or invalid.");
        }
        HealthCareGastroenterology gastro = healthCareGastroenterologyRepository.findByHealthCareVisitId(visitId).orElse(null);
        if (gastro == null) {
            return null;
        }
        HealthCareGastroenterologyDTO dto = new HealthCareGastroenterologyDTO();
        dto.setHealthCareGastroenterologyId(gastro.getHealthCareGastroenterologyId());
        dto.setHealthCareVisitId(gastro.getHealthCareVisitId());
        dto.setPatientPartyId(gastro.getPartyId());
        dto.setDoctorPartyId(gastro.getDoctorPartyId());
        dto.setPrimaryConcerns(Utils.convertStringToArray(gastro.getPrimaryConcerns()));
        dto.setConcernDurationValue(gastro.getConcernDurationValue());
        dto.setConcernDurationUnit(gastro.getConcernDurationUnit());
        dto.setProgression(gastro.getProgression());
        dto.setPresenceOfPain(Utils.isEmpty(gastro.getPresenceOfPain()) ? "No" : gastro.getPresenceOfPain().equals("Y") ? "Yes" : "No");
        dto.setAffectedLocation(gastro.getAffectedLocation());
        dto.setPainQuality(gastro.getPainQuality());
        dto.setSeverity(gastro.getSeverity());
        dto.setOnset(gastro.getOnset());
        dto.setPattern(gastro.getPattern());
        dto.setStoolFrequency(gastro.getStoolFrequencyPerDay());
        dto.setStoolConsistency(gastro.getStoolConsistency());
        dto.setStoolColour(gastro.getStoolColour());
        dto.setBloodInStool(gastro.getBloodInStool());
        dto.setCreateDated(gastro.getCreatedStamp().toString());
        dto.setLastUpdated(gastro.getLastUpdatedStamp().toString());
        dto.setCreatedBy(commonService.getFullNameByPartyId(gastro.getDoctorPartyId()));
        return dto;
    }

    @Transactional
    public ResponseEntity<Object> saveAndUpdateGastroenterology(HealthCareGastroenterologyDTO dto) {
        String visitId = dto.getHealthCareVisitId();
        String patientPartyId = dto.getPatientPartyId();
        String gastroId = dto.getHealthCareGastroenterologyId();

        // Only character length/type validations, no required checks
        String primaryConcerns = Utils.validateMultiSelectField(500, dto.getPrimaryConcerns(), "Primary concerns");
        Utils.validateFieldLength("Concern Duration Value", 5, dto.getConcernDurationValue());
        Utils.validateFieldLength("Concern Duration Unit", 10, dto.getConcernDurationUnit());
        Utils.validateFieldLength("Progression", 15, dto.getProgression());
        Utils.validateFieldLength("Presence of Pain", 1, dto.getPresenceOfPain());
        Utils.validateFieldLength("Affected Location", 200, dto.getAffectedLocation());
        Utils.validateFieldLength("Pain Quality", 100, dto.getPainQuality());
        Utils.validateFieldLength("Severity", 10, dto.getSeverity());
        Utils.validateFieldLength("Onset", 10, dto.getOnset());
        Utils.validateFieldLength("Pattern", 15, dto.getPattern());
        Utils.validateFieldLength("Stool Frequency", 5, dto.getStoolFrequency());
        Utils.validateFieldLength("Stool Consistency", 50, dto.getStoolConsistency());
        Utils.validateFieldLength("Stool Colour", 10, dto.getStoolColour());
        Utils.validateFieldLength("Blood In Stool", 10, dto.getBloodInStool());

        if(dto.getPresenceOfPain().equals("Y") && Utils.isEmpty(dto.getAffectedLocation()) && Utils.isEmpty(dto.getPainQuality())
			&& Utils.isEmpty(dto.getSeverity()) && Utils.isEmpty(dto.getOnset()) && Utils.isEmpty(dto.getPattern())) {
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Provide at least one pain detail if pain is marked 'Yes'.");
        }
        
        boolean status = false;
        visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);

        HealthCareGastroenterology gastro;
        if (Utils.isEmpty(gastroId)) {
            Optional<HealthCareGastroenterology> existing = healthCareGastroenterologyRepository.findByHealthCareVisitId(visitId);
            if (existing.isPresent()) {
                throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS, "Gastroenterology record already exists for visit ID: " + visitId);
            }
            gastroId = commonService.getNextSequenceValue("HEALTH_CARE_GASTROENTEROLOGY_ID");
            gastro = new HealthCareGastroenterology();
            gastro.setHealthCareGastroenterologyId(gastroId);
            status = true;
        } else {
            gastro = healthCareGastroenterologyRepository.findById(gastroId)
                    .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Gastroenterology record not found!"));
        }

        gastro.setHealthCareVisitId(visitId);
        gastro.setPartyId(patientPartyId);
        gastro.setDoctorPartyId(CurrentUserUtils.getPartyId());
        gastro.setPrimaryConcerns(primaryConcerns);
        gastro.setConcernDurationValue(dto.getConcernDurationValue());
        gastro.setConcernDurationUnit(dto.getConcernDurationUnit());
        gastro.setProgression(dto.getProgression());
        gastro.setPresenceOfPain(dto.getPresenceOfPain());
        gastro.setAffectedLocation(dto.getAffectedLocation());
        gastro.setPainQuality(dto.getPainQuality());
        gastro.setSeverity(dto.getSeverity());
        gastro.setOnset(dto.getOnset());
        gastro.setPattern(dto.getPattern());
        gastro.setStoolFrequencyPerDay(dto.getStoolFrequency());
        gastro.setStoolConsistency(dto.getStoolConsistency());
        gastro.setStoolColour(dto.getStoolColour());
        gastro.setBloodInStool(dto.getBloodInStool());

        healthCareGastroenterologyRepository.save(gastro);
        dto.setHealthCareGastroenterologyId(gastroId);
        dto.setHealthCareVisitId(visitId);
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId, gastroId);
        
        dto.setPresenceOfPain(Utils.isEmpty(gastro.getPresenceOfPain()) ? "No" : gastro.getPresenceOfPain().equals("Y") ? "Yes" : "No");
        return status ? ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)) :
            ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
    }

    @Transactional
    public ResponseEntity<Object> deleteGastroenterology(String gastroId) {
        if (Utils.isEmpty(gastroId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Gastroenterology Id is missing or invalid.");
        }
        Optional<HealthCareGastroenterology> gastroOptional = healthCareGastroenterologyRepository.findById(gastroId);
        if (gastroOptional.isEmpty()) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "The Gastroenterology record not found for the given ID.");
        }
        HealthCareGastroenterology gastro = gastroOptional.get();
        String visitId = gastro.getHealthCareVisitId();
        String patientPartyId = gastro.getPartyId();
        healthCareGastroenterologyRepository.delete(gastro);
        healthCareVisitService.updateHealthRecord(visitId);
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, gastroId);
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
    }
}