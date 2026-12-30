package com.bej.product.repository;

import com.bej.product.entity.AttributeDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttributeDefinitionRepository extends JpaRepository<AttributeDefinition, Long> {
    boolean existsByCode(String code);
}
