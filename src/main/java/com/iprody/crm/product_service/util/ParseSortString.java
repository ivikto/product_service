package com.iprody.crm.product_service.util;

import com.iprody.crm.product_service.model.ProductFilter;
import org.springframework.data.domain.Sort;

/**
 * Parse sort string for product/retAll endpoint.
 */
public class ParseSortString {

    /**
     * Parse sort string.
     */
    public static Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String property = parts[0];
        if (!ProductFilter.contains(property)) {
            property = "created_at";
        }
        Sort.Direction direction = parts.length > 1 && parts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }
}
