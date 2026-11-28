package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HospitalUserCountDTO {
    private Long doctor;
    private Long hospitalUser;
    private Long patient;
    private Long activeDoctor;
    private Long deactivatedDoctor;
    private Long activeUser;
    private Long deactivatedUser;
}