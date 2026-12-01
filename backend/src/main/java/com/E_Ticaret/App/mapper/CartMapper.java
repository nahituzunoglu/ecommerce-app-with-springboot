package com.E_Ticaret.App.mapper;

import com.E_Ticaret.App.dto.CartDto;
import com.E_Ticaret.App.dto.CartItemDto;
import com.E_Ticaret.App.entity.CartEntity;
import com.E_Ticaret.App.entity.CartItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(source = "user.id", target = "userId")
    CartDto toDto(CartEntity cartEntity);

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "product.price", target = "unitPrice")
    @Mapping(target = "subTotal", expression = "java(cartItemEntity.getProduct().getPrice().multiply(new java.math.BigDecimal(cartItemEntity.getQuantity())))")
    CartItemDto toItemDto(CartItemEntity cartItemEntity);
}