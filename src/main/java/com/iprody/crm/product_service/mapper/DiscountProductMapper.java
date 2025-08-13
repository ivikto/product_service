package com.iprody.crm.product_service.mapper;

import com.iprody.crm.product_service.dto.DiscountProductDto;
import com.iprody.crm.product_service.entity.DiscountProduct;
import org.mapstruct.Mapper;

/**
 * MapStruct Mapper.
 */
@Mapper(componentModel = "spring")
public interface DiscountProductMapper {

    /**
     * Map DiscountProduct to DiscountProductDto.
     */
    DiscountProductDto discountProductToDiscountProductDto(DiscountProduct discountProduct);

}
