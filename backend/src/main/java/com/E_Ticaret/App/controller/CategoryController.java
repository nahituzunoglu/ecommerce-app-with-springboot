package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.CategoryDto;
import com.E_Ticaret.App.dto.CategoryDtoIU;
import com.E_Ticaret.App.entity.CategoryEntity;
import com.E_Ticaret.App.mapper.CategoryMapper;
import com.E_Ticaret.App.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/categories")
public class CategoryController {
    private final CategoryService categoryService;


    @PostMapping()
    public CategoryDto createCategory(@Valid @RequestBody CategoryDtoIU categoryDtoIU){
      return categoryService.createCategory(categoryDtoIU);
    }

    @GetMapping
    public List<CategoryDto> getAllCategories(){
        return categoryService.getAllCategories();
    }
}
