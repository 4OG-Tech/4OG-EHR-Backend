package com.health.billing.dto;

import lombok.Data;

@Data
public class ProductDiscountDTO {
    private String description;
    private String fixedAmount;
    private String discount;
}