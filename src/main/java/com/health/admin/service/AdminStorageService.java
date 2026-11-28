package com.health.admin.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.AdminStorageDTO;
import com.health.admin.repository.AdminStorageRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminStorageService {

    private final AdminStorageRepository adminStorageRepository;
    
    // ======================== STORAGE LIST ========================

    @Transactional(readOnly = true)
    public Page<AdminStorageDTO> getHospitalStorageList(String hospitalPartyId, Pageable pageable) {
        return adminStorageRepository
                .findAllHospitalStorage(
                        AdminUtils.emptyToNull(hospitalPartyId),
                        pageable)
                .map(this::mapToStorageDTO);
    }

    // ======================== STORAGE CSV EXPORT ========================

    @Transactional(readOnly = true)
    public void downloadStorageCsv(HttpServletResponse response, String hospitalPartyId) throws IOException {
        List<Object[]> storageList = adminStorageRepository.findAllHospitalStorageForExport(
                AdminUtils.emptyToNull(hospitalPartyId));
        AdminUtils.writeCsv(response, "hospital-storage-list.csv",
                "Organization Name,Plan,Party ID,Active Users,Total Storage (GB),Used Storage (GB),Remaining Storage (GB)",
                writer -> storageList.stream()
                        .map(this::mapToStorageDTO)
                        .forEach(dto ->
                        writer.printf("%s,%s,%s,%d,%s,%.2f GB,%s%n",
                                AdminUtils.safeCsv(dto.getOrganizationName()),
                                AdminUtils.safeCsv(dto.getPlan()),
                                AdminUtils.safeCsv(dto.getPartyId()),
                                dto.getActiveUserCount(),
                                dto.getTotalStorage(),
                                dto.getUsedInGb() != null ? dto.getUsedInGb().setScale(2, RoundingMode.HALF_UP) + " GB" : "0.00 GB",
                                dto.getRemainingStorage())));
    }
    
    // ======================== HOSPITAL SEARCH ========================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> searchHospitals(String searchString) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Object[]> hospitals = adminStorageRepository.searchHospitals(
                AdminUtils.emptyToNull(searchString));
        
        for (Object[] hospital : hospitals) {
            Map<String, Object> item = new HashMap<>();
            item.put("PARTY_ID", hospital[0]);
            item.put("GROUP_NAME", hospital[1]);
            result.add(item);
        }
        
        return result;
    }

    // ======================== PRIVATE HELPERS ========================

    private AdminStorageDTO mapToStorageDTO(Object[] row) {
        String plan = AdminUtils.safeString(row, 2);
        Long activeUserCount = AdminUtils.safeLong(row, 5);
        Integer storageLimit = getStorageLimit(plan);
        BigDecimal usedInGb = AdminUtils.safeBigDecimal(row, 4);

        AdminStorageDTO dto = AdminStorageDTO.builder()
                .organizationName(AdminUtils.safeString(row, 1))
                .plan(Optional.ofNullable(plan)
						.map(AdminUtils::formatPlanDisplayLabel).orElse(null))
                .partyId(AdminUtils.safeString(row, 3))
                .activeUserCount(activeUserCount)
                .usedInGb(usedInGb)
                .totalRows(AdminUtils.safeLong(row, 0))
                .storageLimit(storageLimit)
                .build();
        
        // Calculate total and remaining storage
        String totalStorage = getTotalStorage(activeUserCount, storageLimit);
        dto.setTotalStorage(totalStorage);
        
        if (!"Unlimited".equals(totalStorage) && usedInGb != null) {
            BigDecimal total = new BigDecimal(totalStorage.replace(" GB", ""));
            BigDecimal remaining = total.subtract(usedInGb).setScale(2, RoundingMode.HALF_UP);
            dto.setRemainingStorage(remaining + " GB");
        } else {
            dto.setRemainingStorage("Unlimited");
        }
        
        return dto;
    }

    private Integer getStorageLimit(String plan) {
        if (plan == null) return 0;
        
        switch (plan) {
            case "BASIC_MONTHLY":
            case "BASIC_YEARLY":
                return 30;
            case "PREMIUM_MONTHLY":
            case "PREMIUM_YEARLY":
                return 60;
            case "PREMIUM_MONTHLY_PLUS":
            case "PREMIUM_YEARLY_PLUS":
                return 90;
            case "ENTERPRISE_MONTHLY":
            case "ENTERPRISE_YEARLY":
                return 100;
            default:
                return 0;
        }
    }

    private String getTotalStorage(Long activeUserCount, Integer limit) {
        if (limit == 100) {
            return "Unlimited";
        }
        if (activeUserCount != null && activeUserCount > 0) {
            BigDecimal total = BigDecimal.valueOf(activeUserCount * limit);
            return total.setScale(2, RoundingMode.HALF_UP) + " GB";
        }
        return limit + " GB";
    }

}