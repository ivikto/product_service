package com.iprody.crm.product_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Discount not fount exception.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public final class DiscountNotFoundException extends RuntimeException {
    /**
     * Exception.
     */
    public DiscountNotFoundException(String message) {
        super(message);
    }
}
