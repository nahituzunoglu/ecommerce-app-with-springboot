package com.E_Ticaret.App.dto;

import lombok.Getter;
import lombok.Setter;


import java.util.List;

@Getter
@Setter
public class OrderDtoIU {

    private  String userId;
    private List<OrderItemDtoIU> orderItems ;
}
