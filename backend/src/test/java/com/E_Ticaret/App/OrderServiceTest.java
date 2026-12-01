package com.E_Ticaret.App;

import com.E_Ticaret.App.entity.*;
import com.E_Ticaret.App.exception.BaseException;
import com.E_Ticaret.App.exception.MessageType;
import com.E_Ticaret.App.mapper.OrderMapper;
import com.E_Ticaret.App.repository.*;
import com.E_Ticaret.App.service.OrderService;
import com.E_Ticaret.App.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;
    @Mock private OrderMapper orderMapper;
    @Mock private ProductRepository productRepository;
    @Mock private CartRepository cartRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private PaymentService paymentService;

    @InjectMocks private OrderService orderService;

    @Test
    void checkout_bosSepet_emptyCartHatasiFirlatir() {
        // Arrange
        UserEntity user = new UserEntity();
        user.setId("u1");
        user.setEmail("ali@test.com");

        AddressEntity address = new AddressEntity();
        address.setUser(user);

        CartEntity cart = new CartEntity();

        when(userRepository.findByEmail("ali@test.com")).thenReturn(Optional.of(user));
        when(addressRepository.findById("a1")).thenReturn(Optional.of(address));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));

        // Act + Assert
        BaseException ex = assertThrows(BaseException.class,
                () -> orderService.checkout("ali@test.com", "a1"));

        assertEquals(MessageType.EMPTY_CART, ex.getMessageType());
    }
}