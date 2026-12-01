package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.CartDto;
import com.E_Ticaret.App.dto.CartDtoIU;
import com.E_Ticaret.App.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carts")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartDto> addToCart(@Valid @RequestBody CartDtoIU cartDtoIU,
                                             Authentication authentication) {
        CartDto updatedCart = cartService.addToCart(authentication.getName(), cartDtoIU);
        return ResponseEntity.ok(updatedCart);
    }

    @GetMapping("/me")
    public ResponseEntity<CartDto> getMyCart(Authentication authentication) {
        return ResponseEntity.ok(cartService.getCartByEmail(authentication.getName()));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<CartDto> removeItemFromCart(@PathVariable String productId,
                                                      Authentication authentication) {
        return ResponseEntity.ok(cartService.removeItemFromCart(authentication.getName(), productId));
    }
}
