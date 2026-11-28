package com.health.admin.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.dto.FeedbackDTO;
import com.health.admin.dto.FeedbackInfoDTO;
import com.health.admin.repository.FeedbackRepository;
import com.health.admin.util.AdminUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminFeedbackService {

    private final FeedbackRepository feedbackRepository;
    
    @Transactional(readOnly = true)
    public Map<String, Object> getFeedbacks(
            String feedbackType,
            String hospitalPartyId,
            String userType,
            String userRating,
            String country,
            Integer pageNo,
            Integer showRows) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Set default values
            if (pageNo == null || pageNo < 1) {
                pageNo = 1;
            }
            if (showRows == null || showRows <= 0) {
                showRows = 100;
            }
            
            int springPageNo = pageNo - 1;
            Pageable pageable = PageRequest.of(springPageNo, showRows);
            
            List<FeedbackDTO> feedbackList = new ArrayList<>();
            int totalRows = 0;

            if ("exitCommend".equals(feedbackType)) {
                // Fetch from USER_RATINGS (old deactivation feedback)
                Pageable largePage = PageRequest.of(0, Integer.MAX_VALUE);
                Page<Object[]> ratingsPage = feedbackRepository.findAllFeedbacks(
                        "exitCommend",
                        AdminUtils.emptyToNull(hospitalPartyId),
                        null, null,
                        AdminUtils.emptyToNull(country),
                        largePage);

                for (Object[] row : ratingsPage.getContent()) {
                    FeedbackDTO dto = mapToFeedbackDTO(row);
                    dto.setSource("USER_RATINGS");
                    feedbackList.add(dto);
                }

                // Fetch from CANCELLED_USER (new cancellations)
                Page<Object[]> cancelledPage = feedbackRepository.findAllCancelledUsers(
                        AdminUtils.emptyToNull(hospitalPartyId),
                        AdminUtils.emptyToNull(country),
                        largePage);

                for (Object[] row : cancelledPage.getContent()) {
                    FeedbackDTO dto = mapToCancelledUserDTO(row);
                    feedbackList.add(dto);
                }

                // Sort by lastUpdatedStamp DESC
                feedbackList.sort((a, b) -> {
                    if (a.getLastUpdatedStamp() == null && b.getLastUpdatedStamp() == null) return 0;
                    if (a.getLastUpdatedStamp() == null) return 1;
                    if (b.getLastUpdatedStamp() == null) return -1;
                    return b.getLastUpdatedStamp().compareTo(a.getLastUpdatedStamp());
                });

                totalRows = feedbackList.size();

                // Manual pagination
                int fromIndex = Math.min(springPageNo * showRows, totalRows);
                int toIndex = Math.min(fromIndex + showRows, totalRows);
                feedbackList = feedbackList.subList(fromIndex, toIndex);

            } else {
                // Ratings only from USER_RATINGS
                Page<Object[]> feedbackPage = feedbackRepository.findAllFeedbacks(
                        AdminUtils.emptyToNull(feedbackType),
                        AdminUtils.emptyToNull(hospitalPartyId),
                        AdminUtils.emptyToNull(userType),
                        AdminUtils.emptyToNull(userRating),
                        AdminUtils.emptyToNull(country),
                        pageable);

                for (Object[] row : feedbackPage.getContent()) {
                    FeedbackDTO dto = mapToFeedbackDTO(row);
                    dto.setSource("USER_RATINGS");
                    feedbackList.add(dto);
                }

                totalRows = (int) feedbackPage.getTotalElements();
            }

            // Enrich all DTOs with country name, deactivate user info, and details
            for (FeedbackDTO dto : feedbackList) {
                if (dto.getMobileCountryCode() != null && !dto.getMobileCountryCode().isEmpty()) {
                    String countryName = feedbackRepository.getCountryName(dto.getMobileCountryCode());
                    dto.setCountry(countryName != null ? countryName : "-");
                } else {
                    dto.setCountry("-");
                }

                List<Object[]> deactivateUser = feedbackRepository.findDeactivateUser(dto.getPartyId());
                dto.setDeactivateUser(deactivateUser);

                Map<String, Object> details = new HashMap<>();
                details.put("RATING_ID", dto.getRatingId());
                details.put("PARTY_ID_FROM", dto.getPartyIdFrom());
                details.put("PARTY_ID", dto.getPartyId());
                details.put("GROUP_NAME", dto.getGroupName());
                details.put("FIRST_NAME", dto.getFirstName());
                details.put("LAST_NAME", dto.getLastName());
                details.put("DATA_FROM", dto.getDataFrom());
                details.put("USER_LOGIN_ID", dto.getUserLoginId());
                details.put("MOBILE_COUNTRY_CODE", dto.getMobileCountryCode());
                details.put("USER_RATING", dto.getUserRating());
                details.put("CREATED_STAMP", dto.getCreatedStamp());
                details.put("LAST_UPDATED_STAMP", dto.getLastUpdatedStamp());
                details.put("SOURCE", dto.getSource());
                dto.setDetails(details);
            }

            int startRowNo = springPageNo * showRows;
            int endRowNo = Math.min(totalRows, startRowNo + showRows);
            int totalPages = (int) Math.ceil((double) totalRows / showRows);
            
            result.put("rows", feedbackList);
            result.put("pageNo", pageNo);
            result.put("totalPages", totalPages);
            result.put("startRowNo", endRowNo == 0 ? startRowNo : startRowNo + 1);
            result.put("endRowNo", endRowNo);
            result.put("totalRows", totalRows);
            result.put("status", true);
            
        } catch (Exception e) {
            log.error("Error in getFeedbacks", e);
            result.put("status", false);
            result.put("errmsg", e.toString());
        }
        
        return result;
    }
    
    @Transactional(readOnly = true)
    public FeedbackInfoDTO getFeedbackInfo(String ratingId, String source) {
        FeedbackInfoDTO dto = new FeedbackInfoDTO();
        List<Map<String, Object>> feedBackList = new ArrayList<>();

        if ("CANCELLED_USER".equals(source)) {
            // Fetch from CANCELLED_USER table
            List<Object[]> cancelledInfo = feedbackRepository.findCancelledUserInfo(ratingId);
            for (Object[] row : cancelledInfo) {
                Map<String, Object> map = new HashMap<>();
                // Build USER_LIKED string from individual reason columns (with (NOT) prefix for dislikes)
                StringBuilder dislikes = new StringBuilder();
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 5))) dislikes.append("(NOT) Expensive,");
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 6))) dislikes.append("(NOT) Product didn't meet expectations,");
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 7))) dislikes.append("(NOT) Lack of new features,");
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 8))) dislikes.append("(NOT) Slow performance,");
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 9))) dislikes.append("(NOT) Poor user interface,");
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 10))) dislikes.append("(NOT) Security concerns,");
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 11))) dislikes.append("(NOT) Lack of support,");
                if ("TRUE".equalsIgnoreCase(AdminUtils.safeString(row, 12))) dislikes.append("(NOT) Expansive reports,");
                // Remove trailing comma
                String userLiked = dislikes.length() > 0 ? dislikes.substring(0, dislikes.length() - 1) : "";
                map.put("USER_LIKED", userLiked);
                map.put("USER_FEEDBACK", AdminUtils.safeString(row, 13)); // EXTRA_REASON
                map.put("DATA_FROM", "Deactivation feedback");
                feedBackList.add(map);
            }
        } else {
            // Fetch from USER_RATINGS table (original logic)
            List<Object[]> feedbackInfo = feedbackRepository.findFeedbackInfo(ratingId);
            for (Object[] row : feedbackInfo) {
                Map<String, Object> map = new HashMap<>();
                map.put("USER_LIKED", row[0]);
                map.put("USER_FEEDBACK", row[1]);
                map.put("DATA_FROM", row[2]);
                feedBackList.add(map);
            }
        }

        dto.setFeedBack(feedBackList);
        return dto;
    }
    
    private FeedbackDTO mapToCancelledUserDTO(Object[] row) {
        if (row == null || row.length < 8) {
            return new FeedbackDTO();
        }

        return FeedbackDTO.builder()
                .ratingId(AdminUtils.safeString(row, 0))       // CANCELLATION_ID
                .partyId(AdminUtils.safeString(row, 1))        // PARTY_ID
                .groupName(AdminUtils.safeString(row, 2))      // ORG_NAME
                .firstName(AdminUtils.safeString(row, 3))      // NAME
                .lastName("")
                .dataFrom("Deactivation feedback")
                .userLoginId(AdminUtils.safeString(row, 4))    // USER_LOGIN_ID
                .mobileCountryCode(AdminUtils.safeString(row, 5)) // MOBILE_COUNTRY_CODE
                .userRating("0")
                .createdStamp(AdminUtils.safeTimestamp(row, 6))  // CREATED_STAMP
                .lastUpdatedStamp(AdminUtils.safeTimestamp(row, 7)) // CANCELED_TIMESTAMP
                .source("CANCELLED_USER")
                .build();
    }

    private FeedbackDTO mapToFeedbackDTO(Object[] row) {
        if (row == null || row.length < 13) {
            return new FeedbackDTO();
        }
        
        return FeedbackDTO.builder()
                .ratingId(AdminUtils.safeString(row, 1))      // RATING_ID
                .partyIdFrom(AdminUtils.safeString(row, 2))   // PARTY_ID_FROM
                .partyId(AdminUtils.safeString(row, 3))       // PARTY_ID
                .groupName(AdminUtils.safeString(row, 4))     // GROUP_NAME
                .firstName(AdminUtils.safeString(row, 5))     // FIRST_NAME
                .lastName(AdminUtils.safeString(row, 6))      // LAST_NAME
                .dataFrom(AdminUtils.safeString(row, 7))      // DATA_FROM
                .userLoginId(AdminUtils.safeString(row, 8))   // USER_LOGIN_ID
                .mobileCountryCode(AdminUtils.safeString(row, 9)) // MOBILE_COUNTRY_CODE
                .userRating(AdminUtils.safeString(row, 10))   // USER_RATING
                .createdStamp(AdminUtils.safeTimestamp(row, 11)) // CREATED_STAMP
                .lastUpdatedStamp(AdminUtils.safeTimestamp(row, 12)) // LAST_UPDATED_STAMP
                .build();
    }

    @Transactional(readOnly = true)
    public List<Map<String, String>> searchFeedbackUsers(String search) {
        List<Map<String, String>> result = new ArrayList<>();
        String searchTerm = (search == null || search.trim().isEmpty()) ? "" : search.trim();
        List<Object[]> rows = feedbackRepository.searchFeedbackUsers(searchTerm);
        for (Object[] row : rows) {
            Map<String, String> item = new HashMap<>();
            item.put("value", row[0] != null ? row[0].toString() : "");
            item.put("label", row[1] != null ? row[1].toString() : "");
            result.add(item);
        }
        return result;
    }
}