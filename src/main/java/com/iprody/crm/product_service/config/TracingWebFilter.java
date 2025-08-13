package com.iprody.crm.product_service.config;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Configuration
@RequiredArgsConstructor
public class TracingWebFilter implements WebFilter {

    private final Tracer tracer;

    /**
     * Web filter for trace
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        Span newSpan = tracer.nextSpan().name(exchange.getRequest().getMethod().name() + " " + exchange.getRequest().getPath());
        return chain.filter(exchange)
                .contextWrite(ctx -> ctx.put(Span.class, newSpan))
                .doOnSubscribe(s -> tracer.withSpan(newSpan.start()))
                .doFinally(signal -> {
                    newSpan.end();
                });
    }
}
