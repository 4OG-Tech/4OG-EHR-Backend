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
import com.health.medicalrecord.dto.HealthCarePhysiotherapyDTO;
import com.health.medicalrecord.repository.HealthCarePhysiotherapyRepository;
import com.health.model.entity.HealthCarePhysiotherapy;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCarePhysiotheraphyService {
	
	private final HealthCareVisitService healthCareVisitService;
	private final CommonService commonService;
	private final HealthCareAuditService auditService;
	
	private final HealthCarePhysiotherapyRepository healthCarePhysiotherapyRepository;
	
	private static final String MODULE_NAME = "Physiotherapy";
	
	
	public HealthCarePhysiotherapyDTO getPhysiotherapy(String visitId) {
	    if (Utils.isEmpty(visitId)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Visit Id is missing or invalid.");
	    }

	    HealthCarePhysiotherapy physiotherapy = healthCarePhysiotherapyRepository.findByHealthCareVisitId(visitId).orElse(null);
	    if (physiotherapy == null) {
	        return null;
	    }

	    HealthCarePhysiotherapyDTO dto = new HealthCarePhysiotherapyDTO();
	    dto.setHealthCarePhysiotherapyId(physiotherapy.getHealthCarePhysiotherapyId());
	    dto.setHealthCareVisitId(physiotherapy.getHealthCareVisitId());
	    dto.setPrimaryConcerns(Utils.convertStringToArray(physiotherapy.getPrimaryConcerns()));
	    dto.setDurationValue(physiotherapy.getDurationValue());
	    dto.setDurationUnit(physiotherapy.getDurationUnit());
	    dto.setAffectedArea(physiotherapy.getAffectedArea());
	    dto.setPresenceOfPain(Utils.isEmpty(physiotherapy.getPresenceOfPain()) ? "No" : physiotherapy.getPresenceOfPain().equals("Y") ? "Yes" : "No");
	    dto.setPainIntensity(physiotherapy.getPainIntensity());
	    dto.setPainCharacter(Utils.convertStringToArray(physiotherapy.getPainCharacter()));
	    dto.setTriggersModifiers(physiotherapy.getTriggersModifiers());
	    dto.setActivitiesAffected(Utils.convertStringToArray(physiotherapy.getActivitiesAffected()));
	    dto.setImpactOnDailyLife(physiotherapy.getImpactOnDailyLife());
	    dto.setRangeOfMotion(physiotherapy.getRangeOfMotion());
	    dto.setMuscleStrength(physiotherapy.getMuscleStrength());
	    dto.setPostureGait(physiotherapy.getPostureGait());
	    dto.setCreateDated(physiotherapy.getCreatedStamp().toString());
	    dto.setLastUpdated(physiotherapy.getLastUpdatedStamp().toString());
	    dto.setCreatedBy(commonService.getFullNameByPartyId(physiotherapy.getDoctorPartyId()));
	    return dto;
	}

	@Transactional
    public ResponseEntity<Object> saveAndUpdatePhysiotherapy(HealthCarePhysiotherapyDTO dto) {
        String visitId = dto.getHealthCareVisitId();
        String patientPartyId = dto.getPatientPartyId();
        String physiotherapyId = dto.getHealthCarePhysiotherapyId();
        
		if (Utils.isEmpty(patientPartyId)) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"The Patient PartyId is invalid");
		}

        String primaryConcerns = Utils.validateMultiSelectField(500, dto.getPrimaryConcerns(), "Primary concerns");
        String painCharacter  = Utils.validateMultiSelectField(500, dto.getPainCharacter(), "Pain Character");
        String activitiesAffected  = Utils.validateMultiSelectField(500, dto.getActivitiesAffected(), "Activities Affected");
        Utils.validateFieldLength("Duration Value", 5, dto.getDurationValue());
        Utils.validateFieldLength("Duration Unit", 10, dto.getDurationUnit());
        Utils.validateFieldLength("Affected Area", 200, dto.getAffectedArea());
        Utils.validateFieldLength("Presence of Pain", 1, dto.getPresenceOfPain());
        Utils.validateFieldLength("Pain Intensity", 10, dto.getPainIntensity());
        Utils.validateFieldLength("Triggers/Modifiers", 500, dto.getTriggersModifiers());
        Utils.validateFieldLength("Impact on Daily Life", 10, dto.getImpactOnDailyLife());
        Utils.validateFieldLength("Range of Motion", 10, dto.getRangeOfMotion());
        Utils.validateFieldLength("Muscle Strength", 10, dto.getMuscleStrength());
        Utils.validateFieldLength("Posture/Gait", 20, dto.getPostureGait());
        
        if(dto.getPresenceOfPain().equals("Y") && Utils.isEmpty(dto.getPainIntensity()) && Utils.isEmpty(painCharacter)
				&& Utils.isEmpty(dto.getTriggersModifiers())) {
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Provide at least one pain detail if pain is marked 'Yes'.");
        }

        boolean status = false;
        visitId = Utils.isEmpty(visitId)
                ? healthCareVisitService.createHealthRecord(patientPartyId)
                : healthCareVisitService.updateHealthRecord(visitId);

        HealthCarePhysiotherapy physiotherapy;
        if (Utils.isEmpty(physiotherapyId)) {
            Optional<HealthCarePhysiotherapy> existingPhysiotherapy = healthCarePhysiotherapyRepository.findByHealthCareVisitId(visitId);
            if (existingPhysiotherapy.isPresent()) {
                throw new GlobalException(ResponseMessage.ITEM_ALREADY_EXISTS, "Physiotherapy record already exists for visit ID: " + visitId);
            }
            physiotherapyId = commonService.getNextSequenceValue("HEALTH_CARE_PHYSIOTHERAPY_ID");
            physiotherapy = new HealthCarePhysiotherapy();
            physiotherapy.setHealthCarePhysiotherapyId(physiotherapyId);
            status = true;
        } else {
            physiotherapy = healthCarePhysiotherapyRepository.findById(physiotherapyId)
                    .orElseThrow(() -> new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND, "Physiotherapy record not found!"));
        }

        physiotherapy.setHealthCareVisitId(visitId);
        physiotherapy.setPartyId(patientPartyId);
        physiotherapy.setDoctorPartyId(CurrentUserUtils.getPartyId());
        physiotherapy.setPrimaryConcerns(primaryConcerns);
        physiotherapy.setDurationValue(dto.getDurationValue());
        physiotherapy.setDurationUnit(dto.getDurationUnit());
        physiotherapy.setAffectedArea(dto.getAffectedArea());
        physiotherapy.setPresenceOfPain(dto.getPresenceOfPain());
        physiotherapy.setPainIntensity(dto.getPainIntensity());
        physiotherapy.setPainCharacter(painCharacter);
        physiotherapy.setTriggersModifiers(dto.getTriggersModifiers());
        physiotherapy.setActivitiesAffected(activitiesAffected);
        physiotherapy.setImpactOnDailyLife(dto.getImpactOnDailyLife());
        physiotherapy.setRangeOfMotion(dto.getRangeOfMotion());
        physiotherapy.setMuscleStrength(dto.getMuscleStrength());
        physiotherapy.setPostureGait(dto.getPostureGait());

        healthCarePhysiotherapyRepository.save(physiotherapy);
        dto.setHealthCarePhysiotherapyId(physiotherapyId);
        dto.setHealthCareVisitId(visitId);
        auditService.ehrAuditLog(MODULE_NAME, (status ? "Create" : "Update"), visitId, patientPartyId, physiotherapyId);
        
        dto.setPresenceOfPain(Utils.isEmpty(physiotherapy.getPresenceOfPain()) ? "No" : physiotherapy.getPresenceOfPain().equals("Y") ? "Yes" : "No");
        return status ? ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS)) :
            ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
    }

	@Transactional
    public ResponseEntity<Object> deletePhysiotherapy(String physiotherapyId) {
        if (Utils.isEmpty(physiotherapyId)) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "The Physiotherapy Id is missing or invalid.");
        }
        Optional<HealthCarePhysiotherapy> physiotherapyOptional = healthCarePhysiotherapyRepository.findById(physiotherapyId);
        if (physiotherapyOptional.isEmpty()) {
            throw new GlobalException(ResponseMessage.NOT_FOUND, "The Physiotherapy record not found for the given ID.");
        }
        HealthCarePhysiotherapy physiotherapy = physiotherapyOptional.get();
        String visitId = physiotherapy.getHealthCareVisitId();
        String patientPartyId = physiotherapy.getPartyId();
        healthCarePhysiotherapyRepository.delete(physiotherapy);
        healthCareVisitService.updateHealthRecord(visitId);
        // Log the audit trail
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, physiotherapyId);
        return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE));
    }
}