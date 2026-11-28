package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Timestamp;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackDTO {
    private String ratingId;
    private String partyIdFrom;
    private String partyId;
    private String groupName;
    private String firstName;
    private String lastName;
    private String dataFrom;
    private String userLoginId;
    private String mobileCountryCode;
    private String userRating;
    private Timestamp createdStamp;
    private Timestamp lastUpdatedStamp;
    private String country;
    private Object deactivateUser;
    private Map<String, Object> details;
    private String source;
}