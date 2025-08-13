package com.iprody.crm.product_service.mapper;

import com.iprody.crm.product_service.dto.ProductCreateDto;
import com.iprody.crm.product_service.dto.ProductDto;
import com.iprody.crm.product_service.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct Mapper.
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    /**
     * Map product to productDto.
     */
    @Mapping(target = "discountList", ignore = true)
    ProductDto productToProductDto(Product product);

    //Product productDtoToProduct(ProductDto productDto); // Disabled for time
    /**
     * Map productCreateDto to product.
     */
    @Mapping(target = "guid", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product productCreateDtoToProduct(ProductCreateDto productCreateDto);
}
