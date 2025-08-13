package com.iprody.crm.product_service.controllersTest;

import com.iprody.crm.product_service.config.AbstractPostgresTest;
import com.iprody.crm.product_service.dto.DiscountActiveChangeDto;
import com.iprody.crm.product_service.dto.DiscountAllActiveChangeForProductDto;
import com.iprody.crm.product_service.dto.DiscountApplyDto;
import com.iprody.crm.product_service.dto.DiscountCreateDto;
import com.iprody.crm.product_service.entity.BaseEntity;
import com.iprody.crm.product_service.entity.Discount;
import com.iprody.crm.product_service.entity.DiscountProduct;
import com.iprody.crm.product_service.entity.Product;
import com.iprody.crm.product_service.model.CurrencyCode;
import com.iprody.crm.product_service.repository.DiscountProductRepository;
import com.iprody.crm.product_service.repository.DiscountRepository;
import com.iprody.crm.product_service.repository.ProductRepository;
import com.iprody.crm.product_service.util.KeycloakTestTokenProvider;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class DiscountControllerTest extends AbstractPostgresTest {

    @Autowired
    private WebTestClient webTestClient;
    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private DiscountProductRepository discountProductRepository;

    @Autowired
    private KeycloakTestTokenProvider tokenProvider;

    private String adminToken;

    private UUID discountGuid;
    private UUID productGuid;
    private LocalDateTime now;

    private static final String BASE_URL = "/discount/";
    private static final String CREATE_URL = BASE_URL + "create";
    private static final String DISCOUNT_APPLY = BASE_URL + "apply-discount";
    private static final String DISCOUNT_BULK_CHANGE_ACTIVE = BASE_URL + "bulk-change-active-status";
    private static final String DISCOUNT_BULK_CHANGE_ALL_ACTIVE = BASE_URL + "bulk-change-all-discounts-for-product";

    private static final String DISCOUNT_TEST_SUMMARY = "Discount test summary";

    @BeforeAll
    void setup() {
        adminToken = tokenProvider.getAccessToken("product_admin");
        now = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);

        Discount discount = Discount.builder()
                .from(now)
                .until(now.plusDays(1))
                .active(true)
                .summary(DISCOUNT_TEST_SUMMARY)
                .value((short) 10)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Product product = Product.builder()
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .summary("TestProduct")
                .price(BigDecimal.valueOf(1000))
                .description("Test Description")
                .duration((short) 10)
                .currency(CurrencyCode.RUB)
                .build();

        productRepository.deleteAll().block();
        product = productRepository.save(product).block();
        productGuid = product.getGuid();

        discountRepository.deleteAll().block();
        discount = discountRepository.save(discount).block();
        discountGuid = discount.getGuid();

        DiscountProduct discountProduct = DiscountProduct.builder()
                .discountGuid(discount.getGuid())
                .productGuid(product.getGuid())
                .active(true)
                .build();

        discountProductRepository.deleteAll().block();
        discountProductRepository.save(discountProduct).block();
    }

    @Test
    void createDiscountSuccessfullyTest() {
        DiscountCreateDto dto = DiscountCreateDto.builder()
                .summary(DISCOUNT_TEST_SUMMARY)
                .active(true)
                .from(now)
                .until(now.plusDays(1))
                .value((short) 10)
                .build();

        webTestClient.post()
                .uri(CREATE_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.summary").isEqualTo(dto.getSummary())
                .jsonPath("$.active").isEqualTo(dto.isActive())
                .jsonPath("$.from").isEqualTo(dto.getFrom())
                .jsonPath("$.until").isEqualTo(dto.getUntil())
                .jsonPath("$.value").isEqualTo(dto.getValue());
    }

    @Test
    void createDiscountUnSuccessfullyOneTest() {
        DiscountCreateDto dto = DiscountCreateDto.builder()
                .active(true)
                .from(now)
                .until(now.plusDays(1))
                .value((short) 10)
                .build();

        webTestClient.post()
                .uri(CREATE_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void createDiscountUnSuccessfullyTwoTest() {
        DiscountCreateDto dto = DiscountCreateDto.builder()
                .summary(DISCOUNT_TEST_SUMMARY)
                .active(true)
                .from(now)
                .until(now.plusDays(1))
                .build();

        webTestClient.post()
                .uri(CREATE_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void createDiscountUnSuccessfullyThreeTest() {
        DiscountCreateDto dto = DiscountCreateDto.builder()
                .build();

        webTestClient.post()
                .uri(CREATE_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void applyDiscountSuccessfullyTest() {
        Product product1 = Product.builder()
                .description("Product  1 summary")
                .summary("Product")
                .price(BigDecimal.valueOf(100500))
                .active(true)
                .currency(CurrencyCode.RUB)
                .build();
        Product product2 = Product.builder()
                .description("Product  2 summary")
                .summary("Product")
                .price(BigDecimal.valueOf(100500))
                .active(true)
                .currency(CurrencyCode.RUB)
                .build();

        List<UUID> uuidList = Flux.fromIterable(List.of(product1, product2))
                .flatMap(product ->
                        productRepository.save(product)
                                .map(BaseEntity::getGuid))
                .collectList()
                .block();

        DiscountApplyDto discountApplyDto = DiscountApplyDto.builder()
                .discountGuid(discountGuid)
                .productGuidList(uuidList)
                .build();

        webTestClient.post()
                .uri(DISCOUNT_APPLY)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(discountApplyDto)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void applyDiscountUnSuccessfullyOneTest() {
        List<UUID> uuidList = new ArrayList<>();
        DiscountApplyDto discountApplyDto = DiscountApplyDto.builder()
                .discountGuid(discountGuid)
                .productGuidList(uuidList)
                .build();

        webTestClient.post()
                .uri(DISCOUNT_APPLY)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(discountApplyDto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void applyDiscountUnSuccessfullyTwoTest() {
        Product product1 = Product.builder()
                .description("Product  1 summary")
                .summary("Product")
                .price(BigDecimal.valueOf(100500))
                .active(true)
                .currency(CurrencyCode.RUB)
                .build();
        Product product2 = Product.builder()
                .description("Product  2 summary")
                .summary("Product")
                .price(BigDecimal.valueOf(100500))
                .active(true)
                .currency(CurrencyCode.RUB)
                .build();

        List<UUID> uuidList = Flux.fromIterable(List.of(product1, product2))
                .flatMap(product ->
                        productRepository.save(product)
                                .map(BaseEntity::getGuid))
                .collectList()
                .block();

        DiscountApplyDto discountApplyDto = DiscountApplyDto.builder()
                .discountGuid(null)
                .productGuidList(uuidList)
                .build();

        webTestClient.post()
                .uri(DISCOUNT_APPLY)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(discountApplyDto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void bulkDiscountActiveChangeSuccessfullyTest() {
        DiscountActiveChangeDto discountActiveChangeDto = DiscountActiveChangeDto.builder()
                .discountGuid(discountGuid)
                .active(true)
                .build();

        webTestClient.put()
                .uri(DISCOUNT_BULK_CHANGE_ACTIVE)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(discountActiveChangeDto)
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void bulkDiscountActiveChangeUnSuccessfullyTest() {
        DiscountActiveChangeDto discountActiveChangeDto = DiscountActiveChangeDto.builder()
                .discountGuid(null)
                .active(true)
                .build();

        webTestClient.put()
                .uri(DISCOUNT_BULK_CHANGE_ACTIVE)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(discountActiveChangeDto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void bulkAllDiscountActiveChangeForProductSuccessfullyTest() {
        DiscountAllActiveChangeForProductDto dto = DiscountAllActiveChangeForProductDto.builder()
                .active(true)
                .productGuid(productGuid)
                .build();

        webTestClient.put()
                .uri(DISCOUNT_BULK_CHANGE_ALL_ACTIVE)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].productGuid").isEqualTo(dto.productGuid())
                .jsonPath("$[0].active").isEqualTo(dto.active());
    }

    @Test
    void bulkAllDiscountActiveChangeForProductUnSuccessfullyOneTest() {
        DiscountAllActiveChangeForProductDto dto = DiscountAllActiveChangeForProductDto.builder()
                .active(true)
                .productGuid(null)
                .build();

        webTestClient.put()
                .uri(DISCOUNT_BULK_CHANGE_ALL_ACTIVE)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void bulkAllDiscountActiveChangeForProductUnSuccessfullyTwoTest() {
        DiscountAllActiveChangeForProductDto dto = DiscountAllActiveChangeForProductDto.builder()
                .productGuid(productGuid)
                .build();

        webTestClient.put()
                .uri(DISCOUNT_BULK_CHANGE_ALL_ACTIVE)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
