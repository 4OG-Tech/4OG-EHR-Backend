package com.health.admin.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.AppLoginLogDTO;
import com.health.admin.dto.AppLoginLogStatsDTO;
import com.health.admin.repository.AppLoginLogRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppLoginLogService {

    private final AppLoginLogRepository appLoginLogRepository;
    
    @Transactional(readOnly = true)
    public Page<AppLoginLogDTO> getLoginLogs(
            String hospitalEmail,
            String userEmail,
            String signInfromDate,
            String signInthruDate,
            String signOutfromDate,
            String signOutthruDate,
            String country,
            String userFilter,
            String frequent,
            Pageable pageable) {
        
        Page<Object[]> page = appLoginLogRepository.findAllLoginLogs(
                AdminUtils.emptyToNull(hospitalEmail),
                AdminUtils.emptyToNull(userEmail),
                AdminUtils.emptyToNull(signInfromDate),
                AdminUtils.emptyToNull(signInthruDate),
                AdminUtils.emptyToNull(signOutfromDate),
                AdminUtils.emptyToNull(signOutthruDate),
                AdminUtils.emptyToNull(country),
                AdminUtils.emptyToNull(userFilter),
                AdminUtils.emptyToNull(frequent),
                pageable);
        
        return page.map(this::mapToLoginLogDTO);
    }
    
    @Transactional(readOnly = true)
    public AppLoginLogStatsDTO getLoginLogStats(
            String hospitalEmail,
            String userEmail,
            String signInfromDate,
            String signInthruDate,
            String signOutfromDate,
            String signOutthruDate,
            String country,
            String userFilter,
            String frequent) {
        
        List<Object[]> statsList = appLoginLogRepository.getLoginLogStats(
                AdminUtils.emptyToNull(hospitalEmail),
                AdminUtils.emptyToNull(userEmail),
                AdminUtils.emptyToNull(signInfromDate),
                AdminUtils.emptyToNull(signInthruDate),
                AdminUtils.emptyToNull(signOutfromDate),
                AdminUtils.emptyToNull(signOutthruDate),
                AdminUtils.emptyToNull(country),
                AdminUtils.emptyToNull(userFilter),
                AdminUtils.emptyToNull(frequent));
        
        AppLoginLogStatsDTO dto = new AppLoginLogStatsDTO();
        dto.setUniqueTotalRows(0);
        dto.setTotalMinutes(0L);
        
        if (statsList != null && !statsList.isEmpty()) {
            Object[] stats = statsList.get(0);
            if (stats != null && stats.length > 0) {
                // UNIQUE_USERS is at index 0
                if (stats[0] != null) {
                    dto.setUniqueTotalRows(Integer.parseInt(stats[0].toString()));
                }
                
                // TOTAL_MINUTES is at index 1
                if (stats.length > 1 && stats[1] != null) {
                    dto.setTotalMinutes(Long.parseLong(stats[1].toString()));
                }
            }
        }
        
        return dto;
    }

    private AppLoginLogDTO mapToLoginLogDTO(Object[] row) {
        if (row == null || row.length < 6) {
            return new AppLoginLogDTO();
        }

        return AppLoginLogDTO.builder()
                .userLoginId(AdminUtils.safeString(row, 0))      // USER_LOGIN_ID at index 0
                .roleTypeId(AdminUtils.safeString(row, 1))       // ROLE_TYPE_ID at index 1
                .clientIpAddress(AdminUtils.safeString(row, 2))  // CLIENT_IP_ADDRESS at index 2
                .fromDate(AdminUtils.safeTimestamp(row, 3))      // FROM_DATE at index 3
                .thruDate(AdminUtils.safeTimestamp(row, 4))      // THRU_DATE at index 4
                .diffMinutes(AdminUtils.safeLong(row, 5))        // DIFF at index 5
                .build();
    }

    @Transactional(readOnly = true)
    public List<String> searchHospitalEmails(String search) {
        return appLoginLogRepository.searchHospitalEmails(AdminUtils.emptyToNull(search));
    }

    @Transactional(readOnly = true)
    public List<String> searchUserEmails(String search) {
        return appLoginLogRepository.searchUserEmails(AdminUtils.emptyToNull(search));
    }

}