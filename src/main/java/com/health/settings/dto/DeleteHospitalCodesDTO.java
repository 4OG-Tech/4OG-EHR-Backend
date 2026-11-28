package com.health.settings.dto;

import java.util.List;
import lombok.Data;

@Data
public class DeleteHospitalCodesDTO {
    private String type;
    private List<String> ids;
}