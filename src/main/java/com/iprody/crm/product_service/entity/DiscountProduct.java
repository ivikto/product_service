package com.iprody.crm.product_service.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Table("discount_product")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiscountProduct {
    @Column("product_guid")
    private UUID productGuid;
    @Column("discount_guid")
    private UUID discountGuid;
    @Column("created_at")
    private LocalDateTime createdAt;
    @Column("updated_at")
    private LocalDateTime updatedAt;
    @Column("active")
    private boolean active;
}
