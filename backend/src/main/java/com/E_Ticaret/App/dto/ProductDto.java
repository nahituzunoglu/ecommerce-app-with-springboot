package com.E_Ticaret.App.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {

    private String id;
    private String name;
    private BigDecimal price;
    private Integer stockQuantity;
    private String categoryId;
    private String categoryName;
    private String imageUrl;
}
