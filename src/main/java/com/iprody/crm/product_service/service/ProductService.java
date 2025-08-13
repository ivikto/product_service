package com.iprody.crm.product_service.service;

import com.iprody.crm.product_service.dto.ProductCreateDto;
import com.iprody.crm.product_service.dto.ProductDto;
import com.iprody.crm.product_service.dto.ProductUpdateDto;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Product service interface.
 */
public interface ProductService {

    /**
     * Create Product.
     */
    Mono<ProductDto> createProduct(ProductCreateDto productDto);
    /**
     * Find product by id.
     */
    Mono<ProductDto> findProductByGuid(UUID guid);
    /**
     * Get all products.
     */
    Flux<ProductDto> getAllProducts(Pageable pageable, String name, Boolean active);
    /**
     * Set product discount function.
     */
    Mono<ProductDto> setProductDiscount(ProductDto productDto);
    /**
     * Update Product.
     */
    Mono<ProductDto> updateProduct(UUID guid, ProductUpdateDto dto);
}
