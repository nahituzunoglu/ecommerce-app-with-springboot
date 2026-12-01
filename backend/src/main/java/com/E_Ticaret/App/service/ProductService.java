package com.E_Ticaret.App.service;

import com.E_Ticaret.App.dto.ProductDto;
import com.E_Ticaret.App.dto.ProductDtoIU;
import com.E_Ticaret.App.entity.CategoryEntity;
import com.E_Ticaret.App.entity.ProductEntity;
import com.E_Ticaret.App.exception.BaseException;
import com.E_Ticaret.App.exception.ErrorMessage;
import com.E_Ticaret.App.exception.MessageType;
import com.E_Ticaret.App.mapper.ProductMapper;
import com.E_Ticaret.App.repository.CategoryRepository;
import com.E_Ticaret.App.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;

    public ProductDto saveProduct(ProductDtoIU productDtoIU){
        CategoryEntity category = categoryRepository.findById(productDtoIU.getCategoryId())
                .orElseThrow(()-> new RuntimeException("Kategori bulunamadı : "+productDtoIU.getCategoryId()));

        ProductEntity product = productMapper.toEntity(productDtoIU);
        product.setCategory(category);

        ProductEntity saved = productRepository.save(product);
        return productMapper.toDto(saved);
    }

    public ProductDto getProductById(String id){
        Optional<ProductEntity> product = productRepository.findById(id);
        if(product.isEmpty()){
            throw new BaseException(MessageType.NO_RECORD_EXIST, id); //ÇALIŞ EXCEPTION KISMINA
        }
        return productMapper.toDto(product.orElse(null));
    }

    public ProductDto deleteProductById(String id){
        Optional<ProductEntity> productOptional = productRepository.findById(id);
        if(productOptional.isEmpty()){
            throw new BaseException(MessageType.NO_RECORD_EXIST, id);
        }
        ProductEntity product = productOptional.get();
        productRepository.delete(product);
        return  productMapper.toDto(product);
    }

    public ProductDto updateProductById(String id, ProductDtoIU productDtoIU) {
        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST, id));

        CategoryEntity category = categoryRepository.findById(productDtoIU.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Kategori bulunamadı : " + productDtoIU.getCategoryId()));

        product.setName(productDtoIU.getName());
        product.setPrice(productDtoIU.getPrice());
        product.setStockQuantity(productDtoIU.getStockQuantity());
        product.setCategory(category);
        product.setImageUrl(productDtoIU.getImageUrl());

        ProductEntity updated = productRepository.save(product);
        return productMapper.toDto(updated);
    }

    public Page<ProductDto> getAllProducts(String keyword, String categoryId,
                                           BigDecimal minPrice, BigDecimal maxPrice,
                                           int page, int size) {
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        Pageable pageable = PageRequest.of(page, size);

        return productRepository
                .search(cleanKeyword, categoryId, minPrice, maxPrice, pageable)
                .map(productMapper::toDto);
    }//buraya biraz calış




}
