package com.iprody.crm.product_service.servicesTest;

import com.iprody.crm.product_service.dto.DiscountDto;
import com.iprody.crm.product_service.dto.ProductDto;
import com.iprody.crm.product_service.dto.ProductUpdateDto;
import com.iprody.crm.product_service.entity.Product;
import com.iprody.crm.product_service.model.CurrencyCode;
import com.iprody.crm.product_service.util.ParseSortString;
import com.iprody.crm.product_service.util.ProductFieldsUpdate;
import com.iprody.crm.product_service.util.ProductQueryBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.iprody.crm.product_service.util.ParseSortString.parseSort;
import static com.iprody.crm.product_service.util.ProductSorter.sortProductsByDiscount;
import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(MockitoExtension.class)
public class UtilTest {

    private Product product;
    private ProductUpdateDto productUpdateDto;

    private ProductFieldsUpdate productFieldsUpdate;

    @BeforeEach
    void initFields() {
        LocalDateTime now = LocalDateTime.now();

        product = Product.builder()
                .guid(UUID.randomUUID())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .summary("Test summary")
                .price(BigDecimal.valueOf(999))
                .description("Test description")
                .duration((short) 5)
                .currency(CurrencyCode.RUB)
                .build();

        productUpdateDto = ProductUpdateDto.builder()
                .price(BigDecimal.valueOf(1000))
                .currency(CurrencyCode.RUB)
                .active(false)
                .build();

        productFieldsUpdate = new ProductFieldsUpdate();
    }

    @Test
    void parseTest() {
        Sort sort = ParseSortString.parseSort("discount,asc");
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("discount").getDirection());
    }

    @Test
    void parseSortInvalidFieldReturnsDefaultFieldCreatedAtTest() {
        Sort sort = ParseSortString.parseSort("unknown,asc");
        assertEquals(Sort.Direction.ASC, sort.getOrderFor("created_at").getDirection());
    }

    @Test
    void parseSortOnlyFieldNameReturnsDefaultDescDirectionTest() {
        Sort sort = ParseSortString.parseSort("price");
        assertEquals(Sort.Direction.DESC, sort.getOrderFor("price").getDirection());
    }

    @Test
    void productFieldsUpdateSuccessfullyTest() {
        Product updatedProduct = productFieldsUpdate.updateFields(productUpdateDto, product);

        assertEquals(product.getGuid(), updatedProduct.getGuid());
        assertEquals(product.getCreatedAt(), updatedProduct.getCreatedAt());
        assertEquals(product.getUpdatedAt(), updatedProduct.getUpdatedAt());
        assertEquals(product.getSummary(), updatedProduct.getSummary());
        assertEquals(product.getDescription(), updatedProduct.getDescription());
        assertEquals(product.getDuration(), updatedProduct.getDuration());

        assertEquals(productUpdateDto.price(), updatedProduct.getPrice());
        assertEquals(productUpdateDto.currency(), updatedProduct.getCurrency());
        assertEquals(productUpdateDto.active(), updatedProduct.getActive());
    }

    @Test
    void productQueryBuilderSuccessfullyTest() {
        String name = "Name";
        Boolean active = true;
        Pageable pageable = PageRequest.of(0, 2, parseSort("discount,asc"));
        Criteria criteria = ProductQueryBuilder.buildProductCriteria(name, active);

        Query query = ProductQueryBuilder.buildProductQuery(name, active, pageable);

        assertEquals(pageable.getPageSize(), query.getLimit());
        assertEquals(pageable.getOffset(), query.getOffset());
        assertEquals(criteria.toString(), query.getCriteria().get().toString());
    }

    @Test
    void sortProductsByDiscountSuccessfullyTest() {
        ProductDto product1 = ProductDto.builder()
                .summary("Product 1")
                .discountList(List.of(DiscountDto.builder().value((short) 30).build()))
                .build();
        ProductDto product2 = ProductDto.builder()
                .summary("Product 2")
                .discountList(List.of(DiscountDto.builder().value((short) 10).build()))
                .build();
        ProductDto product3 = ProductDto.builder()
                .summary("Product 3")
                .discountList(List.of(DiscountDto.builder().value((short) 20).build()))
                .build();

        Flux<ProductDto> input = Flux.just(product1, product2, product3);
        Sort sort = Sort.by(Sort.Order.asc("discount"));

        Flux<ProductDto> sorted = sortProductsByDiscount(input, sort);

        StepVerifier.create(sorted.map(ProductDto::getSummary))
                .expectNext("Product 2", "Product 3", "Product 1")
                .verifyComplete();
    }

    @Test
    void sortProductsByDiscountSuccessfullyTwoTest() {
        ProductDto product1 = ProductDto.builder()
                .summary("Product 1")
                .discountList(List.of(DiscountDto.builder().value((short) 30).build()))
                .build();
        ProductDto product2 = ProductDto.builder()
                .summary("Product 2")
                .discountList(List.of(DiscountDto.builder().value((short) 10).build()))
                .build();
        ProductDto product3 = ProductDto.builder()
                .summary("Product 3")
                .discountList(List.of())
                .build();


        Flux<ProductDto> input = Flux.just(product1, product2, product3);
        Sort sort = Sort.by(Sort.Order.asc("discount"));

        Flux<ProductDto> sorted = sortProductsByDiscount(input, sort);

        StepVerifier.create(sorted.map(ProductDto::getSummary))
                .expectNext("Product 3", "Product 2", "Product 1")
                .verifyComplete();
    }
}
