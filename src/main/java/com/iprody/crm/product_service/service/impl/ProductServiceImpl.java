package com.iprody.crm.product_service.service.impl;

import com.iprody.crm.product_service.dto.ProductCreateDto;
import com.iprody.crm.product_service.dto.ProductDto;
import com.iprody.crm.product_service.dto.ProductUpdateDto;
import com.iprody.crm.product_service.entity.Product;
import com.iprody.crm.product_service.exception.BadRequestException;
import com.iprody.crm.product_service.exception.ProductCreateException;
import com.iprody.crm.product_service.exception.ProductNotFoundException;
import com.iprody.crm.product_service.exception.ProductUpdateException;
import com.iprody.crm.product_service.mapper.ProductMapper;
import com.iprody.crm.product_service.repository.ProductRepository;
import com.iprody.crm.product_service.service.ProductService;
import com.iprody.crm.product_service.util.ProductFieldsUpdate;
import com.iprody.crm.product_service.util.ProductQueryBuilder;
import com.iprody.crm.product_service.util.ProductSorter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Query;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Product service interface implementation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final DiscountServiceImpl discountService;
    private final ProductMapper productMapper;
    private final ProductFieldsUpdate productFieldsUpdate;

    private static final String NOT_FOUND = "Product not found";

    /**
     * Create Product
     */
    @Override
    public Mono<ProductDto> createProduct(ProductCreateDto dto) {
        return productRepository.save(productMapper.productCreateDtoToProduct(dto))
                .onErrorMap(ex -> {
                    log.error("Ошибка при создании Product в createProduct", ex);
                    return new ProductCreateException("Ошибка при создании product");
                })
                .flatMap(saved -> productRepository.findById(saved.getGuid()))
                .map(productMapper::productToProductDto);
    }

    /**
     * Update Product. Update Product fields: price, currency, active, updatedAt
     */
    @Override
    public Mono<ProductDto> updateProduct(UUID guid, ProductUpdateDto dto) {

        return productRepository.findById(guid)
                .onErrorMap(ex -> {
                    log.error("Ошибка при обновлении Product в updateProduct", ex);
                    return new ProductNotFoundException(NOT_FOUND);
                })
                .map(product -> productFieldsUpdate.updateFields(dto, product))
                .flatMap(productRepository::save)
                .onErrorMap(ex -> new ProductUpdateException("Ошибка при обновлении product"))
                .map(productMapper::productToProductDto);
    }

    /**
     * Find Product by GUID
     */
    @Override
    public Mono<ProductDto> findProductByGuid(UUID guid) {
        if (guid == null) {
            log.error("Ошибка, передан пустой guid в findProductByGuid");
            return Mono.error(new BadRequestException("guid не может быть null"));
        }

        return productRepository.findById(guid)
                .onErrorMap(ex -> {
                    log.error("Ошибка при поиске Product в findProductByGuid", ex);
                    return new IllegalArgumentException("Не корректный guid");
                } )
                .switchIfEmpty(Mono.error(new ProductNotFoundException(NOT_FOUND)))
                .map(productMapper::productToProductDto)
                .flatMap(this::setProductDiscount);
    }

    /**
     * Get all Products by Active status
     */
    @Override
    public Flux<ProductDto> getAllProducts(Pageable pageable, String name, Boolean active) {
        Query query = ProductQueryBuilder.buildProductQuery(name, active, pageable);

        Flux<ProductDto> products = r2dbcEntityTemplate.select(query, Product.class)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(NOT_FOUND)))
                .onErrorMap(ex -> {
                    log.error("Ошибка при поиске Product в getAllProducts");
                    return new ProductNotFoundException("Ошибка при поиске Product");
                })
                .map(productMapper::productToProductDto)
                .flatMap(this::setProductDiscount);

        if (pageable.getSort().stream().anyMatch(order -> order.getProperty().toLowerCase().startsWith("discount"))) {
            return ProductSorter.sortProductsByDiscount(products, pageable.getSort());
        }
        return products;
    }

    /**
     * Set discount for Product
     */
    @Override
    public Mono<ProductDto> setProductDiscount(ProductDto productDto) {
        if (productDto.getGuid() == null) {
            log.error("Ошибка, передан пустой guid в setProductDiscount");
            return Mono.error(new BadRequestException("Guid не может быть null"));
        }
        return discountService.findDiscountsByProductGuid(productDto.getGuid())
                .collectList()
                .doOnNext(productDto::setDiscountList)
                .thenReturn(productDto);
    }
}
