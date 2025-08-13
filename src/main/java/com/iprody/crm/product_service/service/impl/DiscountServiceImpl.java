package com.iprody.crm.product_service.service.impl;

import com.iprody.crm.product_service.dto.*;
import com.iprody.crm.product_service.entity.DiscountProduct;
import com.iprody.crm.product_service.exception.*;
import com.iprody.crm.product_service.mapper.DiscountMapper;
import com.iprody.crm.product_service.mapper.DiscountProductMapper;
import com.iprody.crm.product_service.repository.DiscountProductRepository;
import com.iprody.crm.product_service.repository.DiscountRepository;
import com.iprody.crm.product_service.service.DiscountService;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscountServiceImpl implements DiscountService {

    private final DiscountRepository discountRepository;
    private final DiscountProductRepository discountProductRepository;
    private final DiscountMapper discountMapper;
    private final DiscountProductMapper discountProductMapper;

    private static final String NOT_FOUND = "Discount not found";

    /**
     * Find discount by Product guid for ProductDto
     */
    @Override
    public Flux<DiscountDto> findDiscountsByProductGuid(UUID guid) {
        return discountProductRepository.findByProductGuid(guid)
                .flatMap(discountProduct -> discountRepository.findById(discountProduct.getDiscountGuid())
                        .switchIfEmpty(Mono.error(new DiscountNotFoundException(NOT_FOUND))))
                .onErrorMap(ex -> {
                    log.error("Ошибка при поиске Discount в findDiscountsByProductGuid", ex);
                    return new DiscountNotFoundException("Ошибка при поиске Discount");
                })
                .map(discountMapper::discountTodiscountDto);
    }

    /**
     * Find discount by Product GUID for ProductDto
     */
    @Override
    public Flux<DiscountProductDto> findAllDiscountsGuidForProduct(UUID guid) {
        return discountProductRepository.findByProductGuid(guid)
                .switchIfEmpty(Flux.error(new DiscountNotFoundException(NOT_FOUND)))
                .onErrorMap(ex -> {
                    log.error("Ошибка при поиске DiscountGuid в findAllDiscountsGuidForProduct", ex);
                    return new DiscountNotFoundException("Ошибка при поиске findAllDiscountsGuidForProduct");
                })
                .map(discountProductMapper::discountProductToDiscountProductDto);
    }

    /**
     * Create Discount
     */
    @Override
    public Mono<DiscountDto> createDiscount(DiscountCreateDto dto) {
        return discountRepository.save(discountMapper.discountCreateDtoToDiscount(dto))
                .onErrorMap(DataIntegrityViolationException.class,
                        ex -> new BadRequestException("Неверные данные"))
                .onErrorMap(ex -> {
                    log.error("Ошибка при создании Discount в createDiscount", ex);
                    return new DiscountCreateException("Ошибка при создании discount");
                })
                .flatMap(saved -> discountRepository.findById(saved.getGuid())
                        .switchIfEmpty(Mono.error(new DiscountNotFoundException(NOT_FOUND))))
                .map(discountMapper::discountTodiscountDto);
    }

    /**
     * Apply some discount for multiple products
     */
    @Override
    public Mono<Void> applyDiscountToProducts(DiscountApplyDto dto) {
        if (dto.productGuidList().isEmpty() || dto.discountGuid() == null) {
            throw new BadRequestException("Неверные данные DiscountApplyDto");
        }
        return discountRepository.findById(dto.discountGuid())
                .switchIfEmpty(Mono.error(new DiscountNotFoundException(NOT_FOUND)))
                .flatMapMany(discount ->
                        Flux.fromIterable(dto.productGuidList())
                                .flatMap(productGuid -> {
                                    DiscountProduct discountProduct = DiscountProduct.builder()
                                            .productGuid(productGuid)
                                            .discountGuid(dto.discountGuid())
                                            .active(true)
                                            .build();
                                    return discountProductRepository.save(discountProduct);
                                })).then()
                .onErrorMap(ex -> {
                    log.error("Ошибка при применении Discount в applyDiscountToProducts", ex);
                    return new DiscountApplyToProductException("Ошибка применения Discount");
                });
    }

    /**
     * Bulk Deactivate discount (Discount and all ProductDiscount by discount guid)
     */
    @Override
    public Mono<DiscountDto> bulkActiveChangeDiscount(DiscountActiveChangeDto dto) {
        return discountRepository.findById(dto.discountGuid())
                .switchIfEmpty(Mono.error(new DiscountNotFoundException(NOT_FOUND)))
                .flatMap(discount -> {
                    discount.setActive(dto.active());
                    return discountProductRepository.updateActiveByDiscountGuid(discount.getGuid(), dto.active(), LocalDateTime.now())
                            .onErrorMap(ex -> {
                                log.error("Ошибка при применении изменении Active в bulkActiveChangeDiscount", ex);
                                return new DiscountProductUpdateException("Ошибка при обновлении DiscountProduct");
                            })
                            .then(discountRepository.save(discount))
                            .onErrorMap(ex -> ex instanceof DiscountProductUpdateException
                                    ? ex
                                    : new DiscountUpdateException("Ошибка обновления Discount"));
                })
                .map(discountMapper::discountTodiscountDto);
    }

    /**
     * Change some discount active status for some product by guid's
     */
    @Override
    public Mono<DiscountProductDto> activeChangeDiscountForProduct(DiscountActiveChangeForProductDto dto) {
        return discountProductRepository.updateActiveByProductGuidAndDiscountGuid(dto.productGuid(), dto.discountGuid(), dto.active(), LocalDateTime.now())
                .flatMap(updated -> {
                    if (updated == 0) {
                        return Mono.error(new DiscountNotFoundException(NOT_FOUND));
                    }
                    return discountProductRepository
                            .findByProductGuidAndDiscountGuid(dto.productGuid(), dto.discountGuid())
                            .onErrorMap(ex -> {
                                log.error("Ошибка при применении изменении Active в activeChangeDiscountForProduct", ex);
                                return new DiscountUpdateException("Ошибка при изменении Active");
                            })
                            .map(discountProductMapper::discountProductToDiscountProductDto);
                });
    }

    /**
     * Change discount active status for all Product discounts
     */
    @Override
    public Flux<DiscountProductDto> activeChangeAllDiscountForProduct(DiscountAllActiveChangeForProductDto dto) {
        return discountProductRepository
                .updateActiveByProductGuid(dto.productGuid(), dto.active(), LocalDateTime.now())
                .thenMany(discountProductRepository.findByProductGuid(dto.productGuid()))
                .switchIfEmpty(Mono.error(new NotFoundException("No discounts for product")))
                .onErrorMap(ex -> {
                    log.error("Ошибка при применении изменении Active в activeChangeAllDiscountForProduct", ex);
                    return new DiscountUpdateException("Ошибка при изменении Active");
                })
                .map(discountProductMapper::discountProductToDiscountProductDto);
    }
}
