package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.ProductDto;
import com.E_Ticaret.App.dto.ProductDtoIU;
import com.E_Ticaret.App.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping(path="/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping()
    public ProductDto saveProduct(@Valid @RequestBody ProductDtoIU productDtoIU){
        return productService.saveProduct(productDtoIU);
    }

    @GetMapping("/{id}")
    public ProductDto getProductById(@PathVariable("id")String id){

        return productService.getProductById(id);
    }

    @DeleteMapping("/{id}")
    public ProductDto deleteProductById(@PathVariable("id") String id){

        return productService.deleteProductById(id);
    }

    @PutMapping("/{id}")
    public ProductDto updateProductById(@PathVariable("id") String id,@Valid @RequestBody ProductDtoIU productDtoIU){
        return productService.updateProductById(id,productDtoIU);
    }

    @GetMapping
    public Page<ProductDto> getAllProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return productService.getAllProducts(keyword, categoryId, minPrice, maxPrice, page, size);
    }

}

