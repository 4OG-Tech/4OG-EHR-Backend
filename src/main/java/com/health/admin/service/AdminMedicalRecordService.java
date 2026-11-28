package com.health.admin.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.MedicalRecordDTO;
import com.health.admin.repository.MedicalRecordRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;

    @Transactional(readOnly = true)
    public Page<Map<String,Object>> getMedicalRecords(
            String fromDate,
            String thruDate,
            String modifiedFromDate,
            String modifiedThruDate,
            String doctorPartyId,
            String patientPartyId,
            String statusId,
            String country,
            Pageable pageable) {

        Page<Object[]> page = medicalRecordRepository.findAllMedicalRecords(
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(thruDate),
                AdminUtils.emptyToNull(modifiedFromDate),
                AdminUtils.emptyToNull(modifiedThruDate),
                AdminUtils.emptyToNull(doctorPartyId),
                AdminUtils.emptyToNull(patientPartyId),
                AdminUtils.emptyToNull(statusId),
                AdminUtils.emptyToNull(country),
                pageable);

        return page.map(this::buildRowResponse);
    }

    private Map<String,Object> buildRowResponse(Object[] row){

        MedicalRecordDTO dto = mapToMedicalRecordDTO(row);

        Map<String,Object> relation = new HashMap<>();

        // Doctor email is now fetched via LEFT JOIN in the main query (index 8)
        String doctorEmail = AdminUtils.safeString(row, 8);
        if (!doctorEmail.isEmpty()) {
            relation.put("DOCTOR_EMAIL", doctorEmail);
        }

        Map<String,Object> details = new HashMap<>();

        details.put("HEALTH_CARE_VISIT_ID",dto.getHealthCareVisitId());
        details.put("STATUS_ID",dto.getStatusId());
        details.put("FROM_DATE",dto.getFromDate());
        details.put("THRU_DATE",dto.getThruDate());
        details.put("USER_LOGIN_ID",dto.getUserLoginId());
        details.put("DOCTOR_ID",dto.getDoctorId());
        details.put("FIRST_NAME",dto.getFirstName());
        details.put("LAST_NAME",dto.getLastName());

        Map<String,Object> rowMap = new HashMap<>();

        rowMap.put("partyId",dto.getDoctorId());
        rowMap.put("relation",relation);
        rowMap.put("details",details);

        return rowMap;
    }

    private MedicalRecordDTO mapToMedicalRecordDTO(Object[] row){

        if(row == null || row.length < 8){
            return new MedicalRecordDTO();
        }

        return MedicalRecordDTO.builder()
                .healthCareVisitId(AdminUtils.safeString(row,0))
                .statusId(AdminUtils.safeString(row,1))
                .fromDate(AdminUtils.safeTimestamp(row,2))
                .thruDate(AdminUtils.safeTimestamp(row,3))
                .userLoginId(AdminUtils.safeString(row,4))
                .doctorId(AdminUtils.safeString(row,5))
                .firstName(AdminUtils.safeString(row,6))
                .lastName(AdminUtils.safeString(row,7))
                .build();
    }

}
