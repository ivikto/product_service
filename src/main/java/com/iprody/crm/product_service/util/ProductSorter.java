package com.iprody.crm.product_service.util;

import com.iprody.crm.product_service.dto.DiscountDto;
import com.iprody.crm.product_service.dto.ProductDto;
import org.springframework.data.domain.Sort;
import reactor.core.publisher.Flux;

import java.util.Optional;

public final class ProductSorter {

    private ProductSorter() {
    }

    /**
     * Sort products by discount field - value
     */
    public static Flux<ProductDto> sortProductsByDiscount(Flux<ProductDto> products, Sort sort) {
        Optional<Sort.Order> discountSort = sort.stream()
                .filter(order -> order.getProperty().toLowerCase().startsWith("discount"))
                .findFirst();
        boolean descending = discountSort.get().isDescending();

        return products.sort((productOne, productTwo) -> {
            int discountOne = productOne.getDiscountList().stream()
                    .mapToInt(DiscountDto::getValue)
                    .findFirst()
                    .orElse(0);
            int discountTwo = productTwo.getDiscountList().stream()
                    .mapToInt(DiscountDto::getValue)
                    .findFirst()
                    .orElse(0);
            return descending
                    ? Integer.compare(discountTwo, discountOne)
                    : Integer.compare(discountOne, discountTwo);
        });
    }
}
