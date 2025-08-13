package com.iprody.crm.product_service.util;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.time.Duration;

@Component
public class KeycloakTestTokenProvider {

    private final String password;
    private final String clientId;
    private final String clientSecret;
    private final WebClient webClient;

    private static final int MAX_RETRY_ATTEMPTS = 10;
    private static final int RETRY_DELAY_SECONDS = 3;
    private static final int TIMEOUT_DELAY_SECONDS = 40;

    /**
     * Init fields by constructor.
     */
    public KeycloakTestTokenProvider(
            @Value("${keycloak.password}") String password,
            @Value("${keycloak.client-id}") String clientId,
            @Value("${keycloak.client-secret}") String clientSecret,
            @Value("${keycloak.auth-server-url}") String baseUrl
    ) {
        this.password = password;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Get access token for tests.
     */
    public String getAccessToken(String username) {
        return webClient.post()
                .uri("/realms/iprody/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("grant_type", "password")
                        .with("client_id", clientId)
                        .with("client_secret", clientSecret)
                        .with("username", username)
                        .with("password", password))
                .retrieve()
                .bodyToMono(TokenResponse.class)
                .map(TokenResponse::getAccessToken)
                .retryWhen(Retry.fixedDelay(MAX_RETRY_ATTEMPTS, Duration.ofSeconds(RETRY_DELAY_SECONDS)))
                .timeout(Duration.ofSeconds(TIMEOUT_DELAY_SECONDS))
                .block();
    }

    /**
     * Access token oauth2.
     */
    @Data
    private static class TokenResponse {
        @JsonProperty("access_token")
        private String accessToken;
    }
}
