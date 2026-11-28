package com.health.admin.constants;

/**
 * Constants for admin module
 * Centralized constants for admin-related operations
 */
public final class AdminConstants {

    private AdminConstants() {
        // Private constructor to prevent instantiation
    }

    public static final String ADMIN_BASE_PATH = "/api/admin";
    public static final String ADMIN_SECURITY_PATH = "/v1/api/admin";
    public static final String AUTH_PATH = "/auth";
    public static final String LOGIN_PATH = "/login";
    public static final String LOGOUT_PATH = "/logout";
    public static final String REFRESH_TOKEN_PATH = "/refresh-token";
    public static final String PROFILE_PATH = "/profile";

    // JWT Constants
    public static final String ADMIN_TOKEN_PREFIX = "admin_";
    public static final String ADMIN_CLAIM_KEY = "admin_id";
    public static final String ADMIN_ROLE_CLAIM = "admin_role";
    public static final long ACCESS_TOKEN_EXPIRY_MS = 3600000; // 1 hour
    public static final long REFRESH_TOKEN_EXPIRY_MS = 604800000; // 7 days

    // Security Constants
    public static final int MAX_LOGIN_ATTEMPTS = 5;
    public static final int ACCOUNT_LOCK_DURATION_MINUTES = 30;
    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 128;

    // Response Messages
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String LOGIN_FAILED = "Invalid email or password";
    public static final String ACCOUNT_LOCKED = "Account is locked. Please try again later";
    public static final String ACCOUNT_INACTIVE = "Account is inactive. Please contact support";
    public static final String TOKEN_REFRESHED = "Token refreshed successfully";
    public static final String INVALID_TOKEN = "Invalid or expired token";
    public static final String LOGOUT_SUCCESS = "Logout successful";

    // Cache Keys
    public static final String ADMIN_CACHE_PREFIX = "admin:";
    public static final String ADMIN_SESSION_CACHE = "admin:session:";
    public static final int ADMIN_CACHE_TTL_SECONDS = 3600;

    // Validation Messages
    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String PASSWORD_REQUIRED = "Password is required";
    public static final String INVALID_EMAIL_FORMAT = "Invalid email format";
    public static final String PASSWORD_TOO_SHORT = "Password must be at least 8 characters";

    // User Management Paths
    public static final String USERS_PATH = "/users";
    public static final String SUBSCRIPTION_PATH = "/subscription";
    public static final String EPRESCRIBING_PATH = "/eprescribing";
    public static final String COMMON_PATH = "/common";
    public static final String BILLING_PATH = "/billing";
    public static final String BILLING_LOGS_PATH = "/billing-logs";
    public static final String AUDIT_PATH = "/audit-records";
    public static final String PATIENTS_PATH = "/patients";
    public static final String PRIVILEGES_PATH = "/privileges";
    public static final String SMS_UTILIZATION_PATH = "/sms-utilization";
    public static final String ACCOUNT_STATS_PATH = "/account-statistics";
    public static final String EHR_MODULE_USAGE_PATH = "/ehr-module-usage";
    public static final String APPOINMENTS_PATH = "/appointments";
    public static final String MESSAGES_PATH = "/messages";
    public static final String ACTIVE_SESSIONS_PATH = "/active-sessions";
    public static final String SERVER_STATUS_PATH = "/server-status";
    public static final String STORAGE_PATH = "/storage";
    public static final String APPLOGIN_PATH = "/applogin";
    public static final String FEEDBACK_PATH = "/feedback";
    public static final String MEDICALLOG_PATH = "/medical-log";
    public static final String HOSPITAL_PATH = "/hospital";
}
