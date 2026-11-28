package com.health.admin.service;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.health.admin.dto.AdminAuditRecordDTO;
import com.health.admin.repository.AdminRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;

    // ======================== AUDIT RECORDS - LIST ========================

    public Page<AdminAuditRecordDTO> getAuditRecords(String partyId, String search, String type,
            String action, String fromDate, String toDate, Pageable pageable) {
        return adminRepository
                .findAllAuditRecords(AdminUtils.emptyToNull(partyId), AdminUtils.emptyToNull(search),
                        AdminUtils.emptyToNull(type), AdminUtils.emptyToNull(action),
                        AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate), pageable)
                .map(this::mapToAuditRecordDTO);
    }

    // ======================== AUDIT RECORDS - DOWNLOAD CSV ========================

    public void downloadAuditRecordsCsv(HttpServletResponse response, String partyId, String search,
            String type, String action, String fromDate, String toDate) throws IOException {
        List<Object[]> records = adminRepository.findAllAuditRecordsForExport(
                AdminUtils.emptyToNull(partyId), AdminUtils.emptyToNull(search),
                AdminUtils.emptyToNull(type), AdminUtils.emptyToNull(action),
                AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate));
        AdminUtils.writeCsv(response, "audit-records.csv",
                "Date & Time,Type,Action,Particulars,Description",
                writer -> records.stream().map(this::mapToAuditRecordDTO).forEach(r -> writer.printf("%s,%s,%s,%s,%s%n",
                        AdminUtils.safeCsv(r.getDateTime()), AdminUtils.safeCsv(r.getType()), AdminUtils.safeCsv(r.getAction()),
                        AdminUtils.safeCsv(r.getParticulars()), AdminUtils.safeCsv(r.getDescription()))));
    }

    // ======================== PRIVATE HELPERS ========================

    private AdminAuditRecordDTO mapToAuditRecordDTO(Object[] obj) {
        String userFullName = AdminUtils.safeString(obj, 3);
        String patientFullName = AdminUtils.safeString(obj, 4);
        String particulars = buildParticulars(userFullName, patientFullName);
        String description = stripHtml(AdminUtils.safeString(obj, 5));

        return AdminAuditRecordDTO.builder()
                .dateTime(AdminUtils.safeString(obj, 0))
                .type(AdminUtils.safeString(obj, 1))
                .action(AdminUtils.safeString(obj, 2))
                .particulars(particulars)
                .description(description)
                .build();
    }

    private String buildParticulars(String userFullName, String patientFullName) {
        String user = (userFullName != null) ? userFullName.trim() : "";
        String patient = (patientFullName != null) ? patientFullName.trim() : "";

        if (!user.isEmpty() && !patient.isEmpty()) {
            return user + " - " + patient;
        } else if (!user.isEmpty()) {
            return user;
        } else if (!patient.isEmpty()) {
            return patient;
        }
        return null;
    }

    private String stripHtml(String value) {
        if (value == null) return null;
        return value.replaceAll("<[^>]*>", "").trim();
    }

}
