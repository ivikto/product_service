package com.iprody.crm.product_service.service;

import com.iprody.crm.product_service.dto.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;


public interface DiscountService {

    /**
     * Find discount by product guid for ProductDto
     */
    Flux<DiscountDto> findDiscountsByProductGuid(UUID guid);
    /**
     * Find all discount guid by product guid
     */
    Flux<DiscountProductDto> findAllDiscountsGuidForProduct(UUID guid);
    /**
     * Create new discount
     */
    Mono<DiscountDto> createDiscount(DiscountCreateDto dto);
    /**
     * Apply some discount for multiple products
     */
    Mono<Void> applyDiscountToProducts(DiscountApplyDto dto);
    /**
     * Change active status for discount
     */
    Mono<DiscountDto> bulkActiveChangeDiscount(DiscountActiveChangeDto dto);

    /**
     * Change active status for one discount for one product
     */
    Mono<DiscountProductDto> activeChangeDiscountForProduct(DiscountActiveChangeForProductDto dto);

    /**
     * Change active status for one discount for one product
     */
    Flux<DiscountProductDto> activeChangeAllDiscountForProduct(DiscountAllActiveChangeForProductDto dto);

}
