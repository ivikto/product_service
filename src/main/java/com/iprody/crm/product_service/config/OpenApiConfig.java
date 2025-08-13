package com.iprody.crm.product_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenApiConfig for Swagger.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Swagger info.
     */
    @Bean
    public OpenAPI productServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Product Service API")
                        .description("Документация для ProductService")
                        .version("1.0.0")
                        .contact(new Contact().name("Ivikto").email("i.zhabchenko@yandex.ru")));
    }
}
