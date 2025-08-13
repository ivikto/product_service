package com.iprody.crm.product_service.controllersTest;

import com.iprody.crm.product_service.config.AbstractPostgresTest;
import com.iprody.crm.product_service.dto.ProductCreateDto;
import com.iprody.crm.product_service.dto.ProductUpdateDto;
import com.iprody.crm.product_service.entity.Product;
import com.iprody.crm.product_service.model.CurrencyCode;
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
import java.util.List;
import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class ProductControllerTest extends AbstractPostgresTest {

    @Autowired
    private WebTestClient webTestClient;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private KeycloakTestTokenProvider tokenProvider;

    private String userToken;
    private String adminToken;

    private UUID guid;
    private static final String BASE_URL = "/product/";
    private static final String GET_URL = BASE_URL + "get/";
    private static final String CREATE_URL = BASE_URL + "create";
    private static final String GET_ALL_URL = BASE_URL + "getAll";

    @BeforeAll
    void initFields() {
        userToken = tokenProvider.getAccessToken("product_user");
        adminToken = tokenProvider.getAccessToken("product_admin");
        LocalDateTime now = LocalDateTime.now();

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
        guid = product.getGuid();

    }

    @Test
    void getProductSuccessfullyTest() {
        webTestClient.get()
                .uri(GET_URL + guid)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.guid").isEqualTo(guid.toString())
                .jsonPath("$.description").isEqualTo("Test Description");
    }

    @Test
    void getProductUnSuccessfullyTest() {
        webTestClient.get()
                .uri(GET_URL + UUID.randomUUID())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void getAllProductsSuccessfullyTest() {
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
        Product product3 = Product.builder()
                .description("Product  3 summary")
                .summary("Holodos 3 desc")
                .price(BigDecimal.valueOf(100500))
                .active(true)
                .currency(CurrencyCode.RUB)
                .build();

        Flux.fromIterable(List.of(product1, product2, product3))
                .concatMap(productRepository::save)
                .then().block();

        webTestClient.get()
                .uri(uriBuilder ->
                        uriBuilder.path(GET_ALL_URL)
                                .queryParam("page", 0)
                                .queryParam("size", 2)
                                .queryParam("name", "Product")
                                .queryParam("active", true)
                                .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].summary").isEqualTo(product1.getSummary())
                .jsonPath("$[1].summary").isEqualTo(product2.getSummary())
                .jsonPath("$[2].summary").doesNotExist();
    }

    @Test
    void getAllProductsUnSuccessfullyTest() {
        webTestClient.get()
                .uri(uriBuilder ->
                        uriBuilder.path(GET_ALL_URL)
                                .queryParam("page", 0)
                                .queryParam("size", 2)
                                .queryParam("name", "Iron")
                                .queryParam("active", true)
                                .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void createSuccessfullyTest() {
        ProductCreateDto dto = ProductCreateDto.builder()
                .summary("Test Summary")
                .description("Test Description")
                .price(BigDecimal.valueOf(999.00))
                .currency(CurrencyCode.RUB)
                .duration((short) 1)
                .active(true)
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
                .jsonPath("$.description").isEqualTo(dto.getDescription())
                .jsonPath("$.price").isEqualTo(dto.getPrice())
                .jsonPath("$.currency").isEqualTo(dto.getCurrency())
                .jsonPath("$.duration").isEqualTo(dto.getDuration())
                .jsonPath("$.active").isEqualTo(dto.isActive());
    }

    @Test
    void createUnSuccessfullyOneTest() {
        ProductCreateDto dto = ProductCreateDto.builder()
                .build();

        webTestClient.post()
                .uri(CREATE_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void createUnSuccessfullyTwoTest() {
        ProductCreateDto dto = ProductCreateDto.builder()
                .description("Test Description")
                .price(BigDecimal.valueOf(999.00))
                .currency(CurrencyCode.RUB)
                .active(true)
                .build();

        webTestClient.post()
                .uri(CREATE_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void updateProductSuccessfullyTest() {
        ProductUpdateDto dto = ProductUpdateDto.builder()
                .price(BigDecimal.valueOf(1000))
                .currency(CurrencyCode.RUB)
                .active(true)
                .build();

        webTestClient.patch()
                .uri(BASE_URL + guid)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.price").isEqualTo(dto.price())
                .jsonPath("$.currency").isEqualTo(dto.currency())
                .jsonPath("$.active").isEqualTo(dto.active());
    }

    @Test
    void updateProductUnSuccessfullyOneTest() {
        ProductUpdateDto dto = ProductUpdateDto.builder()
                .build();

        webTestClient.patch()
                .uri(BASE_URL + guid)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void updateProductUnSuccessfullyTwoTest() {
        ProductUpdateDto dto = ProductUpdateDto.builder()
                .price(BigDecimal.valueOf(1000))
                .currency(CurrencyCode.RUB)
                .active(true)
                .build();

        webTestClient.patch()
                .uri(BASE_URL + "asdasdasd")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
