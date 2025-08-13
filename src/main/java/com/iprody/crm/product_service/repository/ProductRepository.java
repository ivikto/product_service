package com.iprody.crm.product_service.repository;

import com.iprody.crm.product_service.entity.Product;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

import java.util.UUID;

/**
 * Product repository.
 */
public interface ProductRepository extends R2dbcRepository<Product, UUID> { }
