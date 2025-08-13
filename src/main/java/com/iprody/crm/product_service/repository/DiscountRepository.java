package com.iprody.crm.product_service.repository;

import com.iprody.crm.product_service.entity.Discount;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

import java.util.UUID;
/**
 * Discount repository.
 */
public interface DiscountRepository extends R2dbcRepository<Discount, UUID> {

}
