package com.health.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDiscountRequestDTO {
	private String productId;
    private String description;
    private BigDecimal fixedAmount;
    private String discount;
}
