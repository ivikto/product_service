package com.iprody.crm.product_service.servicesTest;

import com.iprody.crm.product_service.dto.DiscountDto;
import com.iprody.crm.product_service.dto.ProductCreateDto;
import com.iprody.crm.product_service.dto.ProductDto;
import com.iprody.crm.product_service.dto.ProductUpdateDto;
import com.iprody.crm.product_service.entity.Product;
import com.iprody.crm.product_service.exception.BadRequestException;
import com.iprody.crm.product_service.exception.ProductCreateException;
import com.iprody.crm.product_service.exception.ProductNotFoundException;
import com.iprody.crm.product_service.exception.ProductUpdateException;
import com.iprody.crm.product_service.mapper.ProductMapper;
import com.iprody.crm.product_service.model.CurrencyCode;
import com.iprody.crm.product_service.repository.ProductRepository;
import com.iprody.crm.product_service.service.impl.DiscountServiceImpl;
import com.iprody.crm.product_service.service.impl.ProductServiceImpl;
import com.iprody.crm.product_service.util.ProductFieldsUpdate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Query;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.iprody.crm.product_service.util.ParseSortString.parseSort;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private ProductFieldsUpdate productFieldsUpdate;
    @Mock
    private DiscountServiceImpl discountService;
    @Mock
    private R2dbcEntityTemplate r2dbcEntityTemplate;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductCreateDto productCreateDto;
    private ProductUpdateDto productUpdateDto;
    private Product updatedProduct;
    private Product product;
    private ProductDto productDto;
    private UUID guid;
    private final String NOT_FOUND = "Product not found";
    private final List<DiscountDto> discountList = new ArrayList<>();

    @BeforeEach
    void initFields() {
        guid = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < 3; i++) {
            DiscountDto discountDto = DiscountDto.builder().guid(UUID.randomUUID()).summary("Summary " + i).build();
            discountList.add(discountDto);
        }

        productCreateDto = ProductCreateDto.builder()
                .summary("Test Summary")
                .description("Test Description")
                .price(BigDecimal.valueOf(999.00))
                .currency(CurrencyCode.RUB)
                .duration((short) 1)
                .active(true)
                .build();
        product = Product.builder()
                .guid(guid)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .summary(productCreateDto.getSummary())
                .price(productCreateDto.getPrice())
                .description(productCreateDto.getDescription())
                .duration(productCreateDto.getDuration())
                .currency(productCreateDto.getCurrency())
                .build();
        productDto = ProductDto.builder()
                .guid(product.getGuid())
                .active(product.getActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .summary(product.getSummary())
                .price(product.getPrice())
                .description(product.getDescription())
                .duration(product.getDuration())
                .currency(product.getCurrency())
                .build();
        productUpdateDto = ProductUpdateDto.builder()
                .price(BigDecimal.valueOf(1000))
                .currency(CurrencyCode.RUB)
                .active(true)
                .build();
        updatedProduct = Product.builder()
                .guid(product.getGuid())
                .summary(product.getSummary())
                .description(product.getDescription())
                .price(productUpdateDto.price())
                .currency(productUpdateDto.currency())
                .active(productUpdateDto.active())
                .createdAt(product.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createProductSuccessfullyTest() {
        when(productMapper.productCreateDtoToProduct(productCreateDto)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(Mono.just(product));
        when(productRepository.findById(product.getGuid())).thenReturn(Mono.just(product));
        when(productMapper.productToProductDto(product)).thenReturn(productDto);

        StepVerifier.create(productService.createProduct(productCreateDto))
                .expectNext(productDto)
                .verifyComplete();
    }

    @Test
    void createProductUnSuccessfullyTest() {
        when(productMapper.productCreateDtoToProduct(productCreateDto)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(Mono.error(new ProductCreateException("Ошибка при создании product")));

        StepVerifier.create(productService.createProduct(productCreateDto))
                .expectError(ProductCreateException.class)
                .verify();
    }

    @Test
    void updateProductSuccessfullyTest() {
        when(productRepository.findById(guid)).thenReturn(Mono.just(product));
        when(productFieldsUpdate.updateFields(productUpdateDto, product)).thenReturn(updatedProduct);
        when(productRepository.save(updatedProduct)).thenReturn(Mono.just(updatedProduct));
        when(productMapper.productToProductDto(updatedProduct)).thenReturn(productDto);

        StepVerifier.create(productService.updateProduct(guid, productUpdateDto))
                .expectNext(productDto)
                .verifyComplete();
    }

    @Test
    void updateProductNotFoundUnSuccessfullyTest() {
        when(productRepository.findById(guid)).thenReturn(Mono.error(new ProductNotFoundException(NOT_FOUND)));

        StepVerifier.create(productService.updateProduct(guid, productUpdateDto))
                .expectError()
                .verify();
    }

    @Test
    void updateProductSaveUnSuccessfullyTest() {
        when(productRepository.findById(guid)).thenReturn(Mono.just(product));
        when(productFieldsUpdate.updateFields(productUpdateDto, product)).thenReturn(updatedProduct);
        when(productRepository.save(updatedProduct)).thenReturn(Mono.error(new ProductUpdateException("Ошибка при обновлении product")));

        StepVerifier.create(productService.updateProduct(guid, productUpdateDto))
                .expectError()
                .verify();
    }

    @Test
    void findProductByGuidSuccessfullyTest() {
        ProductDto foundedProductDto = ProductDto.builder()
                .guid(product.getGuid())
                .active(product.getActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .summary(product.getSummary())
                .price(product.getPrice())
                .description(product.getDescription())
                .duration(product.getDuration())
                .currency(product.getCurrency())
                .discountList(discountList)
                .build();

        when(productRepository.findById(guid)).thenReturn(Mono.just(product));
        when(productMapper.productToProductDto(product)).thenReturn(productDto);
        when(discountService.findDiscountsByProductGuid(productDto.getGuid())).thenReturn(Flux.fromIterable(discountList));

        StepVerifier.create(productService.findProductByGuid(guid))
                .expectNext(foundedProductDto)
                .verifyComplete();
    }

    @Test
    void findProductByNullGuidUnSuccessfullyTest() {
        StepVerifier.create(productService.findProductByGuid(null))
                .expectError(BadRequestException.class)
                .verify();
    }

    @Test
    void findProductByGuidUnSuccessfullyTest() {
        when(productRepository.findById(guid)).thenReturn(Mono.error(new ProductNotFoundException(NOT_FOUND)));

        StepVerifier.create(productService.findProductByGuid(guid))
                .expectError()
                .verify();
    }

    @Test
    void getAllProductsSuccessfullyTest() {
        UUID guid1 = UUID.randomUUID();
        UUID guid2 = UUID.randomUUID();

        Pageable pageable = PageRequest.of(1, 10, parseSort("price: DESC"));

        Product product1 = Product.builder().guid(guid1).summary("Summary1").build();
        Product product2 = Product.builder().guid(guid2).summary("Summary2").build();
        ProductDto productDto1 = ProductDto.builder().guid(guid1).summary("Summary1").build();
        ProductDto productDto2 = ProductDto.builder().guid(guid2).summary("Summary2").build();
        when(r2dbcEntityTemplate.select(any(Query.class), eq(Product.class))).thenReturn(Flux.just(product1, product2));
        when(productMapper.productToProductDto(product1)).thenReturn(productDto1);

        when(productMapper.productToProductDto(product2)).thenReturn(productDto2);
        when(discountService.findDiscountsByProductGuid(productDto1.getGuid())).thenReturn(Flux.fromIterable(discountList));
        when(discountService.findDiscountsByProductGuid(productDto2.getGuid())).thenReturn(Flux.fromIterable(discountList));
        productDto1.setDiscountList(discountList);
        productDto2.setDiscountList(discountList);

        StepVerifier.create(productService.getAllProducts(pageable, "Name", true))
                .expectNext(productDto1, productDto2)
                .verifyComplete();
    }

    @Test
    void getAllProductsUnSuccessfullyTest() {
        when(r2dbcEntityTemplate.select(any(Query.class), eq(Product.class))).thenReturn(Flux.error(new ProductNotFoundException(NOT_FOUND)));

        Pageable pageable = PageRequest.of(1, 10, parseSort("price: DESC"));
        StepVerifier.create(productService.getAllProducts(pageable, "Name", true))
                .expectError(ProductNotFoundException.class)
                .verify();
    }

    @Test
    void setProductDiscountTest() {
        when(discountService.findDiscountsByProductGuid(productDto.getGuid())).thenReturn(Flux.fromIterable(discountList));

        ProductDto entered = ProductDto.builder()
                .guid(productDto.getGuid())
                .build();

        ProductDto expected = ProductDto.builder()
                .guid(productDto.getGuid())
                .discountList(discountList)
                .build();

        StepVerifier.create(productService.setProductDiscount(entered))
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void setProductDiscountUnSuccessfullyTest() {
        ProductDto emptyDto = ProductDto.builder().build();

        StepVerifier.create(productService.setProductDiscount(emptyDto))
                .expectErrorMatches(throwable ->
                        throwable instanceof BadRequestException &&
                                throwable.getMessage().equals("Guid не может быть null")
                )
                .verify();
    }

}
