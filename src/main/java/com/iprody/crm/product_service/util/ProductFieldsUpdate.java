package com.iprody.crm.product_service.util;

import com.iprody.crm.product_service.dto.ProductUpdateDto;
import com.iprody.crm.product_service.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class ProductFieldsUpdate {

    /**
     * Product fields update: price, currency, active, updatedAt
     */
    public Product updateFields(ProductUpdateDto dto, Product product) {
        if (dto.price() != null) {
            product.setPrice(dto.price());
        }
        if (dto.currency() != null) {
            product.setCurrency(dto.currency());
        }
        if (dto.active() != null) {
            product.setActive(dto.active());
        }
        product.setUpdatedAt(LocalDateTime.now());

        return product;

    }
}
