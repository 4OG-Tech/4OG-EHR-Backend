package com.health.admin.service;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.AdminPatientDTO;
import com.health.admin.repository.AdminPatientSearchRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminPatientService {

    private final AdminPatientSearchRepository adminPatientSearchRepository;

    // ======================== PATIENT LIST ========================

    @Transactional(readOnly = true)
    public Page<AdminPatientDTO> getPatients(String search, String hospitalPartyId, String country,
            String accountStatus, String gender, String fromDate, String toDate, Pageable pageable) {
        return adminPatientSearchRepository
                .findAllPatients(AdminUtils.emptyToNull(search), AdminUtils.emptyToNull(hospitalPartyId),
                        AdminUtils.emptyToNull(country), AdminUtils.emptyToNull(accountStatus),
                        AdminUtils.emptyToNull(gender), AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate),
                        pageable)
                .map(this::mapToPatientDTO);
    }

    // ======================== PATIENT CSV EXPORT ========================

    @Transactional(readOnly = true)
    public void downloadPatientsCsv(HttpServletResponse response, String search, String hospitalPartyId,
            String country, String accountStatus, String gender, String fromDate, String toDate) throws IOException {
        List<Object[]> patients = adminPatientSearchRepository.findAllPatientsForExport(
                AdminUtils.emptyToNull(search), AdminUtils.emptyToNull(hospitalPartyId),
                AdminUtils.emptyToNull(country), AdminUtils.emptyToNull(accountStatus),
                AdminUtils.emptyToNull(gender), AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate));
        AdminUtils.writeCsv(response, "patient-list.csv",
                "User ID,Name,Org Name,Email,Mobile No,Gender,Account Status,Country,Created Date",
                writer -> patients.stream().map(this::mapToPatientDTO).forEach(p ->
                        writer.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                                AdminUtils.safeCsv(p.getPartyId()), AdminUtils.safeCsv(p.getName()), AdminUtils.safeCsv(p.getOrgName()),
                                AdminUtils.safeCsv(p.getEmail()), AdminUtils.safeCsv(p.getMobileNo()), AdminUtils.safeCsv(p.getGender()),
                                AdminUtils.safeCsv(p.getStatus()), AdminUtils.safeCsv(p.getCountry()), AdminUtils.safeCsv(p.getCreatedDate()))));
    }

    // ======================== PRIVATE HELPERS ========================

    private AdminPatientDTO mapToPatientDTO(Object[] row) {
        String phone = AdminUtils.safeString(row, 4);
        String countryCode = AdminUtils.safeString(row, 5);
        String formattedPhone = "-";
        if (!AdminUtils.isEmpty(phone) && !AdminUtils.isEmpty(countryCode)) {
            String formatted = AdminUtils.getFormatedPhoneNumber(phone, countryCode);
            formattedPhone = AdminUtils.isEmpty(formatted) ? "-" : formatted;
        }
        return AdminPatientDTO.builder()
                .partyId(AdminUtils.safeString(row, 0))
                .name(AdminUtils.safeString(row, 1))
                .orgName(AdminUtils.safeString(row, 2))
                .email(AdminUtils.safeString(row, 3).equals(AdminUtils.safeString(row, 0)) ? "-" : AdminUtils.safeString(row, 3))
                .mobileNo(formattedPhone)
                .gender(AdminUtils.safeString(row, 6))
                .status(AdminUtils.safeString(row, 7))
                .country(AdminUtils.safeString(row, 8))
                .createdDate(AdminUtils.safeString(row, 9))
                .build();
    }

}
