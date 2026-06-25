package com.refurb.ecommerce.product.dto;

import com.refurb.ecommerce.product.domain.ConditionGrade;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

public final class ProductDtos {
    private ProductDtos() {}

    public record UpsertProductRequest(
            @NotBlank String brand,
            @NotBlank String model,
            @NotBlank String title,
            String description,
            @NotNull ConditionGrade conditionGrade,
            @NotNull @DecimalMin("1.00") BigDecimal price,
            @Min(0) int stockQuantity,
            @Min(0) int warrantyMonths,
            Map<String, String> specs) {}
}

