package com.iprody.crm.product_service.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record DiscountApplyDto(
        @NotEmpty(message = "productGuidList не может быть пустым")
        List<UUID> productGuidList,
        @NotNull(message = "discountGuid не может быть пустым")
        UUID discountGuid
) {
        @Override
        public List<UUID> productGuidList() {
                return productGuidList;
        }
}
