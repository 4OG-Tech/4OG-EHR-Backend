package com.health.admin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.AdminAppointmentDTO;
import com.health.admin.repository.AdminAppointmentRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAppointmentService {

    private final AdminAppointmentRepository adminAppointmentRepository;

    @Transactional(readOnly = true)
    public Page<AdminAppointmentDTO> getAppointments(
            String search, String fromDate, String toDate,
            String userType, Pageable pageable) {

        String s = AdminUtils.emptyToNull(search);
        String fd = AdminUtils.emptyToNull(fromDate);
        String td = AdminUtils.emptyToNull(toDate);

        boolean hasUserType = userType != null && !userType.isEmpty();
        boolean isSingleDate = fd != null && td != null && fd.equals(td);

        if (!hasUserType) {
            // No doctor/patient filter → group by date
            return adminAppointmentRepository
                    .findAllAppointments(s, fd, td, pageable)
                    .map(this::mapToDateOnly);
        }

        if (isSingleDate) {
            // Single date + doctor/patient → group by date + email
            if ("provider".equals(userType)) {
                return adminAppointmentRepository
                        .findAppointmentsByDateAndProviderEmail(s, fd, td, pageable)
                        .map(this::mapToDateAndEmail);
            } else {
                return adminAppointmentRepository
                        .findAppointmentsByDateAndPatientEmail(s, fd, td, pageable)
                        .map(this::mapToDateAndEmail);
            }
        }

        // Date range + doctor/patient → group by email only
        if ("provider".equals(userType)) {
            return adminAppointmentRepository
                    .findAppointmentsByProviderEmail(s, fd, td, pageable)
                    .map(this::mapToEmailOnly);
        } else {
            return adminAppointmentRepository
                    .findAppointmentsByPatientEmail(s, fd, td, pageable)
                    .map(this::mapToEmailOnly);
        }
    }

    // Result: [TOTAL_ROWS, DATE, COUNT]
    private AdminAppointmentDTO mapToDateOnly(Object[] row) {
        return AdminAppointmentDTO.builder()
                .date(AdminUtils.safeString(row, 1))
                .count(AdminUtils.safeLong(row, 2))
                .build();
    }

    // Result: [TOTAL_ROWS, EMAIL, COUNT]
    private AdminAppointmentDTO mapToEmailOnly(Object[] row) {
        return AdminAppointmentDTO.builder()
                .email(AdminUtils.safeString(row, 1))
                .count(AdminUtils.safeLong(row, 2))
                .build();
    }

    // Result: [TOTAL_ROWS, DATE, EMAIL, COUNT]
    private AdminAppointmentDTO mapToDateAndEmail(Object[] row) {
        return AdminAppointmentDTO.builder()
                .date(AdminUtils.safeString(row, 1))
                .email(AdminUtils.safeString(row, 2))
                .count(AdminUtils.safeLong(row, 3))
                .build();
    }

}
