package com.health.admin.service;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.health.admin.dto.AdminAccountStatisticsDTO;
import com.health.admin.repository.AdminAccountStatisticsRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAccountStatisticsService {

    private final AdminAccountStatisticsRepository adminAccountStatisticsRepository;

    public Page<AdminAccountStatisticsDTO> getAccountStats(String country, String fromDate,
            String toDate, Pageable pageable) {
        return adminAccountStatisticsRepository.findAccountStats(
                AdminUtils.emptyToNull(country),
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(toDate),
                pageable).map(this::mapToDTO);
    }

    public void downloadAccountStatsCsv(HttpServletResponse response, String country,
            String fromDate, String toDate) throws IOException {
        List<Object[]> records = adminAccountStatisticsRepository.findAccountStatsForExport(
                AdminUtils.emptyToNull(country),
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(toDate));
        AdminUtils.writeCsv(response, "account-statistics.csv",
                "Created On,Accounts Created",
                writer -> records.stream().map(this::mapToDTO).forEach(r ->
                        writer.printf("%s,%d%n",
                                AdminUtils.safeCsv(r.getCreatedOn()), r.getAccountsCreated())));
    }

    private AdminAccountStatisticsDTO mapToDTO(Object[] obj) {
        return AdminAccountStatisticsDTO.builder()
                .createdOn(AdminUtils.isEmpty(obj[0]) ? null : obj[0].toString())
                .accountsCreated(AdminUtils.isEmpty(obj[1]) ? 0L : Long.parseLong(obj[1].toString()))
                .build();
    }

}
