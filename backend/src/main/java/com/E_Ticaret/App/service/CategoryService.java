package com.E_Ticaret.App.service;

import com.E_Ticaret.App.dto.CategoryDto;
import com.E_Ticaret.App.dto.CategoryDtoIU;
import com.E_Ticaret.App.entity.CategoryEntity;
import com.E_Ticaret.App.mapper.CategoryMapper;
import com.E_Ticaret.App.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryDto createCategory(@RequestBody CategoryDtoIU categoryDtoIU){
        CategoryEntity categoryEntity = categoryMapper.toEntity(categoryDtoIU);
        CategoryEntity saved = categoryRepository.save(categoryEntity);

        return categoryMapper.toDto(saved);
    }

    public List<CategoryDto> getAllCategories(){
        List<CategoryEntity> categoryEntities = categoryRepository.findAll();
        return categoryMapper.toDtoList(categoryEntities);
    }
}
