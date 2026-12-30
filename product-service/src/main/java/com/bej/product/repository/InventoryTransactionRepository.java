package com.bej.product.repository;

import com.bej.product.entity.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, String> {
    Page<InventoryTransaction> findBySkuIdOrderByCreatedAtDesc(String skuId, Pageable pageable);
}
