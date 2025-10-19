package com.ironman.product.repository.jpa;

import com.ironman.product.model.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepositoryJpa extends JpaRepository<Category, Integer> {
}
