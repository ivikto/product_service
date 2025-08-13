package com.iprody.crm.product_service.util;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;

/**
 * Validation for empty request body - { } for product/{guid} patch method.
 */
public final class AtLeastOneFieldNotNullValidator implements ConstraintValidator<OneFieldNotNull, Object> {
    @Override
    public boolean isValid(Object dto, ConstraintValidatorContext context) {
        if (dto == null) {
            return false;
        }

        for (Field field : dto.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (field.get(dto) != null) {
                    return true;
                }
            } catch (IllegalAccessException e) {

            }
        }
        return false;
    }
}
