package com.health.users.dto;

import lombok.Data;
import java.util.Date;

/**
 * Data Transfer Object (DTO) for the UserLogin entity.
 * Used to transfer data between layers without exposing the entity.
 */
@Data
public class UserLoginDTO {
    private String userLoginId;
    private String currentPassword;
    private Date lastUpdatedStamp;
    private Date lastUpdatedTxStamp;
    private Date createdStamp;
    private Date createdTxStamp;
    private String partyId;
    private String primaryPhone;
    private String mobileCountryCode;
    private String countryCode;
    private String mobileNumber;
    private String tmpPrimaryPhone;
    private String passwordExpiredTime;
    private String passwordSetted;
    private String countryByIp;
}