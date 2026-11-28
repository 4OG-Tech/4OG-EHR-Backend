package com.health.admin.service;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.health.admin.dto.AdminSmsUtilizationDTO;
import com.health.admin.repository.AdminSmsUtilizationRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminSmsUtilizationService {

    private final AdminSmsUtilizationRepository adminSmsUtilizationRepository;

    public Page<AdminSmsUtilizationDTO> getSmsUtilization(String search, Pageable pageable) {
        return adminSmsUtilizationRepository.findSmsUtilization(
                AdminUtils.emptyToNull(search), pageable)
                .map(this::mapToDTO);
    }

    public void downloadSmsUtilizationCsv(HttpServletResponse response, String search) throws IOException {
        List<Object[]> rows = adminSmsUtilizationRepository.findSmsUtilizationForExport(AdminUtils.emptyToNull(search));
        AdminUtils.writeCsv(response, "sms-utilization.csv",
                "Org Name,Plan,No. of Users,Total,Used,Remaining",
                writer -> rows.stream().map(this::mapToDTO).forEach(u -> writer.printf("%s,%s,%s,%s,%s,%s%n",
                        AdminUtils.safeCsv(u.getOrgName()), AdminUtils.safeCsv(u.getPlan()), AdminUtils.safeCsv(u.getNoOfUsers()),
                        AdminUtils.safeCsv(u.getTotal()), AdminUtils.safeCsv(u.getUsed()), AdminUtils.safeCsv(u.getRemaining()))));
    }

    public void resetSmsCount(String orgId) {
        adminSmsUtilizationRepository.resetSmsCount(orgId);
    }

    private AdminSmsUtilizationDTO mapToDTO(Object[] obj) {
        int smsCount = AdminUtils.isEmpty(obj[4]) ? 0 : Integer.parseInt(obj[4].toString());
        int smsLimit = AdminUtils.isEmpty(obj[5]) ? 0 : Integer.parseInt(obj[5].toString());

        return AdminSmsUtilizationDTO.builder()
                .orgId(AdminUtils.isEmpty(obj[0]) ? null : obj[0].toString())
                .orgName(AdminUtils.isEmpty(obj[1]) ? null : obj[1].toString())
                .plan(AdminUtils.isEmpty(obj[2]) ? null : obj[2].toString())
                .noOfUsers(AdminUtils.isEmpty(obj[3]) ? 0 : Integer.parseInt(obj[3].toString()))
                .total(smsLimit)
                .used(smsCount)
                .remaining(Math.max(0, smsLimit - smsCount))
                .build();
    }

}
