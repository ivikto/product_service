package com.iprody.crm.product_service.dto;

import com.iprody.crm.product_service.model.CurrencyCode;
import com.iprody.crm.product_service.util.OneFieldNotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;

@OneFieldNotNull
@Builder
public record ProductUpdateDto(
        @Positive(message = "Price должен быть положительным")
        BigDecimal price,
        CurrencyCode currency,
        Boolean active
) {
}
