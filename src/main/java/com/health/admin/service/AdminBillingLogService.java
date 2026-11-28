package com.health.admin.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.health.admin.dto.AdminBillingLogDTO;
import com.health.admin.repository.AdminBillingLogRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminBillingLogService {

    private final AdminBillingLogRepository adminBillingLogRepository;

    public Page<AdminBillingLogDTO> getBillingLogs(String userPartyId, String patientPartyId,
            String invoiceId, String fromDate, String toDate, String paymentStatus, Pageable pageable) {
        return adminBillingLogRepository.findBillingLogs(
                AdminUtils.emptyToNull(userPartyId),
                AdminUtils.emptyToNull(patientPartyId),
                AdminUtils.emptyToNull(invoiceId),
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(toDate),
                AdminUtils.emptyToNull(paymentStatus),
                pageable).map(this::mapToBillingLogDTO);
    }

    public Map<String, Object> getBillingStats(String userPartyId, String patientPartyId,
            String invoiceId, String fromDate, String toDate, String paymentStatus) {
        List<Object[]> statsList = adminBillingLogRepository.findBillingStats(
                AdminUtils.emptyToNull(userPartyId),
                AdminUtils.emptyToNull(patientPartyId),
                AdminUtils.emptyToNull(invoiceId),
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(toDate),
                AdminUtils.emptyToNull(paymentStatus));

        Object[] stats = (statsList == null || statsList.isEmpty()) ? null : statsList.get(0);
        Map<String, Object> result = new HashMap<>();
        result.put("total",    (stats == null || AdminUtils.isEmpty(stats[0])) ? 0.0 : Double.parseDouble(stats[0].toString()));
        result.put("paid",     (stats == null || AdminUtils.isEmpty(stats[1])) ? 0.0 : Double.parseDouble(stats[1].toString()));
        result.put("unpaid",   (stats == null || AdminUtils.isEmpty(stats[2])) ? 0.0 : Double.parseDouble(stats[2].toString()));
        result.put("overpaid", (stats == null || AdminUtils.isEmpty(stats[3])) ? 0.0 : Double.parseDouble(stats[3].toString()));
        return result;
    }

    public void downloadBillingLogsCsv(HttpServletResponse response, String userPartyId,
            String patientPartyId, String invoiceId, String fromDate, String toDate,
            String paymentStatus) throws IOException {
        List<Object[]> records = adminBillingLogRepository.findBillingLogsForExport(
                AdminUtils.emptyToNull(userPartyId),
                AdminUtils.emptyToNull(patientPartyId),
                AdminUtils.emptyToNull(invoiceId),
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(toDate),
                AdminUtils.emptyToNull(paymentStatus));
        AdminUtils.writeCsv(response, "billing-logs.csv",
                "Created On,Bill ID,Doctor,Patient,Total,Paid",
                writer -> records.stream().map(this::mapToBillingLogDTO).forEach(r ->
                        writer.printf("%s,%s,%s,%s,%.2f,%.2f%n",
                                AdminUtils.safeCsv(r.getCreatedOn()), AdminUtils.safeCsv(r.getBillId()),
                                AdminUtils.safeCsv(r.getDoctor()), AdminUtils.safeCsv(r.getPatient()),
                                r.getTotal(), r.getPaid())));
    }

    private AdminBillingLogDTO mapToBillingLogDTO(Object[] obj) {
        String patientFirstName = AdminUtils.isEmpty(obj[4]) ? "" : obj[4].toString().trim();
        String patientLastName  = AdminUtils.isEmpty(obj[5]) ? "" : obj[5].toString().trim();
        String doctorFirstName  = AdminUtils.isEmpty(obj[6]) ? "" : obj[6].toString().trim();
        String doctorLastName   = AdminUtils.isEmpty(obj[7]) ? "" : obj[7].toString().trim();

        String invoiceId = AdminUtils.isEmpty(obj[0]) ? null : obj[0].toString();
        double total = AdminUtils.isEmpty(obj[8]) ? 0.0 : Double.parseDouble(obj[8].toString());
        double paid  = AdminUtils.isEmpty(obj[9]) ? 0.0 : Double.parseDouble(obj[9].toString());

        String patientName = (patientFirstName + " " + patientLastName).trim();
        String doctorName  = (doctorFirstName  + " " + doctorLastName).trim();

        return AdminBillingLogDTO.builder()
                .id(invoiceId)
                .billId(invoiceId)
                .createdOn(AdminUtils.isEmpty(obj[1]) ? null : obj[1].toString())
                .patient(patientName.isEmpty() ? "-" : patientName)
                .doctor(doctorName.isEmpty()   ? "-" : doctorName)
                .total(total)
                .paid(paid)
                .build();
    }

    public List<Map<String, String>> searchBillIds(String search, String userPartyId, String patientPartyId) {
        return adminBillingLogRepository.searchBillIds(AdminUtils.emptyToNull(search), AdminUtils.emptyToNull(userPartyId), AdminUtils.emptyToNull(patientPartyId))
                .stream()
                .map(obj -> {
                    String invoiceId = Objects.toString(obj[0], "");
                    return Map.of(
                        "label", invoiceId.isEmpty() ? "-" : invoiceId,
                        "value", invoiceId
                    );
                })
                .collect(Collectors.toList());
    }

}
