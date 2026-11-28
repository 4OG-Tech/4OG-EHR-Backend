package com.health.util;

import com.health.auth.dto.UserCacheData;
import com.health.auth.service.UserContextHolder;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;

public class CurrentUserUtils {

    private CurrentUserUtils() {
        // Prevent instantiation
    }

    /**
     * Get the currently authenticated user's cache data.
     *
     * @return UserCacheData of the current user
     * @throws GlobalException if no user is present in context
     */
    public static UserCacheData getCurrentUser() {
        UserCacheData user = UserContextHolder.getUser();
        if (Utils.isEmpty(user)) {
            throw new GlobalException(ResponseMessage.JWT, "No user context available. User might not be authenticated.");
        }
        return user;
    }

    public static String getPartyId() {
        return getCurrentUser().getPartyId();
    }

    public static String getUserLoginId() {
        return getCurrentUser().getUserLoginId();
    }

    public static String getRole() {
        return getCurrentUser().getRole();
    }

    public static String getPlan() {
        return getCurrentUser().getPlan();
    }
    
    public static String getAdjustedRole() {
        return getCurrentUser().getAdjustedRole();
    }

    public static String getParentId() {
        return getCurrentUser().getParentId();
    }

    public static String getGrandParentId() {
        return getCurrentUser().getGrandParentId();
    }

    public static String getDateFormat() {
    	return Utils.isEmpty(getCurrentUser().getDateFormat())? AppConstants.DATE_FORMAT : getCurrentUser().getDateFormat();
    }

    public static String getAccountStatus() {
        return getCurrentUser().getAccountStatus();
    }

    public static String getSubscriptionStatus() {
        return getCurrentUser().getSubscriptionStatus();
    }

    public static String getFullName() {
        UserCacheData user = getCurrentUser();
        return user.getFirstName() + " " + user.getLastName();
    }
    
    public static String getUserVisitId() {
        return getCurrentUser().getUserVisitId();
    }
    
    public static String getTimeZone() {
        return getCurrentUser().getTimeZone();
    }
    
    public static String getIp() {
        return getCurrentUser().getIp();
    }
    
    public static String getGeoLocation() {
        return getCurrentUser().getGeoLocation();
    }
}