package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStorageDTO {
    private String organizationName;
    private String plan;
    private String partyId;
    private Long activeUserCount;
    private BigDecimal usedInGb;
    private Long totalRows;
    
    // For calculated fields
    private String totalStorage;
    private String remainingStorage;
    private Integer storageLimit;
}