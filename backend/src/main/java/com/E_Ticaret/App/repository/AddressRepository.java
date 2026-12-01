package com.E_Ticaret.App.repository;

import com.E_Ticaret.App.entity.AddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressRepository extends JpaRepository<AddressEntity,String> {
    List<AddressEntity> findByUserId(String userId);
}
