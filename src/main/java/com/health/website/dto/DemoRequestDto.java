package com.health.website.dto;

import lombok.Data;

@Data
public class DemoRequestDto {
    private String name;
    private String email;
    private String organization;
    private String role;
    private String country;
    private String phone;
    private String reason;
}
