package com.iprody.crm.product_service.repository;

import com.iprody.crm.product_service.entity.DiscountProduct;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Product repository.
 */
public interface DiscountProductRepository extends ReactiveCrudRepository<DiscountProduct, Void> {
    /**
     * Find by product guid
     */
    @Query("SELECT * FROM discount_product " +
            "WHERE product_guid = :productGuid")
    Flux<DiscountProduct> findByProductGuid(UUID productGuid);

    /**
     * Find by product and discount guid
     */
    @Query("SELECT * FROM discount_product " +
            "WHERE discount_guid = :discountGuid")
    Mono<DiscountProduct> findByProductGuidAndDiscountGuid(UUID productGuid, UUID discountGuid);

    /**
     * Change discount active status for product by product guid and discount guid
     */
    @Modifying
    @Query("UPDATE discount_product SET active = :active, updated_at = :updatedAt " +
            "WHERE product_guid = :productGuid AND discount_guid = :discountGuid")
    Mono<Integer> updateActiveByProductGuidAndDiscountGuid(UUID productGuid, UUID discountGuid, boolean active, LocalDateTime updatedAt);

    /**
     * Change all discount active status for product by product guid
     */
    @Modifying
    @Query("UPDATE discount_product SET active = :active, updated_at = :updatedAt " +
            "WHERE product_guid = :productGuid")
    Mono<Integer> updateActiveByProductGuid(UUID productGuid, boolean active, LocalDateTime updatedAt);

    /**
     * Update active status by discount guid
     */
    @Modifying
    @Query("""
                UPDATE discount_product
                SET active = :active, updated_at = :updatedAt
                WHERE discount_guid = :discountGuid
            """)
    Mono<Integer> updateActiveByDiscountGuid(UUID discountGuid, boolean active, LocalDateTime updatedAt);
}
