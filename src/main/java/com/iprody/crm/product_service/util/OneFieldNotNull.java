package com.iprody.crm.product_service.util;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validation for empty request body - { } for product/{guid patch method}.
 */
@Documented
@Constraint(validatedBy = AtLeastOneFieldNotNullValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface OneFieldNotNull {
    /**
     * Message.
     */
    String message() default "Хотя бы одно поле должно быть заполнено";
    /**
     * Groups.
     */
    Class<?>[] groups() default {};
    /**
     * Payload.
     */
    Class<? extends Payload>[] payload() default {};
}
