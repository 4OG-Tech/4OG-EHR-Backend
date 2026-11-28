package com.health.admin.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.health.admin.dto.AdminEhrModuleUsageDTO;
import com.health.admin.repository.AdminEhrModuleUsageRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminEhrModuleUsageService {

    private final AdminEhrModuleUsageRepository adminEhrModuleUsageRepository;

    public Page<AdminEhrModuleUsageDTO> getEhrModuleUsage(String country, String fromDate,
            String toDate, Pageable pageable) {
        List<AdminEhrModuleUsageDTO> dtos = fetchMergedResults(country, fromDate, toDate);

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), dtos.size());
        List<AdminEhrModuleUsageDTO> page = start > dtos.size() ? List.of() : dtos.subList(start, end);
        return new PageImpl<>(page, pageable, dtos.size());
    }

    public void downloadEhrModuleUsageCsv(HttpServletResponse response, String country,
            String fromDate, String toDate) throws IOException {
        List<AdminEhrModuleUsageDTO> dtos = fetchMergedResults(country, fromDate, toDate);
        AdminUtils.writeCsv(response, "ehr-module-usage.csv",
                "Module,Total Usage,Favs,Past,UN-CODED,ICD10,CVX,SNOMED,RXNORM,CPT,HCPCS,LOINC,ICD10_PCS,HOSP_CODE",
                writer -> dtos.forEach(r -> writer.printf("%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",
                        r.getModule(), r.getTotalUsage(), r.getFavs(), r.getPast(), r.getUnCoded(),
                        r.getIcd10(), r.getCvx(), r.getSnomed(), r.getRxnorm(),
                        r.getCpt(), r.getHcpcs(), r.getLoinc(), r.getIcd10Pcs(), r.getHospCode())));
    }

    /**
     * Fetches filtered module usage + global counts (favs/past) in 2 separate queries
     * and merges them in Java. This avoids running 16 unfiltered global COUNT subqueries
     * inside the main UNION ALL query.
     */
    private List<AdminEhrModuleUsageDTO> fetchMergedResults(String country, String fromDate, String toDate) {
        // Query 1: filtered module usage (totalUsage + coding breakdowns, favs/past = 0)
        List<AdminEhrModuleUsageDTO> dtos = adminEhrModuleUsageRepository
                .findEhrModuleUsage(AdminUtils.emptyToNull(country), AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate))
                .stream().map(this::mapToDTO).collect(Collectors.toList());

        // Query 2: global counts (favs/past) — unfiltered, runs once
        Map<String, long[]> globalCounts = adminEhrModuleUsageRepository.findEhrGlobalCounts()
                .stream().collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> new long[]{ AdminUtils.safeToLong(row[1]), AdminUtils.safeToLong(row[2]) },
                        (a, b) -> a // in case of duplicates, keep first
                ));

        // Merge: set favs/past from global counts
        dtos.forEach(dto -> {
            long[] counts = globalCounts.get(dto.getModule());
            if (counts != null) {
                dto.setFavs(counts[0]);
                dto.setPast(counts[1]);
            }
        });

        return dtos;
    }

    private AdminEhrModuleUsageDTO mapToDTO(Object[] obj) {
        return AdminEhrModuleUsageDTO.builder()
                .module(obj[0] == null ? null : obj[0].toString())
                .totalUsage(AdminUtils.safeToLong(obj[1]))
                .favs(AdminUtils.safeToLong(obj[2]))
                .past(AdminUtils.safeToLong(obj[3]))
                .unCoded(AdminUtils.safeToLong(obj[4]))
                .icd10(AdminUtils.safeToLong(obj[5]))
                .cvx(AdminUtils.safeToLong(obj[6]))
                .snomed(AdminUtils.safeToLong(obj[7]))
                .rxnorm(AdminUtils.safeToLong(obj[8]))
                .cpt(AdminUtils.safeToLong(obj[9]))
                .hcpcs(AdminUtils.safeToLong(obj[10]))
                .loinc(AdminUtils.safeToLong(obj[11]))
                .icd10Pcs(AdminUtils.safeToLong(obj[12]))
                .hospCode(AdminUtils.safeToLong(obj[13]))
                .build();
    }

}
