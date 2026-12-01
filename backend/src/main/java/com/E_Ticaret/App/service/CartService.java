package com.E_Ticaret.App.service;

import com.E_Ticaret.App.dto.CartDto;
import com.E_Ticaret.App.dto.CartDtoIU;
import com.E_Ticaret.App.entity.CartEntity;
import com.E_Ticaret.App.entity.CartItemEntity;
import com.E_Ticaret.App.entity.ProductEntity;
import com.E_Ticaret.App.entity.UserEntity;
import com.E_Ticaret.App.exception.BaseException;
import com.E_Ticaret.App.exception.MessageType;
import com.E_Ticaret.App.mapper.CartMapper;
import com.E_Ticaret.App.repository.CartRepository;
import com.E_Ticaret.App.repository.ProductRepository;
import com.E_Ticaret.App.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;

    @Transactional
    public CartDto addToCart(String email, CartDtoIU cartDtoIU) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST,"Kullanıcı : "+email));

        ProductEntity product = productRepository.findById(cartDtoIU.getProductId())
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST,"Ürün: "+cartDtoIU.getProductId()));

        CartEntity cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    CartEntity newCart = new CartEntity();
                    newCart.setUser(user);
                    return newCart;
                });

        CartItemEntity existingItem = null;
        for (CartItemEntity item: cart.getItems()){
            if(item.getProduct().getId().equals(product.getId())){
                existingItem=item;
                break;
            }
        }

        if(existingItem !=null){
            int newQuantity = existingItem.getQuantity() + cartDtoIU.getQuantity();
            if(product.getStockQuantity()<newQuantity){
                throw new BaseException(MessageType.INSUFFICIENT_STOCK,product.getName());
            }
            existingItem.setQuantity(newQuantity);
        }
        else {
            if (product.getStockQuantity()<cartDtoIU.getQuantity()){
                throw new BaseException(MessageType.INSUFFICIENT_STOCK,product.getName());
            }
            CartItemEntity newItem = new CartItemEntity();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(cartDtoIU.getQuantity());

            cart.getItems().add(newItem);
        }
        recalculateCartTotal(cart);

        CartEntity savedCart=cartRepository.save(cart);
        return cartMapper.toDto(savedCart);
    }

    public CartDto getCartByEmail(String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST,"Kullanıcı: "+email));

        CartEntity cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST,"Sepet"));

        recalculateCartTotal(cart);
        return cartMapper.toDto(cart);
    }

    @Transactional
    public CartDto removeItemFromCart(String email, String productId) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST,"Kullanıcı: "+email));

        CartEntity cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST,"Sepet"));

        cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));
        recalculateCartTotal(cart);

        CartEntity savedCart = cartRepository.save(cart);
        return cartMapper.toDto(savedCart);
    }

    private void recalculateCartTotal(CartEntity cart){
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemEntity item : cart.getItems()){
            BigDecimal itemTotal= item.getProduct().getPrice().multiply(new BigDecimal(item.getQuantity()));
            total=total.add(itemTotal);
        }
        cart.setTotalPrice(total);
    }



}
