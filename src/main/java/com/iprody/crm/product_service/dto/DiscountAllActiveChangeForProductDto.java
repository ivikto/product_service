package com.iprody.crm.product_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record DiscountAllActiveChangeForProductDto (
        @NotNull(message = "productGuid не может быть пустым")
        UUID productGuid,
        @NotNull(message = "Поле active обязательно")
        Boolean active
){

}
