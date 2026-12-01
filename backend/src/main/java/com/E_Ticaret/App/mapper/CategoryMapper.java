package com.E_Ticaret.App.mapper;

import com.E_Ticaret.App.dto.CategoryDto;
import com.E_Ticaret.App.dto.CategoryDtoIU;
import com.E_Ticaret.App.entity.CategoryEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryDto toDto(CategoryEntity categoryEntity);
    CategoryEntity toEntity(CategoryDtoIU categoryDtoIU);
    List<CategoryDto> toDtoList(List<CategoryEntity> categoryEntities);
}
