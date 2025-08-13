package com.iprody.crm.product_service.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * Base Entity for Product and Discount.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BaseEntity {
    @Id
    private UUID guid;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
