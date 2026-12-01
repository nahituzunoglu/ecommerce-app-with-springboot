package com.E_Ticaret.App.entity;

import com.E_Ticaret.App.entity.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private BigDecimal totalPrice;

    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING) //Java normalde veritabanına Enum kaydederken kelimeyi değil sıra numarasını (0, 1) yazar. Yarın veritabanı tablosunu açtığında 0 görüp "Bu neydi?" diye düşünmemen için bu anotasyonu ekliyoruz.
    @Column(name = "status")
    private OrderStatus orderStatus;

    //bir kullanıcının birden çok orderi olabilir.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> orderItems = new ArrayList<>();

    @Column(name = "shipping_address",length = 500)
    private String shippingAddress;

}
