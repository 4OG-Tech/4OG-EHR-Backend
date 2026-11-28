package com.health.auth.dto;

import lombok.Data;
import java.io.Serializable;

@SuppressWarnings("serial")
@Data
public class UserCacheData implements Serializable {
    private String userLoginId;
    private String partyId;
    private String parentId;
    private String grandParentId;
    private String firstName;
    private String lastName;
    private String role;
    private String adjustedRole;
    private String plan;
    private String accountStatus;
    private String subscriptionStatus;
    private String dateFormat;
    private String userVisitId;
    private String timeZone;
    private String ip;
    private String geoLocation;
}
