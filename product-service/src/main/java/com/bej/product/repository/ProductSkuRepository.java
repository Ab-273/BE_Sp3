package com.bej.product.repository;

import com.bej.product.entity.ProductSku;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProductSkuRepository extends JpaRepository<ProductSku, String> {
    List<ProductSku> findAllByProductId(String productId);
    List<ProductSku> findAllByProductIdIn(Collection<String> productIds);
    List<ProductSku> findAllByIdIn(Collection<String> ids);
    void deleteAllByProductId(String productId);
}
