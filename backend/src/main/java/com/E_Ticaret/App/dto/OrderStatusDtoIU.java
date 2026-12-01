package com.E_Ticaret.App.dto;

import com.E_Ticaret.App.entity.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderStatusDtoIU {
    @NotNull
    private OrderStatus status;
}
