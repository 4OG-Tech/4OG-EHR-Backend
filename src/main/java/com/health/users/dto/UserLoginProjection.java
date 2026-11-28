package com.health.users.dto;

import java.util.Date;

public interface UserLoginProjection {
    String getUserLoginId();
    String getCurrentPassword();
    String getPartyId();
    String getPrimaryPhone();
    String getMobileCountryCode();
    String getCountryCode();
    String getMobileNumber();
    String getTmpPrimaryPhone();
    Date getPasswordExpiredTime();
    String getCountryByIp();
}
