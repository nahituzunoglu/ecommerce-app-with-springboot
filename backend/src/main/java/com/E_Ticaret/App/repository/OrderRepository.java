package com.E_Ticaret.App.repository;

import com.E_Ticaret.App.entity.OrderEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity,String> {

List<OrderEntity> findByUserId(String id);
}
