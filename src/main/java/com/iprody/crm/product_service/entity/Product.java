package com.iprody.crm.product_service.entity;

import com.iprody.crm.product_service.model.CurrencyCode;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

/**
 * Product Entity.
 */
@SuperBuilder
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table("Product")
public class Product extends BaseEntity {
    private String summary;
    private String description;
    private BigDecimal price;
    private CurrencyCode currency;
    private short duration;
}
