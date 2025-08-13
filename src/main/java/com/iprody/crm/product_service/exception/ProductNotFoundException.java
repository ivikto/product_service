package com.iprody.crm.product_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Product not found exception.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public final class ProductNotFoundException extends RuntimeException {
    /**
     * Exception.
     */
    public ProductNotFoundException(String message) {
        super(message);
    }
}
