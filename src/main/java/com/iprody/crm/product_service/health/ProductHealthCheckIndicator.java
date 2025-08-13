package com.iprody.crm.product_service.health;

import com.iprody.crm.product_service.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.AbstractReactiveHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;


/**
 * Custom product Health Indicator
 */
@Component("Product-service")
@RequiredArgsConstructor
public class ProductHealthCheckIndicator extends AbstractReactiveHealthIndicator {

    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    /**
     * Check for service Alive with DB request
     */
    @Override
    protected Mono<Health> doHealthCheck(Health.Builder builder) {
        return r2dbcEntityTemplate
                .select(Product.class)
                .first()
                .map(p -> builder.up().withDetail("postgres", "DB responded successfully").build())
                .switchIfEmpty(Mono.just(builder.up().withDetail("postgres", "No response from DB").build()))
                .onErrorResume(ex -> Mono.just(builder.down(ex).withDetail("error", ex.getMessage()).build()));
    }
}
