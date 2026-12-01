package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.CheckoutDtoIU;
import com.E_Ticaret.App.dto.OrderDto;
import com.E_Ticaret.App.dto.OrderDtoIU;
import com.E_Ticaret.App.dto.PaymentDtoIU;
import com.E_Ticaret.App.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @GetMapping(path = "/me")
    public ResponseEntity<List<OrderDto>> getMyOrders(Authentication authentication){
        List<OrderDto> userOrders= orderService.getOrdersByEmail(authentication.getName());
        return ResponseEntity.ok(userOrders);

    }

    @PutMapping("{orderId}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(@PathVariable String orderId,Authentication authentication){
        OrderDto cancelledOrder = orderService.cancelOrder(orderId,authentication.getName());
        return ResponseEntity.ok(cancelledOrder);
    }
    @PostMapping("/checkout")
    public ResponseEntity<OrderDto> checkout(@Valid @RequestBody CheckoutDtoIU checkoutDtoIU
            , Authentication authentication) {
        return ResponseEntity.ok(orderService.checkout(authentication.getName(),checkoutDtoIU.getAddressId()));
    }

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<OrderDto> payOrder(@PathVariable String orderId,
                                             @Valid @RequestBody PaymentDtoIU paymentDtoIU,
                                             Authentication authentication){
        return ResponseEntity.ok(orderService.payOrder(orderId,authentication.getName(),paymentDtoIU));
    }

}
