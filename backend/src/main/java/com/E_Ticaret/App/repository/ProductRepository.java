package com.E_Ticaret.App.repository;

import com.E_Ticaret.App.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, String> {//buraya ne gelecek ?
//List<ProductEntity>findByCategoryId(String categoryId);
//List<ProductEntity>findByNameContainingIgnoreCase(String name);
    Page<ProductEntity> findByCategoryId(String categoryId, Pageable pageable);
    Page<ProductEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);


//buraya dönelim tekrar
    @Query("""
    SELECT p FROM ProductEntity p
    LEFT JOIN p.category c
    WHERE (:keyword IS NULL
            OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
      AND (:categoryId IS NULL OR c.id = :categoryId)
      AND (:minPrice IS NULL OR p.price >= :minPrice)
      AND (:maxPrice IS NULL OR p.price <= :maxPrice)
    """)
    Page<ProductEntity> search(@Param("keyword") String keyword,
                               @Param("categoryId") String categoryId,
                               @Param("minPrice") BigDecimal minPrice,
                               @Param("maxPrice") BigDecimal maxPrice,
                               Pageable pageable);
}
