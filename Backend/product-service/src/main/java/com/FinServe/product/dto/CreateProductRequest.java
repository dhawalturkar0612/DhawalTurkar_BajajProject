package com.FinServe.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateProductRequest {
    @NotNull(message = "Product type ID is required")
    private Long productTypeId;

    @NotBlank(message = "Product name is required")
    private String productName;

    private String description;
}
