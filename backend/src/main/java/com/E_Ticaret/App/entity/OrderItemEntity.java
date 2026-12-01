package com.E_Ticaret.App.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "order_items")
public class OrderItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private Integer quantity;
    private BigDecimal unitPrice;


    @ManyToOne(fetch = FetchType.LAZY) // Bu satır hangi ÜRÜNÜ temsil ediyor?
    @JoinColumn(name = "product_id")
    private ProductEntity productEntity;


    @ManyToOne(fetch = FetchType.LAZY) // Bu satır hangi SİPARİŞ FİŞİNE ait?
    @JoinColumn(name = "order_id")
    private OrderEntity order;
}
