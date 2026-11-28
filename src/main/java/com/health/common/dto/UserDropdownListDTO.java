package com.health.common.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user and patient search results.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDropdownListDTO {
    private String partyId;
    private String roleTypeId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String userLoginId;
    private String primaryPhone;
    private String mobileCountryCode;
    private String mobileNumber;
    private String countryCode;
    private String personalTitle;

    // Remove the specialtyNames field or make it optional if it should not come from the query
    private List<String> specialtyNames = new ArrayList<>();

  
}
