package com.E_Ticaret.App.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cart_items")
public class CartItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "cart_item_id")
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private String id;

    //hangi alışveriş arabasına ait?
    @ManyToOne
    @JoinColumn(name = "cart_id")
    private CartEntity cart;

    //arabaya hangi ürünleri koyduk??
    @ManyToOne
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    //kaç tane koyduk?
    @Column(name = "quantity")
    private  Integer quantity;

}
