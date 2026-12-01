package com.E_Ticaret.App.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderItemDto {
    private String id;
    private Integer quantity;
    private BigDecimal unitPrice;
    private String productId;
}
