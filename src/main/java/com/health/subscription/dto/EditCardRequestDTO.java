package com.health.subscription.dto;

import lombok.Data;

@Data
public class EditCardRequestDTO {
    private String partyId;
    private String tokenId;
    private boolean planChange;
}

