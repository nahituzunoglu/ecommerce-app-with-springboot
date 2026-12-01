package com.E_Ticaret.App.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "carts")
public class CartEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column (name ="cart_id")
    private String id;

    //her kullanıcının 1 tane sepeti olabilir oy uzden one to one kullancam
    @OneToOne
    @JoinColumn(name = "user_id",unique = true)
    private UserEntity user;

    //sepetin icindeki ürünler
    @OneToMany(mappedBy = "cart",cascade = CascadeType.ALL,orphanRemoval = true)//orphanRemoval : Müşteri sepetinden bir ürünü sildiğinde biz onu Java'daki items listesinden çıkaracağız
    private List<CartItemEntity> items = new ArrayList<>();

    @Column(name = "total_price")
    private BigDecimal totalPrice =BigDecimal.ZERO;
}
