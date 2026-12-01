package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.OrderDto;
import com.E_Ticaret.App.dto.OrderStatusDtoIU;
import com.E_Ticaret.App.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {
    private final OrderService orderService;

    @GetMapping
    public List<OrderDto> getAllOrders(){
        return orderService.getAllOrders();
    }

    @PutMapping("/{id}/status")
    public OrderDto updateStatus(@PathVariable String id,
                                 @Valid @RequestBody OrderStatusDtoIU orderStatusDtoIU){
        return orderService.updateOrderStatus(id,orderStatusDtoIU.getStatus());
    }
}
