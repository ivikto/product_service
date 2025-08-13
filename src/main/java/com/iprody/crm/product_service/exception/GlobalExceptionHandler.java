package com.iprody.crm.product_service.exception;

import com.iprody.crm.product_service.dto.ErrorResponseDto;
import javassist.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerErrorException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Global exception handler
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Not found
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(NotFoundException ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
    }
    /**
     * Bad request
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponseDto> handleBadRequest(BadRequestException ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange);
    }
    /**
     * Discount create exception
     */
    @ExceptionHandler(DiscountCreateException.class)
    public ResponseEntity<ErrorResponseDto> handleDiscountCreateException(DiscountCreateException ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), exchange);
    }
    /**
     * Product create exception
     */
    @ExceptionHandler(ProductCreateException.class)
    public ResponseEntity<ErrorResponseDto> handleProductCreateException(ProductCreateException ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), exchange);
    }
    /**
     * Product not found exception
     */
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleProductNotFoundException(ProductNotFoundException ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
    }
    /**
     * Product not found exception
     */
    @ExceptionHandler(DiscountNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleDiscountNotFoundException(DiscountNotFoundException ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
    }
    /**
     * Server error
     */
    @ExceptionHandler(ServerErrorException.class)
    public ResponseEntity<ErrorResponseDto> handleServerError(
            ServerErrorException ex,
            ServerWebExchange exchange
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Неверный формат параметра: " + ex.getMessage(), exchange);
    }
    /**
     * Illegal argument
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleBadRequest(IllegalArgumentException ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange);
    }
    /**
     * Exception
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneric(Exception ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), exchange);
    }
    /**
     * Other error's
     */
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponseDto> handleAllOtherErrors(Throwable ex, ServerWebExchange exchange) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), exchange);
    }
    /**
     * Web Exchange Bind Exception
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(
            WebExchangeBindException ex, ServerWebExchange exchange) {

        String message = ex.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        log.error("Ошибка при создании Product: {}",message);

        return buildResponse(HttpStatus.BAD_REQUEST, message, exchange);
    }
    /**
     * Web Exchange Bind Exception
     */
    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponseDto> handleMissingRequestBody(
            ServerWebExchange exchange) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Тело запроса отсутствует или некорректно", exchange);
    }
    /**
     * Build response (ErrorResponseDto)
     */
    private ResponseEntity<ErrorResponseDto> buildResponse(HttpStatus status, String message, ServerWebExchange exchange) {
        return ResponseEntity.status(status).body(new ErrorResponseDto(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                exchange.getRequest().getPath().value()
        ));
    }
}
