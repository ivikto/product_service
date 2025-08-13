package com.iprody.crm.product_service.dto;

import com.iprody.crm.product_service.model.CurrencyCode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ProductCreateDto.
 */
@Data
@Builder
public class ProductCreateDto {
    @NotBlank
    private String summary;
    @NotBlank
    private String description;
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal price;
    @NotNull
    private CurrencyCode currency;
    @Min(1)
    private Short duration;
    private boolean active;
}
