package com.E_Ticaret.App.service;

import com.E_Ticaret.App.dto.OrderDto;
import com.E_Ticaret.App.dto.OrderDtoIU;
import com.E_Ticaret.App.dto.OrderItemDtoIU;
import com.E_Ticaret.App.dto.PaymentDtoIU;
import com.E_Ticaret.App.entity.*;
import com.E_Ticaret.App.entity.enums.OrderStatus;
import com.E_Ticaret.App.exception.BaseException;
import com.E_Ticaret.App.exception.MessageType;
import com.E_Ticaret.App.mapper.OrderMapper;
import com.E_Ticaret.App.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository; // Kullanıcıyı doğrulamak için şart!
    private final OrderMapper orderMapper;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final PaymentService paymentService;

    public List<OrderDto> getOrdersByEmail(String email){
        UserEntity user = userRepository.findByEmail(email).orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,"Kullanıcı : "+ email));

        List<OrderEntity> orders = orderRepository.findByUserId(user.getId());
        return orderMapper.toDtoList(orders);
    }

    @Transactional//bu müşteri ve kendimizi korumak için meesela elektirik giderse falan rollback atıyor''''
    public OrderDto cancelOrder(String orderId,String email){
        OrderEntity order = orderRepository.findById(orderId).orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,"Sipariş : "+orderId));

        if (!order.getUser().getEmail().equals(email)){
            throw new BaseException(MessageType.FORBIDDEN_ACTION);
        }


        if(order.getOrderStatus() == OrderStatus.CANCELLED){
            throw new BaseException(MessageType.ALREADY_CANCELLED);
        }

        if (order.getOrderStatus() == OrderStatus.SHIPPED || order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new BaseException(MessageType.FORBIDDEN_ACTION);
        }
        for (OrderItemEntity item : order.getOrderItems()) {
            ProductEntity product = item.getProductEntity();

            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        OrderEntity updatedOrder = orderRepository.save(order);

        return orderMapper.toDto(updatedOrder);
    }

    @Transactional //Checkoutu kontrol et sonrasında unutmaaa sakın
    public OrderDto checkout(String email, String addressId) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST, "Kullanıcı: " + email));


        AddressEntity address = addressRepository.findById(addressId)
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST, "Adres: " + addressId));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new BaseException(MessageType.FORBIDDEN_ACTION);
        }

        CartEntity cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BaseException(MessageType.NO_RECORD_EXIST, "Sepet"));

        if (cart.getItems().isEmpty()) {
            throw new BaseException(MessageType.EMPTY_CART);
        }

        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setUser(user);
        orderEntity.setOrderDate(LocalDateTime.now());
        orderEntity.setOrderStatus(OrderStatus.PENDING_PAYMENT);


        orderEntity.setShippingAddress(
                address.getTitle() + " - " + address.getFullAddress() + ", "
                        + address.getDistrict() + "/" + address.getCity() + " - Tel: " + address.getPhone());

        BigDecimal totalOrderPrice = BigDecimal.ZERO;
        List<OrderItemEntity> orderItems = new ArrayList<>();

        for (CartItemEntity cartItem : cart.getItems()) {
            ProductEntity product = cartItem.getProduct();

            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new BaseException(MessageType.INSUFFICIENT_STOCK, product.getName());
            }

            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setProductEntity(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setOrder(orderEntity);

            BigDecimal lineTotal = product.getPrice().multiply(new BigDecimal(cartItem.getQuantity()));
            totalOrderPrice = totalOrderPrice.add(lineTotal);
            orderItems.add(orderItem);
        }
        orderEntity.setOrderItems(orderItems);
        orderEntity.setTotalPrice(totalOrderPrice);

        OrderEntity savedOrder = orderRepository.save(orderEntity);

        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(cart);

        return orderMapper.toDto(savedOrder);
    }

    @Transactional
    public OrderDto payOrder(String orderId, String email, PaymentDtoIU paymentDtoIU){
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,"Sipariş: "+ orderId));

        if (!order.getUser().getEmail().equals(email)){
            throw new BaseException(MessageType.FORBIDDEN_ACTION);
        }

        if (order.getOrderStatus() != OrderStatus.PENDING_PAYMENT){
            throw new BaseException(MessageType.INVALID_ORDER_STATUS);
        }

        boolean success = paymentService.charge(paymentDtoIU.getCardNumber(),order.getTotalPrice());
        if (!success){
            throw new BaseException(MessageType.PAYMENT_FAILED);
        }

        order.setOrderStatus(OrderStatus.PAID);
        return orderMapper.toDto(orderRepository.save(order));
    }

    public List<OrderDto> getAllOrders(){
        return orderMapper.toDtoList(orderRepository.findAll());
    }

    @Transactional
    public OrderDto updateOrderStatus(String orderId,OrderStatus newStatus){
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(()->new BaseException(MessageType.NO_RECORD_EXIST,"Sipariş : "+ orderId));

        OrderStatus current = order.getOrderStatus();

        boolean valid =(current == OrderStatus.PAID && newStatus == OrderStatus.SHIPPED) ||
                (current == OrderStatus.SHIPPED && newStatus == OrderStatus.DELIVERED);

        if (!valid) {
            throw new BaseException(MessageType.INVALID_ORDER_STATUS,
                    current + " -> " + newStatus);
        }

        order.setOrderStatus(newStatus);
        return orderMapper.toDto(orderRepository.save(order));
    }



}