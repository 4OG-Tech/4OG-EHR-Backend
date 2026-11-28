package com.health.subscription.dto;

import lombok.Data;

@Data
public class EditCardResponseDTO {
    private boolean status;
    private String errmsg;
    private Object data;
}
