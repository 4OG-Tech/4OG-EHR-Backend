package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RcmEnrollmentGetDto {

    private String enrollmentId;
    private String firstName;
    private String lastName;
    private String userLoginId;
    private String statusId;
    
}
