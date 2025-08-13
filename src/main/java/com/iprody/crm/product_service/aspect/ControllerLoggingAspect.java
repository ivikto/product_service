package com.iprody.crm.product_service.aspect;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ControllerLoggingAspect {

    private final Tracer tracer;

    /**
     * Controller Logging Aspect
     */
    @Around("execution(* com.iprody.crm.product_service.controller..*(..))")
    public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();
        log.info("Entering: {} with args {}", methodName, Arrays.toString(args));
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        if (result instanceof Mono<?>) {
            return ((Mono<?>) result)
                    .flatMap(body -> withTraceId(() -> {
                        long duration = System.currentTimeMillis() - start;
                        log.info("Completed: {} in {} ms, body: {}", methodName, duration, body);
                    }).thenReturn(body));
        }

        if (result instanceof Flux<?>) {
            return ((Flux<?>) result)
                    .flatMap(body -> withTraceId(() -> {
                        long duration = System.currentTimeMillis() - start;
                        log.info("Streaming: {} in {} ms, element: {}", methodName, duration, body);
                    }).thenReturn(body));
        }

        putTraceIdToMdc();
        long duration = System.currentTimeMillis() - start;
        log.info("Completed: {} in {} ms, return: {}", methodName, duration, result);
        MDC.clear();
        return result;
    }

    /**
     * Добавляет traceId из текущего активного span в MDC,
     * если активный span присутствует в Tracer (ThreadLocal).
     *
     * Используется в синхронных или не-реактивных частях кода,
     * где доступен Tracer.currentSpan().
     */
    private void putTraceIdToMdc() {
        var span = tracer.currentSpan();
        if (span != null) {
            MDC.put("traceId", span.context().traceId());
        }
    }

    /**
     * Выполняет переданную задачу логирования (logTask) с корректной привязкой traceId в MDC,
     * извлекая текущий span из реактивного контекста (Reactor Context).
     *
     * Гарантирует корректное логирование traceId даже в асинхронных или многопоточных потоках WebFlux.
     *
     * @param logTask блок логики (например, log.info(...)), выполняемый внутри контекста с установленным traceId
     * @return Mono<Void> для интеграции в реактивную цепочку (flatMap/concatMap)
     */
    private Mono<Void> withTraceId(Runnable logTask) {
        return Mono.deferContextual(ctx -> {
            Span span = ctx.getOrDefault(Span.class, null);
            if (span != null) {
                MDC.put("traceId", span.context().traceId());
            }
            try {
                logTask.run();
            } finally {
                MDC.clear();
            }
            return Mono.empty();
        });
    }
}
