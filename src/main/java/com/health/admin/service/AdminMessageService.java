package com.health.admin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.AdminMessageDTO;
import com.health.admin.repository.AdminMessageRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMessageService {

    private final AdminMessageRepository adminMessageRepository;

    @Transactional(readOnly = true)
    public Page<AdminMessageDTO> getMessages(
            String search, String fromDate, String toDate,
            String userType, Pageable pageable) {

        String s = AdminUtils.emptyToNull(search);
        String fd = AdminUtils.emptyToNull(fromDate);
        String td = AdminUtils.emptyToNull(toDate);

        boolean hasUserType = userType != null && !userType.isEmpty();
        boolean isSingleDate = fd != null && td != null && fd.equals(td);

        if (!hasUserType) {
            return adminMessageRepository
                    .findAllMessages(s, fd, td, pageable)
                    .map(this::mapToDateOnly);
        }

        if (isSingleDate) {
            if ("provider".equals(userType)) {
                return adminMessageRepository
                        .findMessagesByDateAndProviderEmail(s, fd, td, pageable)
                        .map(this::mapToDateAndEmail);
            } else {
                return adminMessageRepository
                        .findMessagesByDateAndPatientEmail(s, fd, td, pageable)
                        .map(this::mapToDateAndEmail);
            }
        }

        if ("provider".equals(userType)) {
            return adminMessageRepository
                    .findMessagesByProviderEmail(s, fd, td, pageable)
                    .map(this::mapToEmailOnly);
        } else {
            return adminMessageRepository
                    .findMessagesByPatientEmail(s, fd, td, pageable)
                    .map(this::mapToEmailOnly);
        }
    }

    // Result: [TOTAL_ROWS, DATE, COUNT]
    private AdminMessageDTO mapToDateOnly(Object[] row) {
        return AdminMessageDTO.builder()
                .date(AdminUtils.safeString(row, 1))
                .count(AdminUtils.safeLong(row, 2))
                .build();
    }

    // Result: [TOTAL_ROWS, EMAIL, COUNT]
    private AdminMessageDTO mapToEmailOnly(Object[] row) {
        return AdminMessageDTO.builder()
                .email(AdminUtils.safeString(row, 1))
                .count(AdminUtils.safeLong(row, 2))
                .build();
    }

    // Result: [TOTAL_ROWS, DATE, EMAIL, COUNT]
    private AdminMessageDTO mapToDateAndEmail(Object[] row) {
        return AdminMessageDTO.builder()
                .date(AdminUtils.safeString(row, 1))
                .email(AdminUtils.safeString(row, 2))
                .count(AdminUtils.safeLong(row, 3))
                .build();
    }

}
