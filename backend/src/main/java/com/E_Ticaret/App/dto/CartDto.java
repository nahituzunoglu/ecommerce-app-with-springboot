package com.E_Ticaret.App.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CartDto {
    private String id;
    private String userId;
    private List<CartItemDto> items;
    private BigDecimal totalPrice;
}
