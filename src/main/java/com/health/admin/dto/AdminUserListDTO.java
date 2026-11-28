package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserListDTO {
    private String partyId;
    private String name;
    private String email;
    private String country;
    private String createdOn;
    private String statusId;
}
