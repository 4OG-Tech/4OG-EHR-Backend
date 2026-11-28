package com.health.admin.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.ArrayList;
import java.util.HashMap;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.HospitalListDTO;
import com.health.admin.repository.HospitalListRepository;
import com.health.admin.util.AdminUtils;
import com.health.common.service.CommonService;
import com.health.common.repository.PartyRepository;
import com.health.common.repository.PersonRepository;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.MailDetailsDTO;
import com.health.external.dto.ResponseDTO;
import com.health.external.service.GenerateTemplateService;
import com.health.model.entity.Party;
import com.health.model.entity.Person;
import com.health.model.entity.UserLogin;
import com.health.users.repository.UserLoginRepository;
import com.health.subscription.service.SubscriptionService;
import com.health.subscription.dto.SubscriptionCancelRequest;
import com.health.subscription.dto.UpcomingPaymentResponseDTO;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class HospitalListService {

    private final HospitalListRepository hospitalListRepository;
    private final CommonService commonService;
    private final UserLoginRepository userLoginRepository;
    private final PersonRepository personRepository;
    private final GenerateTemplateService generateTemplateService;
    private final PartyRepository partyRepository;
    private final SubscriptionService subscriptionService;
    
    @Transactional(readOnly = true)
    public Page<HospitalListDTO> getHospitalList(
            String search,
            String fromDate,
            String thruDate,
            String country,
            String hospitalPartyId,
            String accountStatus,
            String subscriptionStatus,
            String planStatus,
            Pageable pageable) {

        String searchParam = AdminUtils.emptyToNull(search);
        searchParam = (searchParam != null) ? "%" + searchParam.trim() + "%" : "%";

        Page<Object[]> page = hospitalListRepository.findAllHospitals(
                searchParam,
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(thruDate),
                AdminUtils.emptyToNull(country),
                AdminUtils.emptyToNull(hospitalPartyId),
                AdminUtils.emptyToNull(accountStatus),
                AdminUtils.emptyToNull(subscriptionStatus),
                AdminUtils.emptyToNull(planStatus),
                pageable);
        
        return page.map(this::mapToHospitalListDTO);
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getHospitalDetails(String partyId) {
        Map<String, Object> result = new HashMap<>();
        
        // Get hospital details
        List<Object[]> hospitalDetails = hospitalListRepository.findHospitalDetails(partyId);
        Map<String, Object> detailsMap = new HashMap<>();
        if (hospitalDetails != null && !hospitalDetails.isEmpty()) {
            Object[] row = hospitalDetails.get(0);
            detailsMap.put("USER_LOGIN_ID", AdminUtils.safeString(row, 0));
            detailsMap.put("PRIMARY_PHONE", AdminUtils.safeString(row, 1));
            detailsMap.put("MOBILE_COUNTRY_CODE", AdminUtils.safeString(row, 2));
            detailsMap.put("FIRST_NAME", AdminUtils.safeString(row, 3));
            detailsMap.put("LAST_NAME", AdminUtils.safeString(row, 4));
            detailsMap.put("TEXT_NOTIFICATIONS", AdminUtils.safeString(row, 5));
            detailsMap.put("EMAIL_NOTIFICATIONS", AdminUtils.safeString(row, 6));
            detailsMap.put("PARTY_ID", AdminUtils.safeString(row, 7));
            detailsMap.put("STATUS_ID", AdminUtils.safeString(row, 8));
            detailsMap.put("CREATED_STAMP", AdminUtils.safeString(row, 9));
            detailsMap.put("GROUP_NAME", AdminUtils.safeString(row, 10));
        }
        
        // Get country name
        String countryName = "-";
        if (detailsMap.get("MOBILE_COUNTRY_CODE") != null) {
            String name = hospitalListRepository.getCountryName(detailsMap.get("MOBILE_COUNTRY_CODE").toString());
            countryName = name != null ? name : "-";
        }
        
        // Get visit times
        List<Object[]> visitTimes = hospitalListRepository.findVisitTimes(partyId);
        
        // Get source info
        List<Object[]> sourceList = hospitalListRepository.findSource(partyId);
        Map<String, Object> sourceMap = new HashMap<>();
        if (sourceList != null && !sourceList.isEmpty()) {
            Object[] row = sourceList.get(0);
            sourceMap.put("GEO_LOCATION", AdminUtils.safeString(row, 0));
            sourceMap.put("USER_AGENT", AdminUtils.safeString(row, 1));
            sourceMap.put("REFERED", AdminUtils.safeString(row, 2));
            sourceMap.put("REFERENCE", AdminUtils.safeString(row, 3));
        }
        
        // Get subscription service
        List<Object[]> subService = hospitalListRepository.findSubscriptionService(partyId);
        Map<String, Object> subMap = new HashMap<>();
        if (subService != null && !subService.isEmpty()) {
            Object[] row = subService.get(0);
            subMap.put("SUBSCRIPTION_STATUS", AdminUtils.safeString(row, 0));
            subMap.put("FEATURE_ID", AdminUtils.safeString(row, 1));
        }
        
        // Get deactivate user info
        List<Object[]> deactivateUser = hospitalListRepository.findDeactivateUser(partyId);
        Map<String, Object> deactivateMap = new HashMap<>();
        if (deactivateUser != null && !deactivateUser.isEmpty()) {
            deactivateMap.put("LAST_UPDATED_STAMP", deactivateUser.get(0)[0]);
        }
        
        // Get user counts
        Map<String, Object> userCountMap = new HashMap<>();
        userCountMap.put("DOCTOR", hospitalListRepository.countDoctors(partyId));
        userCountMap.put("HOSPITAL_USER", hospitalListRepository.countHospitalUsers(partyId));
        userCountMap.put("PATIENT", hospitalListRepository.countPatients(partyId));
        userCountMap.put("ActiveDoctor", hospitalListRepository.countActiveDoctors(partyId));
        userCountMap.put("DeactivatedDoctor", hospitalListRepository.countDeactivatedDoctors(partyId));
        userCountMap.put("ActiveUser", hospitalListRepository.countActiveUsers(partyId));
        userCountMap.put("DeactivatedUser", hospitalListRepository.countDeactivatedUsers(partyId));
        
        // Build result
        result.put("partyId", partyId);
        result.put("details", detailsMap);
        result.put("country", countryName);
        result.put("time", visitTimes);
        result.put("source", sourceMap);
        result.put("subscriptionService", subMap);
        result.put("deactivateUser", deactivateMap);
        result.put("hospitalUserCount", userCountMap);

        // Get subscription user count from Stripe
        try {
            UpcomingPaymentResponseDTO upcomingPayment = subscriptionService.getUpcomingPayments(partyId);
            if (upcomingPayment.isStatus() && upcomingPayment.getUpcomingPayments() != null
                    && !upcomingPayment.getUpcomingPayments().isEmpty()) {
                result.put("subscriptionUserCount", upcomingPayment.getUpcomingPayments().get(0).getQuantity());
            }
        } catch (Exception e) {
            log.warn("Failed to fetch subscription user count for partyId: {}", partyId);
        }

        result.put("status", true);

        return result;
    }

    private HospitalListDTO mapToHospitalListDTO(Object[] row) {
        if (row == null || row.length < 12) {
            return new HospitalListDTO();
        }

        return HospitalListDTO.builder()
                .partyId(AdminUtils.safeString(row, 0))
                .groupName(AdminUtils.safeString(row, 1))
                .firstName(AdminUtils.safeString(row, 2))
                .middleName(AdminUtils.safeString(row, 3))
                .lastName(AdminUtils.safeString(row, 4))
                .userLoginId(AdminUtils.safeString(row, 5))
                .mobileCountryCode(AdminUtils.safeString(row, 6))
                .createdStamp(AdminUtils.safeString(row, 7))
                .statusId(Optional.ofNullable(AdminUtils.safeString(row, 8))
						.map(AdminUtils::formatAccountStatusLabel).orElse(null))
                .subscriptionStatus(Optional.ofNullable(AdminUtils.safeString(row, 9))
						.map(AdminUtils::formatSubscriptionStatusLabel).orElse(null))
                .featureId(Optional.ofNullable(AdminUtils.safeString(row, 10))
						.map(AdminUtils::formatPlanDisplayLabel).orElse(null))
                .build();
    }
    
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getHospitalListForDownload(
            String search,
            String fromDate,
            String thruDate,
            String country,
            String hospitalPartyId,
            String accountStatus,
            String subscriptionStatus,
            String planStatus) {

        String dlSearchParam = AdminUtils.emptyToNull(search);
        dlSearchParam = (dlSearchParam != null) ? "%" + dlSearchParam.trim() + "%" : "%";

        List<Object[]> results = hospitalListRepository.downloadAllHospitals(
                dlSearchParam,
                AdminUtils.emptyToNull(fromDate),
                AdminUtils.emptyToNull(thruDate),
                AdminUtils.emptyToNull(country),
                AdminUtils.emptyToNull(hospitalPartyId),
                AdminUtils.emptyToNull(accountStatus),
                AdminUtils.emptyToNull(subscriptionStatus),
                AdminUtils.emptyToNull(planStatus));
        
        List<Map<String, Object>> downloadList = new ArrayList<>();
        
        for (Object[] row : results) {
            Map<String, Object> item = new HashMap<>();
            item.put("partyId", AdminUtils.safeString(row, 0));
            item.put("groupName", AdminUtils.safeString(row, 1));
            item.put("firstName", AdminUtils.safeString(row, 2));
            item.put("middleName", AdminUtils.safeString(row, 3));
            item.put("lastName", AdminUtils.safeString(row, 4));
            item.put("userLoginId", AdminUtils.safeString(row, 5));
            item.put("primaryPhone", AdminUtils.safeString(row, 6));
            item.put("country", AdminUtils.safeString(row, 7));
            item.put("mobileCountryCode", AdminUtils.safeString(row, 8));
            item.put("createdStamp", AdminUtils.safeString(row, 9));
            
            // Format status labels
            String statusId = AdminUtils.safeString(row, 10);
            item.put("status", Optional.ofNullable(statusId)
                    .map(AdminUtils::formatAccountStatusLabel).orElse("-"));
            item.put("statusId", statusId);
            
            String subscriptionStatus_value = AdminUtils.safeString(row, 11);
            item.put("subscriptionStatus", Optional.ofNullable(subscriptionStatus_value)
                    .map(AdminUtils::formatSubscriptionStatusLabel).orElse("-"));
            
            String featureId = AdminUtils.safeString(row, 12);
            item.put("plan", Optional.ofNullable(featureId)
                    .map(AdminUtils::formatPlanDisplayLabel).orElse("-"));
            item.put("featureId", featureId);
            
            // Get user counts for each hospital
            String partyId = AdminUtils.safeString(row, 0);
            if (partyId != null) {
                item.put("doctors", hospitalListRepository.countDoctors(partyId));
                item.put("hospitalUsers", hospitalListRepository.countHospitalUsers(partyId));
                item.put("patients", hospitalListRepository.countPatients(partyId));
                item.put("activeDoctors", hospitalListRepository.countActiveDoctors(partyId));
                item.put("activeUsers", hospitalListRepository.countActiveUsers(partyId));
            }
            
            downloadList.add(item);
        }
        
        return downloadList;
    }

    // Helper method to generate CSV content
    public String generateHospitalListCSV(List<Map<String, Object>> data) {
        StringBuilder csv = new StringBuilder();
        
        // Add headers
        csv.append("Party ID,Hospital Name,First Name,Last Name,Email,Phone,Country,Created Date,")
           .append("Account Status,Subscription Status,Plan,Doctors,Hospital Users,Patients,")
           .append("Active Doctors,Active Users\n");
        
        // Add data rows
        for (Map<String, Object> row : data) {
            csv.append(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                escapeCSV(row.get("partyId")),
                escapeCSV(row.get("groupName")),
                escapeCSV(row.get("firstName")),
                escapeCSV(row.get("lastName")),
                escapeCSV(row.get("userLoginId")),
                escapeCSV(row.get("primaryPhone")),
                escapeCSV(row.get("country")),
                escapeCSV(row.get("createdStamp")),
                escapeCSV(row.get("status")),
                escapeCSV(row.get("subscriptionStatus")),
                escapeCSV(row.get("plan")),
                row.get("doctors"),
                row.get("hospitalUsers"),
                row.get("patients"),
                row.get("activeDoctors"),
                row.get("activeUsers")
            ));
        }
        
        return csv.toString();
    }

    @Transactional
    public ResponseEntity<Object> updateHospitalAccountStatus(String partyId, String statusId, String reason) {
        // Validate partyId
        Optional<UserLogin> userLogin = userLoginRepository.findByPartyId(partyId);
        if (userLogin.isEmpty()) {
            throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
        }

        if (AppConstants.PARTY_CANCELLED.equals(statusId)) {
            // DEACTIVATE: bulk update related doctors/users (not PARTY_DISABLED)
            List<String> relatedPartyIds = hospitalListRepository.findRelatedPartyIdsForDeactivate(partyId);
            if (!relatedPartyIds.isEmpty()) {
                partyRepository.bulkUpdateStatusWithReason(relatedPartyIds, AppConstants.PARTY_CANCELLED, "Y", reason);
                userLoginRepository.bulkForceLogout(relatedPartyIds);
            }
            // Update hospital itself
            Optional<Party> hospitalParty = partyRepository.findById(partyId);
            hospitalParty.ifPresent(party -> {
                commonService.updatePartyStatus(partyId, AppConstants.PARTY_CANCELLED);
                party.setReactivatedUser("Y");
                party.setReasonForSuspended(reason);
                partyRepository.save(party);
            });
            UserLogin hospitalLogin = userLogin.get();
            hospitalLogin.setHasLoggedOut("Y");
            hospitalLogin.setForceLogoutAt(LocalDateTime.now());
            userLoginRepository.save(hospitalLogin);

        } else if ("PARTY_BLOCKED".equals(statusId)) {
            // BLOCK: bulk update related doctors/users
            List<String> relatedPartyIds = hospitalListRepository.findRelatedPartyIdsForDeactivate(partyId);
            if (!relatedPartyIds.isEmpty()) {
                partyRepository.bulkUpdateStatusWithReason(relatedPartyIds, "PARTY_BLOCKED", null, reason);
                userLoginRepository.bulkForceLogout(relatedPartyIds);
                userLoginRepository.bulkClearPassword(relatedPartyIds);
            }
            // Update hospital itself
            Optional<Party> hospitalParty = partyRepository.findById(partyId);
            hospitalParty.ifPresent(party -> {
                commonService.updatePartyStatus(partyId, "PARTY_BLOCKED");
                party.setReasonForSuspended(reason);
                partyRepository.save(party);
            });
            UserLogin hospitalLogin = userLogin.get();
            hospitalLogin.setCurrentPassword(null);
            hospitalLogin.setHasLoggedOut("Y");
            hospitalLogin.setForceLogoutAt(LocalDateTime.now());
            userLoginRepository.save(hospitalLogin);

            // Cancel Stripe subscription
            try {
                SubscriptionCancelRequest cancelRequest = new SubscriptionCancelRequest();
                cancelRequest.setPartyId(partyId);
                cancelRequest.setUserLoginId(hospitalLogin.getUserLoginId());
                cancelRequest.setStatus("PARTY_BLOCKED");
                Optional<Person> person = personRepository.findById(partyId);
                cancelRequest.setName(person.map(p -> p.getFirstName() + " " + p.getLastName()).orElse(""));
                cancelRequest.setExtraReason(reason);
                subscriptionService.cancelOrganizationSubscription(cancelRequest);
            } catch (Exception e) {
                log.warn("Failed to cancel subscription for blocked partyId: {}", partyId, e);
            }

        } else if (AppConstants.PARTY_ACTIVATED.equals(statusId)) {
            // ACTIVATE: bulk update cancelled/blocked related users
            List<String> relatedPartyIds = hospitalListRepository.findRelatedPartyIdsForActivate(partyId);
            if (!relatedPartyIds.isEmpty()) {
                partyRepository.bulkUpdateStatusWithReason(relatedPartyIds, AppConstants.PARTY_PENDING, "Y", "");
                userLoginRepository.bulkClearPassword(relatedPartyIds);
            }
            // Update hospital itself
            commonService.updatePartyStatus(partyId, AppConstants.PARTY_PENDING);
            Optional<Party> hospitalParty = partyRepository.findById(partyId);
            hospitalParty.ifPresent(party -> {
                party.setReactivatedUser("Y");
                party.setReasonForSuspended("");
                partyRepository.save(party);
            });
            UserLogin hospitalLogin = userLogin.get();
            hospitalLogin.setCurrentPassword(null);
            userLoginRepository.save(hospitalLogin);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("partyId", partyId);
        result.put("statusId", statusId);
        return ResponseDTO.gsonResponse(ResponseDTO.success(result, ResponseMessage.UPDATE_SUCCESS));
    }

    @Transactional
    public ResponseEntity<Object> sendPasswordResetEmail(String partyId) {
        // Validate user
        Optional<UserLogin> userLogin = userLoginRepository.findByPartyId(partyId);
        if (userLogin.isEmpty()) {
            throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
        }

        UserLogin login = userLogin.get();

        int random4Digit = ThreadLocalRandom.current().nextInt(1000, 10000);
        login.setCurrentPassword(null);
        login.setPasswordSetted("false");
        login.setExternalAuthId(String.valueOf(random4Digit));
        userLoginRepository.save(login);

        // Force logout the user so the reset password page is accessible
        login.setHasLoggedOut("Y");
        login.setForceLogoutAt(LocalDateTime.now());
        userLoginRepository.save(login);

        // Send forgot password email
        Optional<Person> person = personRepository.findById(partyId);
        if (person.isPresent()) {
            MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
            mailDetailsDTO.setPartyIdFrom(partyId);
            mailDetailsDTO.setPartyIdTo(partyId);
            mailDetailsDTO.setDoctorName(person.get().getFirstName() + " " + person.get().getLastName());
            mailDetailsDTO.setToEmail(login.getUserLoginId());
            generateTemplateService.sendForgotPasswordMailAsync(mailDetailsDTO, random4Digit);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("partyId", partyId);
        result.put("email", login.getUserLoginId());
        return ResponseDTO.gsonResponse(ResponseDTO.success(result, ResponseMessage.UPDATE_SUCCESS));
    }

    @Transactional
    public ResponseEntity<Object> sendActivationLinkEmail(String partyId) {
        // Validate user
        Optional<UserLogin> userLogin = userLoginRepository.findByPartyId(partyId);
        if (userLogin.isEmpty()) {
            throw new GlobalException(ResponseMessage.USER_NOT_FOUND);
        }

        UserLogin login = userLogin.get();

        // Clear password so user must set it via activation link
        login.setCurrentPassword(null);
        login.setPasswordSetted("false");
        userLoginRepository.save(login);

        // Send activation email
        Optional<Person> person = personRepository.findById(partyId);
        if (person.isPresent()) {
            String applicationId = commonService.getNextSequenceValue("feedbackId");
            MailDetailsDTO mailDetailsDTO = new MailDetailsDTO();
            mailDetailsDTO.setApplicationId(applicationId);
            mailDetailsDTO.setPartyIdFrom(partyId);
            mailDetailsDTO.setPartyIdTo(partyId);
            mailDetailsDTO.setDoctorName(person.get().getFirstName() + " " + person.get().getLastName());
            mailDetailsDTO.setToEmail(login.getUserLoginId());
            generateTemplateService.sendCreateHospitalMailAsync(mailDetailsDTO);
        }

        // Update status to pending
        commonService.updatePartyStatus(partyId, AppConstants.PARTY_PENDING);

        Map<String, Object> result = new HashMap<>();
        result.put("partyId", partyId);
        result.put("email", login.getUserLoginId());
        return ResponseDTO.gsonResponse(ResponseDTO.success(result, ResponseMessage.UPDATE_SUCCESS));
    }

    private String escapeCSV(Object value) {
        if (value == null) return "";
        String str = value.toString();
        // Escape commas and quotes
        if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
            str = str.replace("\"", "\"\"");
            return "\"" + str + "\"";
        }
        return str;
    }
}