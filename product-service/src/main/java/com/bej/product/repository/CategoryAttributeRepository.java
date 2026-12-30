package com.bej.product.repository;

import com.bej.product.entity.CategoryAttribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryAttributeRepository extends JpaRepository<CategoryAttribute, Long> {
    List<CategoryAttribute> findAllByCategoryIdOrderBySortOrderAsc(Long categoryId);
}
