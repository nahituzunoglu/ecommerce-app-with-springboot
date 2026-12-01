package com.E_Ticaret.App.repository;

import com.E_Ticaret.App.entity.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<CartEntity,String> {

    // Müşterinin veritabanında kayıtlı bir alışveriş arabası var mı diye bakar
    Optional<CartEntity> findByUserId(String userId);
}
