package com.iprody.crm.product_service.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DiscountProductDto.
 */
@Builder
public record DiscountProductDto(

        UUID productGuid,
        UUID discountGuid,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        boolean active
) {
}
