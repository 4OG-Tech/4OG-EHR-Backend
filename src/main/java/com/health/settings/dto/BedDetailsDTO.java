package com.health.settings.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for bed details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BedDetailsDTO {
    private String bedId;
    private String bedNo;
}
