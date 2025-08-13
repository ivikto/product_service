package com.iprody.crm.product_service.servicesTest;

import com.iprody.crm.product_service.dto.*;
import com.iprody.crm.product_service.entity.Discount;
import com.iprody.crm.product_service.entity.DiscountProduct;
import com.iprody.crm.product_service.exception.*;
import com.iprody.crm.product_service.mapper.DiscountMapper;
import com.iprody.crm.product_service.mapper.DiscountProductMapper;
import com.iprody.crm.product_service.repository.DiscountProductRepository;
import com.iprody.crm.product_service.repository.DiscountRepository;
import com.iprody.crm.product_service.service.impl.DiscountServiceImpl;
import javassist.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DiscountServiceTest {

    @Mock
    private DiscountRepository discountRepository;
    @Mock
    private DiscountProductRepository discountProductRepository;
    @Mock
    private DiscountMapper discountMapper;
    @Mock
    private DiscountProductMapper discountProductMapper;

    @InjectMocks
    private DiscountServiceImpl discountService;

    private UUID productGuid;
    private UUID discountGuid;
    List<Discount> discountList = new ArrayList<>();
    List<DiscountProduct> discountProductList = new ArrayList<>();

    Discount discount;
    DiscountDto discountDto;
    DiscountProductDto discountProductDto;
    DiscountProduct discountProduct;
    DiscountCreateDto discountCreateDto;
    DiscountApplyDto discountApplyDto;
    DiscountActiveChangeDto discountActiveChangeDto;
    DiscountActiveChangeForProductDto discountActiveChangeForProductDto;
    DiscountAllActiveChangeForProductDto discountAllActiveChangeForProductDto;

    LocalDateTime now = LocalDateTime.now();
    private final String NOT_FOUND = "Discount not found";

    @BeforeEach
    void initFields() {
        productGuid = UUID.randomUUID();
        discountGuid = UUID.randomUUID();
        for (int i = 0; i < 3; i++) {
            Discount discount = Discount.builder().guid(UUID.randomUUID()).summary("Summary " + i).build();
            discountList.add(discount);
        }
        discountProductDto = DiscountProductDto.builder().discountGuid(discountGuid).build();
        discountProduct = DiscountProduct.builder().discountGuid(discountGuid).build();
        discountProductList.add(DiscountProduct.builder().discountGuid(discountGuid).build());

        discount = Discount.builder()
                .guid(discountGuid)
                .from(now)
                .until(now.plusDays(1))
                .active(true)
                .summary("Test Disount")
                .value((short) 10)
                .createdAt(now)
                .updatedAt(now)
                .build();
        discountDto = DiscountDto.builder()
                .guid(discount.getGuid())
                .from(discount.getFrom())
                .until(discount.getUntil())
                .active(discount.getActive())
                .summary(discount.getSummary())
                .value(discount.getValue())
                .createdAt(discount.getCreatedAt())
                .updatedAt(discount.getUpdatedAt())
                .build();
        discountCreateDto = DiscountCreateDto.builder()
                .summary("Discount create summary")
                .active(true)
                .from(now)
                .until(now.plusDays(1))
                .build();

        List<UUID> uuidList = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        discountApplyDto = DiscountApplyDto.builder()
                .discountGuid(discountGuid)
                .productGuidList(uuidList)
                .build();
        discountActiveChangeDto = DiscountActiveChangeDto.builder()
                .discountGuid(discountGuid)
                .active(true)
                .build();
        discountActiveChangeForProductDto = DiscountActiveChangeForProductDto.builder()
                .active(true)
                .discountGuid(discountGuid)
                .productGuid(productGuid)
                .build();
        discountAllActiveChangeForProductDto = DiscountAllActiveChangeForProductDto.builder()
                .active(true)
                .productGuid(productGuid)
                .build();
    }

    @Test
    void findDiscountByProductGuidSuccessfullyTest() {
        when(discountProductRepository.findByProductGuid(productGuid)).thenReturn(Flux.fromIterable(discountProductList));
        when(discountRepository.findById(discountGuid)).thenReturn(Mono.just(discount));
        when(discountMapper.discountTodiscountDto(discount)).thenReturn(discountDto);

        StepVerifier.create(discountService.findDiscountsByProductGuid(productGuid))
                .expectNext(discountDto)
                .verifyComplete();
    }

    @Test
    void findDiscountByProductGuidUnSuccessfullyTest() {
        when(discountProductRepository.findByProductGuid(productGuid)).thenReturn(Flux.fromIterable(discountProductList));
        when(discountRepository.findById(discountGuid)).thenReturn(Mono.error(new DiscountNotFoundException(NOT_FOUND)));

        StepVerifier.create(discountService.findDiscountsByProductGuid(productGuid))
                .expectError(DiscountNotFoundException.class)
                .verify();
    }

    @Test
    void findAllDiscountsGuidForProductSuccessfullyTest() {
        when(discountProductRepository.findByProductGuid(productGuid)).thenReturn(Flux.fromIterable(discountProductList));
        when(discountProductMapper.discountProductToDiscountProductDto(discountProduct)).thenReturn(discountProductDto);

        StepVerifier.create(discountService.findAllDiscountsGuidForProduct(productGuid))
                .expectNext(discountProductDto)
                .verifyComplete();
    }

    @Test
    void findAllDiscountsGuidForProductUnSuccessfullyTest() {
        when(discountProductRepository.findByProductGuid(productGuid)).thenReturn(Flux.error(new DiscountNotFoundException(NOT_FOUND)));

        StepVerifier.create(discountService.findAllDiscountsGuidForProduct(productGuid))
                .expectError(DiscountNotFoundException.class)
                .verify();
    }

    @Test
    void createDiscountSuccessfullyTest() {
        when(discountMapper.discountCreateDtoToDiscount(discountCreateDto)).thenReturn(discount);
        when(discountRepository.save(discount)).thenReturn(Mono.just(discount));
        when(discountRepository.findById(discount.getGuid())).thenReturn(Mono.just(discount));
        when(discountMapper.discountTodiscountDto(discount)).thenReturn(discountDto);

        StepVerifier.create(discountService.createDiscount(discountCreateDto))
                .expectNext(discountDto)
                .verifyComplete();
    }

    @Test
    void createDiscountUnSuccessfullyTest() {
        when(discountMapper.discountCreateDtoToDiscount(discountCreateDto)).thenThrow(new BadRequestException("Неверные данные"));

        StepVerifier.create(Mono.fromCallable(() -> discountService.createDiscount(discountCreateDto))
                        .flatMap(mono -> mono))
                .expectError(BadRequestException.class)
                .verify();

        verify(discountRepository, never()).save(any());
    }

    @Test
    void createDiscountUnSuccessfullyTwoTest() {
        when(discountMapper.discountCreateDtoToDiscount(discountCreateDto)).thenReturn(discount);
        when(discountRepository.save(discount)).thenReturn(Mono.error(new DiscountCreateException("Ошибка при создании discount")));

        StepVerifier.create(discountService.createDiscount(discountCreateDto))
                .expectError(DiscountCreateException.class)
                .verify();
    }

    @Test
    void createDiscountUnSuccessfullyThreeTest() {
        when(discountMapper.discountCreateDtoToDiscount(discountCreateDto)).thenReturn(discount);
        when(discountRepository.save(discount)).thenReturn(Mono.just(discount));
        when(discountRepository.findById(discount.getGuid())).thenReturn(Mono.error(new DiscountNotFoundException(NOT_FOUND)));

        StepVerifier.create(discountService.createDiscount(discountCreateDto))
                .expectError(DiscountNotFoundException.class)
                .verify();
    }

    @Test
    void applyDiscountToProductsSuccessfullyTest() {
        when(discountRepository.findById(discountApplyDto.discountGuid())).thenReturn(Mono.just(discount));

        for (UUID guid : discountApplyDto.productGuidList()) {
            DiscountProduct dp = DiscountProduct.builder()
                    .productGuid(guid)
                    .discountGuid(discountGuid)
                    .active(true)
                    .build();
            when(discountProductRepository.save(dp)).thenReturn(Mono.just(dp));
        }

        StepVerifier.create(discountService.applyDiscountToProducts(discountApplyDto))
                .verifyComplete();

        verify(discountRepository).findById(discountGuid);
        verify(discountProductRepository, times(discountApplyDto.productGuidList().size())).save(any());
    }

    @Test
    void applyDiscountToProductsUnSuccessfullyOneTest() {
        when(discountRepository.findById(discountApplyDto.discountGuid())).thenReturn(Mono.error(new DiscountNotFoundException(NOT_FOUND)));

        StepVerifier.create(discountService.applyDiscountToProducts(discountApplyDto))
                .expectError(DiscountApplyToProductException.class)
                .verify();
    }

    @Test
    void applyDiscountToProductsUnSuccessfullyTwoTest() {
        when(discountRepository.findById(discountApplyDto.discountGuid())).thenReturn(Mono.error(new DiscountNotFoundException(NOT_FOUND)));

        StepVerifier.create(discountService.applyDiscountToProducts(discountApplyDto))
                .expectError(DiscountApplyToProductException.class)
                .verify();
    }

    @Test
    void bulkActiveChangeDiscountSuccessfullyTest() {
        when(discountRepository.findById(discountActiveChangeDto.discountGuid())).thenReturn(Mono.just(discount));
        when(discountProductRepository.updateActiveByDiscountGuid(eq(discount.getGuid()),
                eq(discountActiveChangeDto.active()),
                any(LocalDateTime.class)))
                .thenReturn(Mono.just(1));
        when(discountRepository.save(discount)).thenReturn(Mono.just(discount));
        when(discountMapper.discountTodiscountDto(discount)).thenReturn(discountDto);

        StepVerifier.create(discountService.bulkActiveChangeDiscount(discountActiveChangeDto))
                .expectNext(discountDto)
                .verifyComplete();
    }

    @Test
    void bulkActiveChangeDiscountUnSuccessfullyOneTest() {
        when(discountRepository.findById(discountActiveChangeDto.discountGuid())).thenReturn(Mono.error(new DiscountNotFoundException(NOT_FOUND)));

        StepVerifier.create(discountService.bulkActiveChangeDiscount(discountActiveChangeDto))
                .expectError(DiscountNotFoundException.class)
                .verify();
    }

    @Test
    void bulkActiveChangeDiscountUnSuccessfullyTwoTest() {
        when(discountRepository.findById(discountActiveChangeDto.discountGuid())).thenReturn(Mono.just(discount));
        when(discountProductRepository.updateActiveByDiscountGuid(eq(discount.getGuid()),
                eq(discountActiveChangeDto.active()),
                any(LocalDateTime.class)))
                .thenReturn(Mono.error(new DiscountProductUpdateException("Ошибка при обновлении DiscountProduct")));
        when(discountRepository.save(discount)).thenReturn(Mono.just(discount));

        StepVerifier.create(discountService.bulkActiveChangeDiscount(discountActiveChangeDto))
                .expectError(DiscountProductUpdateException.class)
                .verify();
    }

    @Test
    void bulkActiveChangeDiscountUnSuccessfullyThreeTest() {
        when(discountRepository.findById(discountActiveChangeDto.discountGuid())).thenReturn(Mono.just(discount));
        when(discountProductRepository.updateActiveByDiscountGuid(eq(discount.getGuid()),
                eq(discountActiveChangeDto.active()),
                any(LocalDateTime.class)))
                .thenReturn(Mono.just(1));
        when(discountRepository.save(discount)).thenReturn(Mono.error(new DiscountUpdateException("Ошибка обновления Discount")));

        StepVerifier.create(discountService.bulkActiveChangeDiscount(discountActiveChangeDto))
                .expectError(DiscountUpdateException.class)
                .verify();
    }

    @Test
    void activeChangeDiscountForProductSuccessfullyTest() {
        when(discountProductRepository.updateActiveByProductGuidAndDiscountGuid(
                eq(discountActiveChangeForProductDto.productGuid()),
                eq(discountActiveChangeForProductDto.discountGuid()),
                eq(discountActiveChangeForProductDto.active()),
                any(LocalDateTime.class)))
                .thenReturn(Mono.just(1));
        when(discountProductRepository
                .findByProductGuidAndDiscountGuid(
                        discountActiveChangeForProductDto.productGuid(),
                        discountActiveChangeForProductDto.discountGuid())).thenReturn(Mono.just(discountProduct));
        when(discountProductMapper.discountProductToDiscountProductDto(discountProduct)).thenReturn(discountProductDto);

        StepVerifier.create(discountService.activeChangeDiscountForProduct(discountActiveChangeForProductDto))
                .expectNext(discountProductDto)
                .verifyComplete();
    }

    @Test
    void activeChangeDiscountForProductUnSuccessfullyTest() {
        when(discountProductRepository.updateActiveByProductGuidAndDiscountGuid(
                eq(discountActiveChangeForProductDto.productGuid()),
                eq(discountActiveChangeForProductDto.discountGuid()),
                eq(discountActiveChangeForProductDto.active()),
                any(LocalDateTime.class)))
                .thenReturn(Mono.error(new DiscountNotFoundException(NOT_FOUND)));

        StepVerifier.create(discountService.activeChangeDiscountForProduct(discountActiveChangeForProductDto))
                .expectError(DiscountNotFoundException.class)
                .verify();
    }

    @Test
    void activeChangeAllDiscountForProductSuccessfullyTest() {
        when(discountProductRepository
                .updateActiveByProductGuid(
                        eq(discountAllActiveChangeForProductDto.productGuid()),
                        eq(discountAllActiveChangeForProductDto.active()),
                        any(LocalDateTime.class)))
                .thenReturn(Mono.just(1));
        when(discountProductRepository.findByProductGuid(discountAllActiveChangeForProductDto.productGuid())).thenReturn(Flux.just(discountProduct));
        when(discountProductMapper.discountProductToDiscountProductDto(discountProduct)).thenReturn(discountProductDto);

        StepVerifier.create(discountService.activeChangeAllDiscountForProduct(discountAllActiveChangeForProductDto))
                .expectNext(discountProductDto)
                .verifyComplete();
    }

    @Test
    void activeChangeAllDiscountForProductUnSuccessfullyTest() {
        when(discountProductRepository
                .updateActiveByProductGuid(
                        eq(discountAllActiveChangeForProductDto.productGuid()),
                        eq(discountAllActiveChangeForProductDto.active()),
                        any(LocalDateTime.class)))
                .thenReturn(Mono.just(1));
        when(discountProductRepository.findByProductGuid(discountAllActiveChangeForProductDto.productGuid())).thenReturn(Flux.error(new NotFoundException("No discounts for product")));

        StepVerifier.create(discountService.activeChangeAllDiscountForProduct(discountAllActiveChangeForProductDto))
                .expectError(DiscountUpdateException.class)
                .verify();
    }
}
