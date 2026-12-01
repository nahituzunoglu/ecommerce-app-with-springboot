package com.E_Ticaret.App.repository;

import com.E_Ticaret.App.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<CategoryEntity,String> {
}
