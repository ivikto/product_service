package com.iprody.crm.product_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;


import java.util.UUID;

@Builder
public record DiscountActiveChangeForProductDto(
        @NotNull(message = "productGuid не может быть пустым")
        UUID productGuid,
        @NotNull(message = "discountGuid не может быть пустым")
        UUID discountGuid,
        @NotNull(message = "Поле active обязательно")
        Boolean active
) {
}
