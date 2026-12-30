package com.bej.product.repository;

import com.bej.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String> {
    boolean existsBySlug(String slug);
    Optional<Product> findBySlug(String slug);
    Page<Product> findByStatus(String status, Pageable pageable);
    Page<Product> findByStatusAndCategoryPathStartingWith(String status, String categoryPathPrefix, Pageable pageable);
}
