package com.health.admin.util;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;

import jakarta.servlet.http.HttpServletResponse;

public final class AdminUtils {

    private AdminUtils() {}

    // ======================== LABEL MAPS ========================

    private static final Map<String, String> PLAN_DISPLAY_LABELS = Map.of(
        "BASIC_MONTHLY", "Basic Monthly",
        "BASIC_YEARLY", "Basic Yearly",
        "PREMIUM_MONTHLY", "Premium Monthly",
        "PREMIUM_YEARLY", "Premium Yearly",
        "PREMIUM_PLUS_MONTHLY", "Premium Plus Monthly",
        "PREMIUM_PLUS_YEARLY", "Premium Plus Yearly",
        "ENTERPRISE_MONTHLY", "Enterprise Monthly",
        "ENTERPRISE_YEARLY", "Enterprise Yearly",
        "PREMIUM_MONTHLY_PLUS", "Premium Plus Monthly",
        "PREMIUM_YEARLY_PLUS", "Premium Plus Yearly"
    );

    private static final Map<String, String> ACCOUNT_STATUS_LABELS = Map.of(
        "PARTY_ACTIVATED", "Activated",
        "PARTY_DISABLED", "Suspended",
        "PARTY_PENDING", "Not Activated",
        "PARTY_CANCELLED", "Deactivated",
        "NOTINTEREST", "Not Interest"
    );

    private static final Map<String, String> SUBSCRIPTION_STATUS_LABELS = Map.of(
        "active", "Active",
        "trialing", "Trialing",
        "past_due", "Past Due",
        "unpaid", "Unpaid",
        "canceled", "Canceled",
        "notactive", "Not Active",
        "incomplete", "Incomplete",
        "incomplete_expired", "Incomplete Expired"
    );

    // ======================== CSV HELPERS ========================

    public static void writeCsv(HttpServletResponse response, String filename,
            String header, Consumer<PrintWriter> rowWriter) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        try (PrintWriter writer = response.getWriter()) {
            writer.println(header);
            rowWriter.accept(writer);
        }
    }

    public static String safeCsv(Object value) {
        if (value == null) return "";
        String str = value.toString().replace("\"", "\"\"");
        return (str.contains(",") || str.contains("\"") || str.contains("\n"))
                ? "\"" + str + "\"" : str;
    }

    // ======================== SAFE EXTRACTION FROM Object[] ========================

    public static String safeString(Object[] arr, int index) {
        if (arr == null || index >= arr.length || arr[index] == null) {
            return null;
        }
        return arr[index].toString();
    }

    public static Long safeLong(Object[] arr, int index) {
        if (arr == null || index >= arr.length || arr[index] == null) {
            return 0L;
        }
        try {
            return Long.parseLong(arr[index].toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    public static BigDecimal safeBigDecimal(Object[] arr, int index) {
        if (arr == null || index >= arr.length || arr[index] == null) {
            return BigDecimal.ZERO;
        }
        try {
            return BigDecimal.valueOf(Double.parseDouble(arr[index].toString()))
                    .setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    public static Timestamp safeTimestamp(Object[] arr, int index) {
        if (arr == null || index >= arr.length || arr[index] == null) {
            return null;
        }
        try {
            Object value = arr[index];
            if (value instanceof Timestamp) {
                return (Timestamp) value;
            } else if (value instanceof java.util.Date) {
                return new Timestamp(((java.util.Date) value).getTime());
            }
            return Timestamp.valueOf(value.toString());
        } catch (Exception e) {
            return null;
        }
    }

    // ======================== SAFE VALUE CONVERTERS ========================

    public static Long safeToLong(Object value) {
        if (value == null) return 0L;
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    // ======================== COMMON HELPERS ========================

    public static boolean isEmpty(Object value) {
        if (value == null) return true;
        if (value instanceof String str) return str.isBlank();
        if (value instanceof Collection<?> col) return col.isEmpty();
        if (value instanceof Map<?, ?> map) return map.isEmpty();
        if (value.getClass().isArray()) return java.lang.reflect.Array.getLength(value) == 0;
        return false;
    }

    public static String emptyToNull(String input) {
        return (input == null || input.trim().isEmpty()) ? null : input;
    }

    // ======================== PAGINATED RESPONSE ========================

    public static <T> ResponseEntity<Map<String, Object>> buildPaginatedResponse(String contentText, Page<T> pageData) {
        Map<String, Object> response = new HashMap<>();
        response.put(contentText, pageData.getContent());
        response.put("pageable", pageData.getPageable());
        response.put("last", pageData.isLast());
        response.put("totalElements", pageData.getTotalElements());
        response.put("totalPages", pageData.getTotalPages());
        response.put("numberOfElements", pageData.getNumberOfElements());
        response.put("size", pageData.getSize());
        response.put("number", pageData.getNumber());
        response.put("sort", pageData.getSort());
        response.put("first", pageData.isFirst());
        response.put("empty", pageData.isEmpty());
        return ResponseEntity.ok(response);
    }

    // ======================== FORMAT HELPERS ========================

    public static String uppercaseToTitleCase(String str) {
        if (isEmpty(str)) return str;
        str = str.toLowerCase().replace("_", " ");
        StringBuilder titleCase = new StringBuilder(str.length());
        boolean capitalizeNext = true;

        for (char c : str.toCharArray()) {
            if (Character.isWhitespace(c)) {
                capitalizeNext = true;
            } else if (capitalizeNext) {
                c = Character.toUpperCase(c);
                capitalizeNext = false;
            }
            titleCase.append(c);
        }
        return titleCase.toString();
    }

    public static String formatPlanDisplayLabel(String plan) {
        if (isEmpty(plan)) return plan;
        return PLAN_DISPLAY_LABELS.getOrDefault(plan, uppercaseToTitleCase(plan));
    }

    public static String formatAccountStatusLabel(String status) {
        if (isEmpty(status)) return status;
        return ACCOUNT_STATUS_LABELS.getOrDefault(status,
                status.startsWith("PARTY_") ? uppercaseToTitleCase(status.substring(6)) : uppercaseToTitleCase(status));
    }

    public static String formatSubscriptionStatusLabel(String status) {
        if (isEmpty(status)) return status;
        return SUBSCRIPTION_STATUS_LABELS.getOrDefault(status, uppercaseToTitleCase(status));
    }

    public static String formatedRoleName(String role) {
        return switch (role) {
            case "HOSPITAL-ADMIN" -> "Admin";
            case "HOSPITAL-OWNER" -> "Owner";
            case "HOSPITAL" -> "Owner";
            case "DOCTOR" -> "Doctor";
            case "HOSPITAL-USER" -> "Standard User";
            case "FRONT-OFFICE-USER" -> "Front-Office User";
            case "LAB-USER" -> "Lab Technician";
            case "PHARMACY-USER" -> "Pharmacist";
            case "PATIENT" -> "Patient";
            default -> role;
        };
    }

    // ======================== PHONE FORMATTER ========================

    public static String getFormatedPhoneNumber(String phone, String countryCode) {
        try {
            if (phone == null || phone.trim().isEmpty()) return "";
            PhoneNumber pn = PhoneNumberUtil.getInstance().parse("+" + phone, countryCode);
            return PhoneNumberUtil.getInstance().format(pn, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL);
        } catch (NumberParseException e) {
            return null;
        }
    }
}
