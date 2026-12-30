package com.bej.product.service;

import com.bej.common.exception.AppException;
import com.bej.product.dto.AttributeDefinitionRequest;
import com.bej.product.dto.CategoryRequest;
import com.bej.product.entity.AttributeDefinition;
import com.bej.product.entity.Brand;
import com.bej.product.entity.Category;
import com.bej.product.entity.CategoryAttribute;
import com.bej.product.exception.ProductErrorCode;
import com.bej.product.repository.AttributeDefinitionRepository;
import com.bej.product.repository.BrandRepository;
import com.bej.product.repository.CategoryAttributeRepository;
import com.bej.product.repository.CategoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final CategoryAttributeRepository categoryAttributeRepository;
    private final ObjectMapper objectMapper;

    @Cacheable(value = "categories", key = "'all'")
    public List<Category> listCategories() {
        return categoryRepository.findAllByStatusOrderBySortOrderAscIdAsc("ACTIVE");
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public Category createCategory(CategoryRequest req) {
        if (categoryRepository.existsBySlug(req.getSlug())) {
            throw new AppException(ProductErrorCode.DUPLICATE_SLUG_OR_CODE);
        }

        int level = 0;
        String parentPath = "/";
        if (req.getParentId() != null) {
            Category parent = categoryRepository.findById(req.getParentId())
                    .orElseThrow(() -> new AppException(ProductErrorCode.CATEGORY_NOT_FOUND));
            level = parent.getLevel() + 1;
            parentPath = parent.getPath();
        }

        Category saved = categoryRepository.save(Category.builder()
                .parentId(req.getParentId())
                .name(req.getName())
                .slug(req.getSlug())
                .code(req.getCode())
                .level(level)
                .iconUrl(req.getIconUrl())
                .supportsRepair(req.isSupportsRepair())
                .defaultWarrantyMonths(req.getDefaultWarrantyMonths())
                .defaultReturnDays(req.getDefaultReturnDays())
                .sortOrder(req.getSortOrder())
                .status("ACTIVE")
                .build());

        saved.setPath(parentPath + saved.getId() + "/");
        return categoryRepository.save(saved);
    }

    @Cacheable(value = "brands", key = "'all'")
    public List<Brand> listBrands() {
        return brandRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "brands", allEntries = true)
    public Brand createBrand(Brand brand) {
        if (brandRepository.existsBySlug(brand.getSlug())) {
            throw new AppException(ProductErrorCode.DUPLICATE_SLUG_OR_CODE);
        }
        return brandRepository.save(brand);
    }

    public List<AttributeDefinition> listAttributes() {
        return attributeDefinitionRepository.findAll();
    }

    @Transactional
    public AttributeDefinition createAttribute(AttributeDefinitionRequest req) {
        if (attributeDefinitionRepository.existsByCode(req.getCode())) {
            throw new AppException(ProductErrorCode.DUPLICATE_SLUG_OR_CODE);
        }
        String allowedJson = null;
        try {
            if (req.getAllowedValues() != null) {
                allowedJson = objectMapper.writeValueAsString(req.getAllowedValues());
            }
        } catch (Exception ignored) {}

        return attributeDefinitionRepository.save(AttributeDefinition.builder()
                .code(req.getCode())
                .name(req.getName())
                .dataType(req.getDataType())
                .allowedValuesJson(allowedJson)
                .isVariantAxis(req.isVariantAxis())
                .isFilterable(req.isFilterable())
                .build());
    }

    @Transactional
    public CategoryAttribute bindAttributeToCategory(Long categoryId, Long attributeId, boolean required, int sortOrder) {
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ProductErrorCode.CATEGORY_NOT_FOUND));
        attributeDefinitionRepository.findById(attributeId)
                .orElseThrow(() -> new AppException(ProductErrorCode.ATTRIBUTE_NOT_FOUND));
        return categoryAttributeRepository.save(CategoryAttribute.builder()
                .categoryId(categoryId)
                .attributeId(attributeId)
                .isRequired(required)
                .sortOrder(sortOrder)
                .build());
    }

    // No-JOIN composition using batch query IN (...)
    public List<AttributeDefinition> getAttributesForCategory(Long categoryId) {
        List<CategoryAttribute> mappings = categoryAttributeRepository.findAllByCategoryIdOrderBySortOrderAsc(categoryId);
        List<Long> attrIds = mappings.stream().map(CategoryAttribute::getAttributeId).toList();
        if (attrIds.isEmpty()) return List.of();

        Map<Long, AttributeDefinition> attrMap = attributeDefinitionRepository.findAllById(attrIds).stream()
                .collect(Collectors.toMap(AttributeDefinition::getId, Function.identity()));

        return attrIds.stream().map(attrMap::get).filter(java.util.Objects::nonNull).toList();
    }
}
