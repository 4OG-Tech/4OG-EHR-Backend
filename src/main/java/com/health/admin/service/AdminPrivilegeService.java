package com.health.admin.service;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.health.admin.dto.AdminPrivilegeDTO;
import com.health.admin.dto.AdminPrivilegeRequestDTO;
import com.health.admin.exception.AdminException;
import com.health.admin.repository.AdminPrivilegeRepository;
import com.health.model.entity.AdminUserList;
import com.health.admin.util.AdminUtils;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminPrivilegeService {

    private final AdminPrivilegeRepository adminPrivilegeRepository;

    // ======================== LIST ========================

    public Page<AdminPrivilegeDTO> getPrivileges(String authorizationStatus, Pageable pageable) {
        return adminPrivilegeRepository.findPrivileges(
                normalizeStatus(authorizationStatus), pageable)
                .map(this::mapToPrivilegeDTO);
    }

    // ======================== ADD ========================

    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{6,12}$";

    public AdminPrivilegeDTO addPrivilege(AdminPrivilegeRequestDTO request) {
        String email = AdminUtils.emptyToNull(request.getEmail());
        String password = request.getPassword() != null ? request.getPassword().trim() : null;
        String status = AdminUtils.emptyToNull(request.getAuthorizeStatus());

        if (email == null || password == null || password.isEmpty() || status == null) {
            throw new AdminException("Email, Password and Authorization Status are required.", HttpStatus.BAD_REQUEST);
        }
        if (!email.toLowerCase().contains("@75health")) {
            throw new AdminException("Email must contain @75health", HttpStatus.BAD_REQUEST);
        }
        if (!password.matches(PASSWORD_PATTERN)) {
            throw new AdminException(
                    "Password must be 6-12 characters with at least one uppercase, one lowercase, one number and one special character.", HttpStatus.BAD_REQUEST);
        }
        if (adminPrivilegeRepository.existsById(email)) {
            throw new AdminException("Email already exists.", HttpStatus.CONFLICT);
        }

        AdminUserList user = new AdminUserList();
        user.setUserLoginId(email);
        user.setPassword(password);
        user.setAuthorizeStatus(status);
        adminPrivilegeRepository.save(user);

        return AdminPrivilegeDTO.builder()
                .id(email)
                .email(email)
                .authorizationStatus(status)
                .build();
    }

    // ======================== UPDATE ========================

    public AdminPrivilegeDTO updatePrivilege(String email, AdminPrivilegeRequestDTO request) {
        String password = request.getPassword() != null ? request.getPassword().trim() : null;
        String status = AdminUtils.emptyToNull(request.getAuthorizeStatus());

        if (password == null || password.isEmpty() || status == null) {
            throw new AdminException("Password and Authorization Status are required.", HttpStatus.BAD_REQUEST);
        }
        if (!password.matches(PASSWORD_PATTERN)) {
            throw new AdminException(
                    "Password must be 6-12 characters with at least one uppercase, one lowercase, one number and one special character.", HttpStatus.BAD_REQUEST);
        }

        AdminUserList user = adminPrivilegeRepository.findById(email)
                .orElseThrow(() -> new AdminException("User not found: " + email, HttpStatus.NOT_FOUND));
        user.setPassword(password);
        user.setAuthorizeStatus(status);
        adminPrivilegeRepository.save(user);

        return AdminPrivilegeDTO.builder()
                .id(email)
                .email(email)
                .authorizationStatus(status)
                .build();
    }

    // ======================== DELETE ========================

    public void deletePrivilege(String email) {
        AdminUserList user = adminPrivilegeRepository.findById(email)
                .orElseThrow(() -> new AdminException("User not found: " + email, HttpStatus.NOT_FOUND));
        adminPrivilegeRepository.delete(user);
    }

    // ======================== EXPORT ========================

    public void downloadPrivilegesCsv(HttpServletResponse response, String authorizationStatus) throws IOException {
        List<Object[]> records = adminPrivilegeRepository.findPrivilegesForExport(
                normalizeStatus(authorizationStatus));
        AdminUtils.writeCsv(response, "privileges.csv",
                "Email,Authorization Status",
                writer -> records.stream().map(this::mapToPrivilegeDTO).forEach(r ->
                        writer.printf("%s,%s%n",
                                AdminUtils.safeCsv(r.getEmail()), AdminUtils.safeCsv(r.getAuthorizationStatus()))));
    }

    // ======================== PRIVATE HELPERS ========================

    private AdminPrivilegeDTO mapToPrivilegeDTO(Object[] obj) {
        return AdminPrivilegeDTO.builder()
                .id(AdminUtils.isEmpty(obj[0]) ? null : obj[0].toString())
                .email(AdminUtils.isEmpty(obj[0]) ? null : obj[0].toString())
                .password(AdminUtils.isEmpty(obj[1]) ? null : obj[1].toString())
                .authorizationStatus(AdminUtils.isEmpty(obj[2]) ? null : obj[2].toString())
                .build();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        return status.trim().toLowerCase();
    }
}
