package com.health.admin.service;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import com.health.admin.repository.AdminUserSummaryRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserSummaryService {

    private final AdminUserSummaryRepository adminUserSummaryRepository;

    // ======================== GET USER SUMMARY ========================

    public Map<String, Object> getUserSummary() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("accountStatus", getAccountStatus());
        response.put("subscriptionStatus", getSubscriptionStatus());
        response.put("vendorStatus", getVendorStatus());
        response.put("plans", getPlanStatus());
        response.put("countryStatus", getCountryStatus());
        return response;
    }

    // ======================== ACCOUNT STATUS ========================

    private List<Map<String, Object>> getAccountStatus() {
        List<Map<String, Object>> list = new ArrayList<>();

        Object[] counts = adminUserSummaryRepository.findAccountStatusCounts();
        Object[] row = (Object[]) counts[0];
        // row indices: 0-4 = owner counts (total, activated, suspended, deactivated, notInterest)
        //              5-9 = user counts  (total, activated, suspended, deactivated, notInterest)

        list.add(buildAccountRow("Signed Up", "Newly Registered", AdminUtils.safeLong(row, 0), AdminUtils.safeLong(row, 5)));
        list.add(buildAccountRow("Activated", "Active Registered", AdminUtils.safeLong(row, 1), AdminUtils.safeLong(row, 6)));
        list.add(buildAccountRow("Suspended", "Temporarily Inactive", AdminUtils.safeLong(row, 2), AdminUtils.safeLong(row, 7)));
        list.add(buildAccountRow("Deactivated", "Permanently Inactive", AdminUtils.safeLong(row, 3), AdminUtils.safeLong(row, 8)));
        list.add(buildAccountRow("Not Interest", "Not Showing Interest", AdminUtils.safeLong(row, 4), AdminUtils.safeLong(row, 9)));

        return list;
    }

    // ======================== SUBSCRIPTION STATUS ========================

    private List<Map<String, Object>> getSubscriptionStatus() {
        List<Map<String, Object>> list = new ArrayList<>();

        Object[] counts = adminUserSummaryRepository.findSubscriptionStatusCounts();
        Object[] row = (Object[]) counts[0];

        list.add(buildRow("Trial", "Users on a 14-day trial period", AdminUtils.safeLong(row, 1)));
        list.add(buildRow("Subscribed", "User subscribed to paid plan", AdminUtils.safeLong(row, 0)));
        list.add(buildRow("Past Due", "Users with outstanding payment dues", AdminUtils.safeLong(row, 2)));
        list.add(buildRow("Cancelled", "User subscription cancellation", AdminUtils.safeLong(row, 3)));

        return list;
    }

    // ======================== VENDOR STATUS ========================

    private List<Map<String, Object>> getVendorStatus() {
        List<Map<String, Object>> list = new ArrayList<>();

        Long ePrescribingCount = adminUserSummaryRepository.findEPrescribingCount();

        list.add(buildVendorRow("E-Prescribed", ePrescribingCount != null ? ePrescribingCount : 0L));
        list.add(buildVendorRow("Lab Order", 0L));

        return list;
    }

    // ======================== PLAN STATUS ========================

    private List<Map<String, Object>> getPlanStatus() {
        List<Map<String, Object>> list = new ArrayList<>();

        Object[] counts = adminUserSummaryRepository.findPlanStatusCounts();
        Object[] row = (Object[]) counts[0];

        list.add(buildPlanRow("Lite", AdminUtils.safeLong(row, 0)));
        list.add(buildPlanRow("Basic Monthly", AdminUtils.safeLong(row, 1)));
        list.add(buildPlanRow("Basic Yearly", AdminUtils.safeLong(row, 2)));
        list.add(buildPlanRow("Premium Monthly", AdminUtils.safeLong(row, 3)));
        list.add(buildPlanRow("Premium Yearly", AdminUtils.safeLong(row, 4)));
        list.add(buildPlanRow("Premium Monthly Plus", AdminUtils.safeLong(row, 5)));
        list.add(buildPlanRow("Premium Yearly Plus", AdminUtils.safeLong(row, 6)));
        list.add(buildPlanRow("Enterprise Monthly", AdminUtils.safeLong(row, 7)));
        list.add(buildPlanRow("Enterprise Yearly", AdminUtils.safeLong(row, 8)));

        return list;
    }

    // ======================== COUNTRY STATUS ========================

    private List<Map<String, Object>> getCountryStatus() {
        List<Map<String, Object>> list = new ArrayList<>();

        List<Object[]> rows = adminUserSummaryRepository.findCountryStatusCounts();
        for (Object[] row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("country", AdminUtils.safeString(row, 0));
            item.put("activeUserCount", AdminUtils.safeLong(row, 1));
            item.put("inactiveUserCount", AdminUtils.safeLong(row, 2));
            list.add(item);
        }

        return list;
    }

    // ======================== COUNTRY STATUS CSV DOWNLOAD ========================

    public void downloadCountryStatusCsv(HttpServletResponse response) throws IOException {
        List<Map<String, Object>> countryStatus = getCountryStatus();
        AdminUtils.writeCsv(response, "country-status.csv",
                "Country,Active User Count,Inactive User Count",
                writer -> countryStatus.forEach(row -> writer.printf("%s,%s,%s%n",
                        AdminUtils.safeCsv(row.get("country")),
                        AdminUtils.safeCsv(row.get("activeUserCount")),
                        AdminUtils.safeCsv(row.get("inactiveUserCount")))));
    }

    // ======================== CSV DOWNLOAD ========================

    public void downloadUserSummaryCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=user-summary.csv");

        Map<String, Object> summary = getUserSummary();

        try (PrintWriter writer = response.getWriter()) {
            // Account Status
            writer.println("Account Status");
            writer.println("Status,Description,Customer Count,User Count");
            writeSection(writer, (List<Map<String, Object>>) summary.get("accountStatus"),
                    new String[]{"status", "description", "customerCount", "userCount"});

            writer.println();

            // Subscription Status
            writer.println("Subscription Status");
            writer.println("Status,Description,User Count");
            writeSection(writer, (List<Map<String, Object>>) summary.get("subscriptionStatus"),
                    new String[]{"status", "description", "userCount"});

            writer.println();

            // Vendor Status
            writer.println("Vendor Status");
            writer.println("Status,User Count");
            writeSection(writer, (List<Map<String, Object>>) summary.get("vendorStatus"),
                    new String[]{"status", "userCount"});

            writer.println();

            // Plans
            writer.println("Plans");
            writer.println("Plan,User Count");
            writeSection(writer, (List<Map<String, Object>>) summary.get("plans"),
                    new String[]{"plan", "userCount"});

            writer.println();

            // Country Status
            writer.println("Country Status");
            writer.println("Country,Active User Count,Inactive User Count");
            writeSection(writer, (List<Map<String, Object>>) summary.get("countryStatus"),
                    new String[]{"country", "activeUserCount", "inactiveUserCount"});
        }
    }

    // ======================== PRIVATE HELPERS ========================

    private Map<String, Object> buildRow(String status, String description, Long userCount) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("status", status);
        row.put("description", description);
        row.put("userCount", userCount);
        return row;
    }

    private Map<String, Object> buildAccountRow(String status, String description, Long customerCount, Long userCount) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("status", status);
        row.put("description", description);
        row.put("customerCount", customerCount);
        row.put("userCount", userCount);
        return row;
    }

    private Map<String, Object> buildVendorRow(String status, Long userCount) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("status", status);
        row.put("userCount", userCount);
        return row;
    }

    private Map<String, Object> buildPlanRow(String plan, Long userCount) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("plan", plan);
        row.put("userCount", userCount);
        return row;
    }

    private void writeSection(PrintWriter writer, List<Map<String, Object>> rows, String[] keys) {
        for (Map<String, Object> row : rows) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < keys.length; i++) {
                if (i > 0) sb.append(",");
                sb.append(AdminUtils.safeCsv(row.get(keys[i])));
            }
            writer.println(sb.toString());
        }
    }

}
