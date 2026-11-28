package com.health.medicalrecord.service;

import java.sql.Timestamp;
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
import com.health.medicalrecord.repository.HealthCareAlertRepository;
import com.health.model.entity.HealthCareAlert;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import com.health.patient.repository.PatientRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HealthCareAlertService {

    private final CommonService commonService;
    private final HealthCareVisitService healthCareVisitService;
    private final HealthCareAuditService auditService;
    private final HealthCareAlertRepository healthCareAlertRepository;
    //private final HealthCareAlertAssignRepository healthCareAlertAssignRepository;
    private final PatientRepository patientRepository;

    private static final String MODULE_NAME = "Alert";

    @Transactional
    public ResponseEntity<Object> saveAlert(HealthCareAlertDTO dto) {
        Timestamp now = Utils.getSQLTimestamp();
        boolean isUpdate = !Utils.isEmpty(dto.getHealthCareAlertId());
        String action = isUpdate ? "Update" : "Create";

        // Add character limit validation for alert field
//        if (!Utils.isEmpty(dto.getAlert())) {
//            int alertLength = dto.getAlert().length();
//            if (alertLength > 3500) { // Adjust the limit as per your requirement
//                throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Character limit exceeded for Description");
//            }
//        }
        
        if (Utils.isEmpty(dto.getPatientPartyId()))
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Patient Party ID is missing.");
        if (!patientRepository.existsById(dto.getPatientPartyId()))
            throw new GlobalException(ResponseMessage.NOT_FOUND, "Patient not found.");

        String visitId = Utils.isEmpty(dto.getHealthCareVisitId())
                ? healthCareVisitService.createHealthRecord(dto.getPatientPartyId())
                : healthCareVisitService.updateHealthRecord(dto.getHealthCareVisitId());

        dto.setHealthCareVisitId(visitId);

        String alertId = isUpdate ? dto.getHealthCareAlertId() : commonService.getNextSequenceValue("HEALTH_CARE_ALERT");

        HealthCareAlert alert = isUpdate
                ? healthCareAlertRepository.findById(alertId).orElse(new HealthCareAlert())
                : new HealthCareAlert();

        alert.setHealthCareAlertId(alertId);
        alert.setHealthCareVisitId(visitId);
        // ensure the patient association is set so the PARTY_ID foreign key is persisted
        alert.setPatient(patientRepository.getReferenceById(dto.getPatientPartyId()));
        alert.setAlert(dto.getAlert());
        alert.setVisibility(dto.getVisibility());
        
     // ADDED: Set visibilityPartyId for "O" (Only Me) visibility
        String visibility = dto.getVisibility();
        if ("O".equalsIgnoreCase(visibility)) {
            String userPartyId = CurrentUserUtils.getPartyId();
            alert.setVisibilityPartyId(userPartyId);
        }

        healthCareAlertRepository.save(alert);

        auditService.ehrAuditLog(MODULE_NAME, action, visitId, dto.getPatientPartyId(), alertId);

        if (isUpdate)
            return ResponseDTO.gsonResponse(ResponseDTO.success(dto, ResponseMessage.UPDATE_SUCCESS));
        else
            return ResponseDTO.gsonResponse(ResponseDTO.created(dto, ResponseMessage.SAVE_SUCCESS));
    }

    @Transactional
    public ResponseDTO<Object> deleteAlert(String healthCareAlertId) {
        if (Utils.isEmpty(healthCareAlertId))
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Alert ID is missing for delete.");

        Optional<HealthCareAlert> opt = healthCareAlertRepository.findById(healthCareAlertId);
        if (opt.isEmpty())
            throw new GlobalException(ResponseMessage.NOT_FOUND, "No alert found with the given ID.");

        HealthCareAlert alert = opt.get();
        String visitId = alert.getHealthCareVisitId();
        String patientPartyId = alert.getPatient() != null ? alert.getPatient().getPartyId() : null;

        healthCareAlertRepository.deleteById(healthCareAlertId);
        auditService.ehrAuditLog(MODULE_NAME, "Delete", visitId, patientPartyId, healthCareAlertId);

        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE);
    }

    public List<HealthCareAlertDTO> getAlertsByVisitId(String visitId) {
        List<HealthCareAlert> alerts = healthCareAlertRepository.findByHealthCareVisitId(visitId);
        List<HealthCareAlertDTO> list = new ArrayList<>();
        for (HealthCareAlert a : alerts) {
            list.add(mapToDto(a));
        }
        return list;
    }

    public List<HealthCareAlertDTO> getAlertsByPatientId(String patientPartyId) {
        List<HealthCareAlert> alerts = healthCareAlertRepository.findByPatientPartyId(patientPartyId);
        List<HealthCareAlertDTO> list = new ArrayList<>();
        for (HealthCareAlert a : alerts) {
            list.add(mapToDto(a));
        }
        return list;
    }

    private HealthCareAlertDTO mapToDto(HealthCareAlert a) {
        HealthCareAlertDTO dto = new HealthCareAlertDTO();
        dto.setHealthCareAlertId(a.getHealthCareAlertId());
        dto.setHealthCareVisitId(a.getHealthCareVisitId());
        dto.setPatientPartyId(a.getPatient() != null ? a.getPatient().getPartyId() : null);
        dto.setAlert(a.getAlert());
        dto.setVisibility(a.getVisibility());
        dto.setVisibilityPartyId(a.getVisibilityPartyId());
//        dto.setFromDate(a.getFromDate());
//        dto.setThruDate(a.getThruDate());
        return dto;
    }
}