package com.health.admin.service;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.admin.dto.AdminActiveSessionDTO;
import com.health.admin.repository.AdminActiveSessionRepository;
import com.health.admin.util.AdminUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminActiveSessionService {

    private final AdminActiveSessionRepository activeSessionRepository;

    public Page<AdminActiveSessionDTO> getActiveSessions(String search, Pageable pageable) {
        return activeSessionRepository
                .findAllActiveSessions(AdminUtils.emptyToNull(search), pageable)
                .map(this::mapToDTO);
    }

    /**
     * Close all active sessions with proper invalidation.
     *
     * Execution order matters:
     * 1. First: flag USER_LOGIN records (HAS_LOGGED_OUT='Y', FORCE_LOGOUT_AT=NOW())
     *    - Must run while VISIT.THRU_DATE is still NULL so the subquery finds active visits
     * 2. Then: close VISIT records (THRU_DATE=NOW())
     *
     * How the main app should handle this:
     * - On every API request, the main app's auth filter should check:
     *   a) UserLogin.hasLoggedOut == 'Y' → reject, return 401
     *   b) token.issuedAt < UserLogin.forceLogoutAt → reject, return 401
     * - When user logs in again, the login flow should reset HAS_LOGGED_OUT='N'
     *   and issue a new token with issuedAt > forceLogoutAt
     */
    @Transactional
    public Map<String, Object> closeAllActiveSessions() {
        // Step 1: Flag users for force-logout (BEFORE closing visits)
        int usersAffected = activeSessionRepository.forceLogoutActiveUsers();
        log.info("Force-logout flagged {} users", usersAffected);

        // Step 2: Close all active visits
        int visitsClosd = activeSessionRepository.closeAllVisits();
        log.info("Closed {} active visits", visitsClosd);

        return Map.of(
                "message", "All active sessions have been closed",
                "usersAffected", usersAffected,
                "sessionsClosed", visitsClosd
        );
    }

    private AdminActiveSessionDTO mapToDTO(Object[] row) {
        return AdminActiveSessionDTO.builder()
                .visitId(AdminUtils.safeString(row, 0))
                .userName(AdminUtils.safeString(row, 1))
                .userLoginId(AdminUtils.safeString(row, 2))
                .loginTime(AdminUtils.safeString(row, 3))
                .ipAddress(AdminUtils.safeString(row, 4))
                .serverHost(AdminUtils.safeString(row, 5))
                .build();
    }

}
