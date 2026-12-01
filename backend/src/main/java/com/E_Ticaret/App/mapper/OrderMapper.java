package com.E_Ticaret.App.mapper;

import com.E_Ticaret.App.dto.OrderDto;
import com.E_Ticaret.App.dto.OrderDtoIU;
import com.E_Ticaret.App.dto.OrderItemDto;
import com.E_Ticaret.App.entity.OrderEntity;
import com.E_Ticaret.App.entity.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class}) //User nesnesi olduğu için gerekiyo orderEntity nin içinde!
public interface OrderMapper {
    //OrderEntity toEntity(OrderDtoIU orderDtoIU);

    OrderDto toDto(OrderEntity orderEntity);
    List<OrderDto> toDtoList(List<OrderEntity> orderEntities);
    // Satırı DTO'ya çevirirken, ProductEntity'nin içindeki ID'yi alıp productId'ye koyar.)
    @Mapping(source = "productEntity.id",target = "productId")
    OrderItemDto toOrderItemDto(OrderItemEntity orderItemEntity);
}
