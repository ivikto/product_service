package com.iprody.crm.product_service.mapper;

import com.iprody.crm.product_service.dto.DiscountCreateDto;
import com.iprody.crm.product_service.dto.DiscountDto;
import com.iprody.crm.product_service.entity.Discount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct Mapper.
 */
@Mapper(componentModel = "spring")
public interface DiscountMapper {

    /**
     * Map Discount to DiscountDto.
     */
    DiscountDto discountTodiscountDto(Discount discount);

    // Discount discountDtoToDiscount(DiscountDto discountDto); // Disabled for time

    /**
     * Map DiscountCreateDto to Discount.
     */
    @Mapping(target = "guid", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "productIds", ignore = true)
    Discount discountCreateDtoToDiscount(DiscountCreateDto dto);
}
