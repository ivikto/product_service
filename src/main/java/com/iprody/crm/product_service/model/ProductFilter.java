package com.iprody.crm.product_service.model;

import java.util.Arrays;

/**
 * Product filters for sorting by product/getAll.
 */
public enum ProductFilter {
    DISCOUNT,
    PRICE;

    /**
     * For contains check.
     */
    public static boolean contains(String filterName) {
       return Arrays.stream(values())
               .anyMatch(s -> s.name().equalsIgnoreCase(filterName));
    }
}


