package com.FinServe.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAccountDto {
    private Long id;
    private Long customerId;
    private Long productId;
    private String productName;
    private String productTypeCode;
    private String productTypeName;
    private String syntheticAccountRef;
    private String status;
    private BigDecimal principalOrLimit;
    private BigDecimal outstandingOrBalance;
}
