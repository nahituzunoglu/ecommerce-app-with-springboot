package com.E_Ticaret.App.dto;

import com.E_Ticaret.App.entity.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderDto {
    private String id;
    private BigDecimal totalPrice;
    private LocalDateTime orderDate;
    // Sifresi tcc si gizlenmis
    private UserDto user;

    private OrderStatus orderStatus;
    private List<OrderItemDto> orderItems;

    private String shippingAddress;
}
