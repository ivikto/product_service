package com.iprody.crm.product_service.entity;

import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Discount Entity.
 */

@SuperBuilder
@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table("Discount")
public class Discount extends BaseEntity {
    private String summary;
    private short value;
    @Column("from_date")
    private LocalDateTime from;
    @Column("until_date")
    private LocalDateTime until;

    @Transient
    private List<UUID> productIds;
}
