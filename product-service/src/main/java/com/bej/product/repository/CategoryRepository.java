package com.bej.product.repository;

import com.bej.product.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByStatusOrderBySortOrderAscIdAsc(String status);
    List<Category> findAllByParentIdOrderBySortOrderAsc(Long parentId);
    boolean existsBySlug(String slug);
}
