package com.E_Ticaret.App.mapper;

import com.E_Ticaret.App.dto.ProductDto;
import com.E_Ticaret.App.dto.ProductDtoIU;
import com.E_Ticaret.App.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    ProductDto toDto(ProductEntity productEntity);

    @Mapping(target = "category", ignore = true)
    ProductEntity toEntity(ProductDtoIU productDtoIU);

    List<ProductDto> toDtoList(List<ProductEntity> productEntities);
}