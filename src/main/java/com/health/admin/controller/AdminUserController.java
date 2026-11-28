package com.health.admin.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.admin.constants.AdminConstants;
import com.health.admin.dto.AdminEprescribingCredentialsDTO;
import com.health.admin.dto.AdminEprescribingCredentialsRequestDTO;
import com.health.admin.dto.AdminEprescribingDetailDTO;
import com.health.admin.dto.AdminEprescribingStatusRequestDTO;
import com.health.admin.dto.AdminExtendTrialRequestDTO;
import com.health.admin.dto.AdminPaymentHistoryDTO;
import com.health.admin.dto.AdminSubscriptionUserDetailResponseDTO;
import com.health.admin.dto.AdminUrlVerifyResponseDTO;
import com.health.admin.dto.AdminUserDetailDTO;
import com.health.admin.dto.AdminUserDetailDTO.LabOrderInfo;
import com.health.admin.dto.FeedbackInfoDTO;
import com.health.admin.service.AdminFeedbackService;
import com.health.admin.service.AdminUserService;
import com.health.admin.service.AdminUserSummaryService;
import com.health.admin.util.AdminUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(AdminConstants.ADMIN_BASE_PATH + AdminConstants.USERS_PATH)
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final AdminUserSummaryService adminUserSummaryService;    
    private final AdminFeedbackService adminFeedbackService;
    
 // ======================== USER LIST ENDPOINTS ========================

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getUserList(
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "hospitalPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @RequestParam(value = "doctorPartyId", required = false, defaultValue = "") String doctorPartyId,
            @RequestParam(value = "dateFilter", required = false, defaultValue = "") String dateFilter,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "gender", required = false, defaultValue = "") String gender,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("userList",
                adminUserService.getUserList(accountStatus, hospitalPartyId, doctorPartyId, dateFilter, fromDate, toDate, country, gender, search, pageable));
    }

    @GetMapping("/list/download/csv")
    public void downloadUserListCsv(HttpServletResponse response,
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "hospitalPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @RequestParam(value = "dateFilter", required = false, defaultValue = "") String dateFilter,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "gender", required = false, defaultValue = "") String gender,
            @RequestParam(value = "search", required = false, defaultValue = "") String search) throws IOException {
        adminUserService.downloadUserListCsv(response, accountStatus, hospitalPartyId, dateFilter, fromDate, toDate, country, gender, search);
    }

    // ======================== USER DETAILS ========================
    
    @GetMapping("/detail")
    public ResponseEntity<AdminUserDetailDTO> getUserDetail(
            @RequestParam("partyId") String partyId) {
        return ResponseEntity.ok(adminUserService.getUserDetail(partyId));
    }

    @GetMapping("/lab-order")
    public ResponseEntity<LabOrderInfo> getLabOrderByPartyId(
            @RequestParam("partyId") String partyId) {
        return ResponseEntity.ok(adminUserService.getLabOrderByPartyId(partyId));
    }

    @GetMapping("/detail/download/csv")
    public void downloadUserDetailCsv(HttpServletResponse response,
            @RequestParam("partyId") String partyId) throws IOException {
        adminUserService.downloadUserDetailCsv(response, partyId);
    }

    @GetMapping("/visits/download/csv")
    public void downloadUserVisitsCsv(HttpServletResponse response,
            @RequestParam("partyId") String partyId) throws IOException {
        adminUserService.downloadUserVisitsCsv(response, partyId);
    }

    // ======================== USER SUMMARY ENDPOINTS ========================

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getUserSummary() {
        return ResponseEntity.ok(adminUserSummaryService.getUserSummary());
    }

    @GetMapping("/summary/download/csv")
    public void downloadUserSummaryCsv(HttpServletResponse response) throws IOException {
        adminUserSummaryService.downloadUserSummaryCsv(response);
    }

    @GetMapping("/summary/country-status/download/csv")
    public void downloadCountryStatusCsv(HttpServletResponse response) throws IOException {
        adminUserSummaryService.downloadCountryStatusCsv(response);
    }
    
    // ===================== User Feedback ==================================
    
    @GetMapping(AdminConstants.FEEDBACK_PATH)
    public ResponseEntity<Map<String, Object>> getFeedbacks(
            @RequestParam(value = "feedbackType", required = true) String feedbackType,
            @RequestParam(value = "userPartyId", required = false, defaultValue = "") String hospitalPartyId,
            @RequestParam(value = "userType", required = false, defaultValue = "") String userType,
            @RequestParam(value = "userRating", required = false, defaultValue = "") String userRating,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
            @RequestParam(value = "showRows", required = false, defaultValue = "100") Integer showRows) {
        
        return ResponseEntity.ok(adminFeedbackService.getFeedbacks(
                feedbackType, hospitalPartyId, userType, userRating, country, pageNo, showRows));
    }
    
    @GetMapping(AdminConstants.FEEDBACK_PATH + "/search-users")
    public ResponseEntity<List<Map<String, String>>> searchFeedbackUsers(
            @RequestParam(value = "search", required = false, defaultValue = "") String search) {

        return ResponseEntity.ok(adminFeedbackService.searchFeedbackUsers(search));
    }

    @GetMapping(AdminConstants.FEEDBACK_PATH + "/info")
    public ResponseEntity<FeedbackInfoDTO> getFeedbackInfo(
            @RequestParam(value = "ratingId", required = true) String ratingId,
            @RequestParam(value = "source", required = false, defaultValue = "USER_RATINGS") String source) {

        return ResponseEntity.ok(adminFeedbackService.getFeedbackInfo(ratingId, source));
    }

    // ======================== SUBSCRIPTION ENDPOINTS ========================

    @GetMapping(AdminConstants.SUBSCRIPTION_PATH)
    public ResponseEntity<Map<String, Object>> getSubscriptionUsers(
            @RequestParam(value = "partyId", required = false, defaultValue = "") String partyId,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "plan", required = false, defaultValue = "") String plan,
            @RequestParam(value = "subscriptionStatus", required = false, defaultValue = "") String subscriptionStatus,
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("subscriptionUsers",
                adminUserService.getSubscriptionUsers(partyId, search, country, plan, subscriptionStatus, accountStatus, fromDate, toDate, pageable));
    }

    @GetMapping(AdminConstants.SUBSCRIPTION_PATH + "/detail")
    public ResponseEntity<AdminSubscriptionUserDetailResponseDTO> getSubscriptionUserDetail(
            @RequestParam("partyId") String partyId) {
        return ResponseEntity.ok(adminUserService.getSubscriptionUserDetail(partyId));
    }

    @GetMapping(AdminConstants.SUBSCRIPTION_PATH + "/payment-history")
    public ResponseEntity<List<AdminPaymentHistoryDTO>> getPaymentHistory(
            @RequestParam("partyId") String partyId) {
        return ResponseEntity.ok(adminUserService.getPaymentHistory(partyId));
    }

    @GetMapping(AdminConstants.SUBSCRIPTION_PATH + "/payment-history/download/csv")
    public void downloadPaymentHistoryCsv(HttpServletResponse response,
            @RequestParam("partyId") String partyId) throws IOException {
        adminUserService.downloadPaymentHistoryCsv(response, partyId);
    }

    @GetMapping(AdminConstants.SUBSCRIPTION_PATH + "/download/csv")
    public void downloadSubscriptionUsersCsv(HttpServletResponse response,
            @RequestParam(value = "partyId", required = false, defaultValue = "") String partyId,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "country", required = false, defaultValue = "") String country,
            @RequestParam(value = "plan", required = false, defaultValue = "") String plan,
            @RequestParam(value = "subscriptionStatus", required = false, defaultValue = "") String subscriptionStatus,
            @RequestParam(value = "accountStatus", required = false, defaultValue = "") String accountStatus,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate) throws IOException {
        adminUserService.downloadSubscriptionUsersCsv(response, partyId, search, country, plan,
                subscriptionStatus, accountStatus, fromDate, toDate);
    }

    @GetMapping(AdminConstants.SUBSCRIPTION_PATH + "/active-users")
    public ResponseEntity<Map<String, Object>> getActiveSubscriptionUsers(
            @RequestParam("partyId") String partyId,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("activeSubscriptionUsers",
                adminUserService.getActiveSubscriptionUsers(partyId, pageable));
    }

    @PostMapping(AdminConstants.SUBSCRIPTION_PATH + "/extend-trial")
    public ResponseEntity<Map<String, Object>> extendTrial(
            @RequestBody AdminExtendTrialRequestDTO requestDTO) {
        return ResponseEntity.ok(adminUserService.extendTrial(requestDTO));
    }

    // ======================== E-PRESCRIBING ENDPOINTS ========================

    @GetMapping(AdminConstants.EPRESCRIBING_PATH)
    public ResponseEntity<Map<String, Object>> getEprescribingUsers(
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "status", required = false, defaultValue = "") String status,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate,
            @PageableDefault(page = 0, size = 50) Pageable pageable) {
        return AdminUtils.buildPaginatedResponse("eprescribingUsers",
                adminUserService.getEprescribingUsers(search, status, fromDate, toDate, pageable));
    }

    @GetMapping(AdminConstants.EPRESCRIBING_PATH + "/download/csv")
    public void downloadEprescribingUsersCsv(HttpServletResponse response,
            @RequestParam(value = "search", required = false, defaultValue = "") String search,
            @RequestParam(value = "status", required = false, defaultValue = "") String status,
            @RequestParam(value = "fromDate", required = false, defaultValue = "") String fromDate,
            @RequestParam(value = "toDate", required = false, defaultValue = "") String toDate) throws IOException {
        adminUserService.downloadEprescribingUsersCsv(response, search, status, fromDate, toDate);
    }

    @GetMapping(AdminConstants.EPRESCRIBING_PATH + "/detail")
    public ResponseEntity<AdminEprescribingDetailDTO> getEprescribingDetail(
            @RequestParam("partyId") String partyId) {
        return ResponseEntity.ok(adminUserService.getEprescribingDetail(partyId));
    }

    @GetMapping(AdminConstants.EPRESCRIBING_PATH + "/detail/download/csv")
    public void downloadEprescribingDetailCsv(HttpServletResponse response,
            @RequestParam("partyId") String partyId) throws IOException {
        adminUserService.downloadEprescribingDetailCsv(response, partyId);
    }

    @GetMapping(AdminConstants.EPRESCRIBING_PATH + "/credentials")
    public ResponseEntity<AdminEprescribingCredentialsDTO> getChcCredentials(
            @RequestParam("partyId") String partyId) {
        return ResponseEntity.ok(adminUserService.getChcCredentials(partyId));
    }

    @GetMapping(AdminConstants.EPRESCRIBING_PATH + "/verify-url")
    public ResponseEntity<AdminUrlVerifyResponseDTO> verifyChcUrl(
            @RequestParam("partyId") String partyId) {
        return ResponseEntity.ok(adminUserService.verifyChcUrl(partyId));
    }

    @PutMapping(AdminConstants.EPRESCRIBING_PATH + "/credentials")
    public ResponseEntity<Map<String, Object>> updateChcCredentials(
            @RequestBody AdminEprescribingCredentialsRequestDTO requestDTO) {
        return ResponseEntity.ok(adminUserService.updateChcCredentials(requestDTO));
    }

    @PutMapping(AdminConstants.EPRESCRIBING_PATH + "/status")
    public ResponseEntity<Map<String, Object>> changeEprescribingStatus(
            @RequestBody AdminEprescribingStatusRequestDTO requestDTO) {
        return ResponseEntity.ok(adminUserService.changeEprescribingStatus(requestDTO));
    }
}
