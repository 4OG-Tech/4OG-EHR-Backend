package com.health.settings.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListBedDTO {
    private String bedId;
    private String bedNo;
    private String bedStatus;
    private String admissionDate;
    private String occupiedByName;
    private String occupiedById;
}
