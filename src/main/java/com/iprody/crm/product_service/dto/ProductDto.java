package com.iprody.crm.product_service.dto;


import com.iprody.crm.product_service.model.CurrencyCode;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * ProductDto.
 */
@Data
@Builder
public class ProductDto {
    private UUID guid;
    private String summary;
    private String description;
    private BigDecimal price;
    private CurrencyCode currency;
    private short duration;
    private boolean active = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<DiscountDto> discountList;
}
