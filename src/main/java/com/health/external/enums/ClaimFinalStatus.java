package com.health.external.enums;

/**
 * Enum representing the final status of a claim based on statusCategoryCode from external API.
 * Maps X12 837/277 status category codes to internal claim statuses.
 */
public enum ClaimFinalStatus {
    /**
     * F1 - Finalized – Paid (Priority: 100)
     * Claim has been processed and payment issued
     */
    PAID(100, false),

    /**
     * F3 - Finalized – Adjusted (Priority: 90)
     * Claim paid with adjustments
     */
    ADJUSTED(90, false),

    /**
     * F2 - Finalized – Denied (Priority: 80)
     * Claim was denied - may allow resubmit after corrections
     */
    DENIED(80, true),

    /**
     * F4, F5, etc - Other Finalized statuses (Priority: 70)
     */
    FINALIZED(70, false),

    /**
     * P* - Pending/Processing (Priority: 60)
     * Claim is being processed
     */
    PENDING(60, false),

    /**
     * A* - Accepted/Acknowledged (Priority: 50)
     * Claim received and accepted
     */
    ACCEPTED(50, false),

    /**
     * E* - Error (Priority: 10)
     * Invalid request or entity not found
     */
    ERROR(10, true);

    private final int priority;
    private final boolean allowResubmit;

    ClaimFinalStatus(int priority, boolean allowResubmit) {
        this.priority = priority;
        this.allowResubmit = allowResubmit;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isAllowResubmit() {
        return allowResubmit;
    }

    /**
     * Maps statusCategoryCode from API to ClaimFinalStatus enum
     * @param statusCategoryCode The status category code (e.g., "F1", "P0", "E0")
     * @return ClaimFinalStatus enum value
     */
    public static ClaimFinalStatus fromStatusCategoryCode(String statusCategoryCode) {
        if (statusCategoryCode == null || statusCategoryCode.isBlank()) {
            return ERROR;
        }

        // F1 - Paid
        if ("F1".equalsIgnoreCase(statusCategoryCode)) {
            return PAID;
        }
        // F2 - Denied
        if ("F2".equalsIgnoreCase(statusCategoryCode)) {
            return DENIED;
        }
        // F3 - Adjusted
        if ("F3".equalsIgnoreCase(statusCategoryCode)) {
            return ADJUSTED;
        }
        // F4, F5, etc - Other Finalized
        if (statusCategoryCode.toUpperCase().startsWith("F")) {
            return FINALIZED;
        }
        // P* - Pending
        if (statusCategoryCode.toUpperCase().startsWith("P")) {
            return PENDING;
        }
        // A* - Accepted
        if (statusCategoryCode.toUpperCase().startsWith("A")) {
            return ACCEPTED;
        }
        // E* - Error
        if (statusCategoryCode.toUpperCase().startsWith("E")) {
            return ERROR;
        }

        return ERROR;
    }

    /**
     * Check if this status should be stored in database
     * @return true if valid (A, F, P prefixes), false for errors
     */
    public boolean isValid() {
        return this != ERROR;
    }

    /**
     * Get the highest priority status from a list of statuses
     */
    public static ClaimFinalStatus getHighestPriority(ClaimFinalStatus status1, ClaimFinalStatus status2) {
        if (status1 == null) return status2;
        if (status2 == null) return status1;
        return status1.getPriority() > status2.getPriority() ? status1 : status2;
    }
}
