package com.bej.product.service;

import com.bej.common.dto.InternalSkuResponse;
import com.bej.common.dto.PageResponse;
import com.bej.common.exception.AppException;
import com.bej.common.messaging.MessagingConstants;
import com.bej.common.messaging.event.InventoryAuditEvent;
import com.bej.common.messaging.event.ProductSyncedEvent;
import com.bej.common.security.SecurityUtils;
import com.bej.product.dto.InventoryAdjustRequest;
import com.bej.product.dto.ProductDetailResponse;
import com.bej.product.dto.ProductUpsertRequest;
import com.bej.product.entity.*;
import com.bej.product.exception.ProductErrorCode;
import com.bej.product.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductSkuRepository skuRepository;
    private final ProductImageRepository imageRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final InventoryTransactionRepository inventoryTxRepository;
    private final MinioStorageService storageService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public PageResponse<ProductDetailResponse> listPublicProducts(Long categoryId, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> productPage;
        if (categoryId != null) {
            Category cat = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new AppException(ProductErrorCode.CATEGORY_NOT_FOUND));
            productPage = productRepository.findByStatusAndCategoryPathStartingWith("ACTIVE", cat.getPath(), pageable);
        } else {
            productPage = productRepository.findByStatus("ACTIVE", pageable);
        }

        List<Product> products = productPage.getContent();
        if (products.isEmpty()) {
            return PageResponse.<ProductDetailResponse>builder()
                    .items(List.of()).page(page).size(size).totalElements(0).totalPages(0).build();
        }

        // No-JOIN batch composition
        List<String> productIds = products.stream().map(Product::getId).toList();
        Map<String, List<ProductSku>> skusByProduct = skuRepository.findAllByProductIdIn(productIds).stream()
                .collect(Collectors.groupingBy(ProductSku::getProductId));
        Map<Long, Category> catMap = categoryRepository.findAllById(
                products.stream().map(Product::getCategoryId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Category::getId, Function.identity()));
        Map<Long, Brand> brandMap = brandRepository.findAllById(
                products.stream().map(Product::getBrandId).filter(Objects::nonNull).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Brand::getId, Function.identity()));

        List<ProductDetailResponse> items = products.stream()
                .map(p -> toResponse(p, catMap.get(p.getCategoryId()),
                        p.getBrandId() != null ? brandMap.get(p.getBrandId()) : null,
                        skusByProduct.getOrDefault(p.getId(), List.of()), List.of()))
                .toList();

        return PageResponse.<ProductDetailResponse>builder()
                .items(items)
                .page(productPage.getNumber())
                .size(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .build();
    }

    @Cacheable(value = "product:detail", key = "#productId")
    public ProductDetailResponse getProductDetail(String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));
        Category category = categoryRepository.findById(product.getCategoryId()).orElse(null);
        Brand brand = product.getBrandId() != null ? brandRepository.findById(product.getBrandId()).orElse(null) : null;
        List<ProductSku> skus = skuRepository.findAllByProductId(productId);
        List<ProductImage> images = imageRepository.findAllByProductIdOrderBySortOrderAsc(productId);
        return toResponse(product, category, brand, skus, images);
    }

    @Transactional
    public ProductDetailResponse createProduct(ProductUpsertRequest req) {
        if (productRepository.existsBySlug(req.getSlug())) {
            throw new AppException(ProductErrorCode.DUPLICATE_SLUG_OR_CODE);
        }
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new AppException(ProductErrorCode.CATEGORY_NOT_FOUND));
        Brand brand = null;
        if (req.getBrandId() != null) {
            brand = brandRepository.findById(req.getBrandId())
                    .orElseThrow(() -> new AppException(ProductErrorCode.BRAND_NOT_FOUND));
        }

        Product product = productRepository.save(Product.builder()
                .categoryId(category.getId())
                .categoryPath(category.getPath())
                .brandId(req.getBrandId())
                .name(req.getName())
                .slug(req.getSlug())
                .productCode(req.getProductCode())
                .productType(req.getProductType())
                .description(req.getDescription())
                .specsJson(writeJson(req.getSpecs()))
                .thumbnailKey(req.getThumbnailKey())
                .warrantyMonths(req.getWarrantyMonths() != null ? req.getWarrantyMonths() : category.getDefaultWarrantyMonths())
                .returnDays(req.getReturnDays() != null ? req.getReturnDays() : category.getDefaultReturnDays())
                .supportsRepair(req.getSupportsRepair() != null ? req.getSupportsRepair() : category.isSupportsRepair())
                .status(req.getStatus())
                .build());

        List<ProductSku> savedSkus = saveSkus(product.getId(), req.getSkus());
        List<ProductImage> savedImages = saveImages(product.getId(), req.getImages());

        publishProductSyncedEvent(product, category, brand, savedSkus, "UPSERT");
        return toResponse(product, category, brand, savedSkus, savedImages);
    }

    @Transactional
    @CacheEvict(value = "product:detail", key = "#productId")
    public ProductDetailResponse updateProduct(String productId, ProductUpsertRequest req) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new AppException(ProductErrorCode.CATEGORY_NOT_FOUND));
        Brand brand = req.getBrandId() != null
                ? brandRepository.findById(req.getBrandId())
                .orElseThrow(() -> new AppException(ProductErrorCode.BRAND_NOT_FOUND))
                : null;

        product.setCategoryId(category.getId());
        product.setCategoryPath(category.getPath());
        product.setBrandId(req.getBrandId());
        product.setName(req.getName());
        product.setSlug(req.getSlug());
        product.setProductCode(req.getProductCode());
        product.setProductType(req.getProductType());
        product.setDescription(req.getDescription());
        product.setSpecsJson(writeJson(req.getSpecs()));
        if (req.getThumbnailKey() != null) product.setThumbnailKey(req.getThumbnailKey());
        if (req.getWarrantyMonths() != null) product.setWarrantyMonths(req.getWarrantyMonths());
        if (req.getReturnDays() != null) product.setReturnDays(req.getReturnDays());
        if (req.getSupportsRepair() != null) product.setSupportsRepair(req.getSupportsRepair());
        product.setStatus(req.getStatus());
        productRepository.save(product);

        List<ProductSku> savedSkus = upsertSkus(productId, req.getSkus());
        imageRepository.deleteAllByProductId(productId);
        List<ProductImage> savedImages = saveImages(productId, req.getImages());

        publishProductSyncedEvent(product, category, brand, savedSkus, "UPSERT");
        return toResponse(product, category, brand, savedSkus, savedImages);
    }

    @Transactional
    @CacheEvict(value = "product:detail", key = "#productId")
    public void deleteProduct(String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ProductErrorCode.PRODUCT_NOT_FOUND));
        skuRepository.deleteAllByProductId(productId);
        imageRepository.deleteAllByProductId(productId);
        productRepository.delete(product);

        kafkaTemplate.send(MessagingConstants.TOPIC_PRODUCT_SYNCED, productId,
                ProductSyncedEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .action("DELETE")
                        .productId(productId)
                        .occurredAt(Instant.now())
                        .build());
    }

    // ==================== INVENTORY MANUAL ADJUST ====================

    @Transactional
    @CacheEvict(value = "product:detail", key = "#result.productId")
    public ProductSku adjustInventory(InventoryAdjustRequest req) {
        ProductSku sku = skuRepository.findById(req.getSkuId())
                .orElseThrow(() -> new AppException(ProductErrorCode.SKU_NOT_FOUND));

        int newStock = sku.getStockQuantity() + req.getQuantityChange();
        if (newStock < 0) {
            throw new AppException(ProductErrorCode.OUT_OF_STOCK);
        }
        sku.setStockQuantity(newStock);
        sku.setStatus(newStock > 0 ? "ACTIVE" : "OUT_OF_STOCK");
        ProductSku saved = skuRepository.save(sku);

        String actor = SecurityUtils.getCurrentUserId();
        inventoryTxRepository.save(InventoryTransaction.builder()
                .skuId(sku.getId())
                .type(req.getType().toUpperCase())
                .quantityChange(req.getQuantityChange())
                .unitCost(req.getUnitCost() != null ? req.getUnitCost() : sku.getCostPrice())
                .note(req.getNote())
                .createdBy(actor)
                .build());

        kafkaTemplate.send(MessagingConstants.TOPIC_INVENTORY_AUDIT, sku.getId(),
                InventoryAuditEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .skuId(sku.getId())
                        .productId(sku.getProductId())
                        .type(req.getType().toUpperCase())
                        .quantityChange(req.getQuantityChange())
                        .unitCost(req.getUnitCost() != null ? req.getUnitCost() : sku.getCostPrice())
                        .note(req.getNote())
                        .createdBy(actor)
                        .occurredAt(Instant.now())
                        .build());

        syncProductToSearch(sku.getProductId());
        return saved;
    }

    // ==================== INTERNAL BATCH SKU API ====================

    public List<InternalSkuResponse> getInternalSkusBatch(List<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) return List.of();
        List<ProductSku> skus = skuRepository.findAllByIdIn(skuIds);
        Set<String> productIds = skus.stream().map(ProductSku::getProductId).collect(Collectors.toSet());
        Map<String, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        return skus.stream().map(sku -> {
            Product p = productMap.get(sku.getProductId());
            return InternalSkuResponse.builder()
                    .skuId(sku.getId())
                    .productId(sku.getProductId())
                    .skuCode(sku.getSkuCode())
                    .productName(p != null ? p.getName() : "")
                    .variantAttributes(readStringMap(sku.getVariantAttributesJson()))
                    .variantLabel(sku.getVariantLabel())
                    .thumbnailKey(sku.getThumbnailKey() != null ? sku.getThumbnailKey() : (p != null ? p.getThumbnailKey() : null))
                    .sellingPrice(sku.getSellingPrice())
                    .stockQuantity(sku.getStockQuantity())
                    .warrantyMonths(p != null ? p.getWarrantyMonths() : 0)
                    .supportsRepair(p != null && p.isSupportsRepair())
                    .status(sku.getStatus())
                    .build();
        }).toList();
    }

    public void syncProductToSearch(String productId) {
        productRepository.findById(productId).ifPresent(product -> {
            Category category = categoryRepository.findById(product.getCategoryId()).orElse(null);
            Brand brand = product.getBrandId() != null ? brandRepository.findById(product.getBrandId()).orElse(null) : null;
            List<ProductSku> skus = skuRepository.findAllByProductId(productId);
            publishProductSyncedEvent(product, category, brand, skus, "UPSERT");
        });
    }

    // ==================== HELPERS ====================

    private List<ProductSku> saveSkus(String productId, List<ProductUpsertRequest.SkuRequest> reqs) {
        List<ProductSku> list = reqs.stream().map(r -> ProductSku.builder()
                .productId(productId)
                .skuCode(r.getSkuCode())
                .variantAttributesJson(writeJson(r.getVariantAttributes()))
                .variantLabel(r.getVariantLabel())
                .thumbnailKey(r.getThumbnailKey())
                .costPrice(r.getCostPrice())
                .originalPrice(r.getOriginalPrice())
                .sellingPrice(r.getSellingPrice())
                .weightGrams(r.getWeightGrams())
                .stockQuantity(r.getStockQuantity())
                .minStockAlert(r.getMinStockAlert())
                .status(r.getStockQuantity() > 0 ? "ACTIVE" : "OUT_OF_STOCK")
                .build()).toList();
        return skuRepository.saveAll(list);
    }

    private List<ProductSku> upsertSkus(String productId, List<ProductUpsertRequest.SkuRequest> reqs) {
        Map<String, ProductSku> existing = skuRepository.findAllByProductId(productId).stream()
                .collect(Collectors.toMap(ProductSku::getId, Function.identity()));
        List<ProductSku> toSave = new ArrayList<>();
        for (var r : reqs) {
            ProductSku sku = (r.getId() != null && existing.containsKey(r.getId()))
                    ? existing.get(r.getId())
                    : ProductSku.builder().productId(productId).build();
            sku.setSkuCode(r.getSkuCode());
            sku.setVariantAttributesJson(writeJson(r.getVariantAttributes()));
            sku.setVariantLabel(r.getVariantLabel());
            sku.setThumbnailKey(r.getThumbnailKey());
            sku.setCostPrice(r.getCostPrice());
            sku.setOriginalPrice(r.getOriginalPrice());
            sku.setSellingPrice(r.getSellingPrice());
            sku.setWeightGrams(r.getWeightGrams());
            sku.setStockQuantity(r.getStockQuantity());
            sku.setMinStockAlert(r.getMinStockAlert());
            sku.setStatus(r.getStockQuantity() > 0 ? "ACTIVE" : "OUT_OF_STOCK");
            toSave.add(sku);
        }
        return skuRepository.saveAll(toSave);
    }

    private List<ProductImage> saveImages(String productId, List<ProductUpsertRequest.ImageRequest> reqs) {
        if (reqs == null || reqs.isEmpty()) return List.of();
        List<ProductImage> images = reqs.stream().map(r -> ProductImage.builder()
                .productId(productId)
                .skuId(r.getSkuId())
                .objectKey(r.getObjectKey())
                .imageType(r.getImageType())
                .sortOrder(r.getSortOrder())
                .build()).toList();
        return imageRepository.saveAll(images);
    }

    private void publishProductSyncedEvent(Product p, Category cat, Brand brand, List<ProductSku> skus, String action) {
        BigDecimal minPrice = skus.stream().map(ProductSku::getSellingPrice).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal maxPrice = skus.stream().map(ProductSku::getSellingPrice).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        boolean inStock = skus.stream().anyMatch(s -> s.getStockQuantity() > 0);
        int soldCount = skus.stream().mapToInt(ProductSku::getSoldQuantity).sum();

        Set<ProductSyncedEvent.AttributeEntry> attrSet = new LinkedHashSet<>();
        for (ProductSku sku : skus) {
            readStringMap(sku.getVariantAttributesJson()).forEach((k, v) ->
                    attrSet.add(new ProductSyncedEvent.AttributeEntry(k, v)));
        }
        Map<String, Object> specs = readObjectMap(p.getSpecsJson());
        String specsText = specs.entrySet().stream()
                .map(e -> e.getKey() + " " + e.getValue())
                .collect(Collectors.joining(" "));

        ProductSyncedEvent event = ProductSyncedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .action(action)
                .productId(p.getId())
                .slug(p.getSlug())
                .name(p.getName())
                .description(p.getDescription())
                .specsText(specsText)
                .status(p.getStatus())
                .productType(p.getProductType())
                .categoryId(p.getCategoryId())
                .categoryPath(p.getCategoryPath())
                .categoryName(cat != null ? cat.getName() : null)
                .brandId(p.getBrandId())
                .brandName(brand != null ? brand.getName() : null)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .inStock(inStock)
                .soldCount(soldCount)
                .thumbnailKey(p.getThumbnailKey())
                .attributes(new ArrayList<>(attrSet))
                .createdAt(p.getCreatedAt())
                .occurredAt(Instant.now())
                .build();

        kafkaTemplate.send(MessagingConstants.TOPIC_PRODUCT_SYNCED, p.getId(), event);
    }

    private ProductDetailResponse toResponse(Product p, Category cat, Brand brand, List<ProductSku> skus, List<ProductImage> images) {
        return ProductDetailResponse.builder()
                .id(p.getId())
                .categoryId(p.getCategoryId())
                .categoryName(cat != null ? cat.getName() : null)
                .categoryPath(p.getCategoryPath())
                .brandId(p.getBrandId())
                .brandName(brand != null ? brand.getName() : null)
                .name(p.getName())
                .slug(p.getSlug())
                .productCode(p.getProductCode())
                .productType(p.getProductType())
                .description(p.getDescription())
                .specs(readObjectMap(p.getSpecsJson()))
                .thumbnailUrl(storageService.toPublicUrl(p.getThumbnailKey()))
                .warrantyMonths(p.getWarrantyMonths())
                .returnDays(p.getReturnDays())
                .supportsRepair(p.isSupportsRepair())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .skus(skus.stream().map(s -> ProductDetailResponse.SkuView.builder()
                        .id(s.getId())
                        .skuCode(s.getSkuCode())
                        .variantAttributes(readStringMap(s.getVariantAttributesJson()))
                        .variantLabel(s.getVariantLabel())
                        .thumbnailUrl(storageService.toPublicUrl(s.getThumbnailKey()))
                        .originalPrice(s.getOriginalPrice())
                        .sellingPrice(s.getSellingPrice())
                        .weightGrams(s.getWeightGrams())
                        .stockQuantity(s.getStockQuantity())
                        .soldQuantity(s.getSoldQuantity())
                        .status(s.getStatus())
                        .build()).toList())
                .images(images.stream().map(img -> ProductDetailResponse.ImageView.builder()
                        .id(img.getId())
                        .skuId(img.getSkuId())
                        .url(storageService.toPublicUrl(img.getObjectKey()))
                        .imageType(img.getImageType())
                        .sortOrder(img.getSortOrder())
                        .build()).toList())
                .build();
    }

    private String writeJson(Object obj) {
        if (obj == null) return null;
        try { return objectMapper.writeValueAsString(obj); } catch (Exception e) { return null; }
    }

    private Map<String, String> readStringMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try { return objectMapper.readValue(json, new TypeReference<>() {}); } catch (Exception e) { return Map.of(); }
    }

    private Map<String, Object> readObjectMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try { return objectMapper.readValue(json, new TypeReference<>() {}); } catch (Exception e) { return Map.of(); }
    }
}
