package com.E_Ticaret.App.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class ProductEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "product_id")
	@JdbcTypeCode(SqlTypes.VARCHAR) // EKLEDİĞİMİZ SATIR: UUID'yi veritabanına sorunsuz VARCHAR(36) olarak yazar
	private String id;

	@Column(name = "name")
	private String name;

	@Column(name= "price")
	private BigDecimal price;

	@Column(name = "stock_quantity")
	private Integer stockQuantity;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id")
	private CategoryEntity category;

	@Column(name = "image_url", length = 1000)
	private String imageUrl;

}
