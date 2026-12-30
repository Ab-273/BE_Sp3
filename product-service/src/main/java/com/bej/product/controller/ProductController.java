package com.bej.product.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.common.dto.PageResponse;
import com.bej.product.dto.ProductDetailResponse;
import com.bej.product.entity.AttributeDefinition;
import com.bej.product.entity.Brand;
import com.bej.product.entity.Category;
import com.bej.product.search.ProductSearchDocument;
import com.bej.product.service.CatalogService;
import com.bej.product.service.ProductSearchService;
import com.bej.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CatalogService catalogService;
    private final ProductSearchService productSearchService;

    @GetMapping("/products")
    public ApiResponse<PageResponse<ProductDetailResponse>> listProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(productService.listPublicProducts(categoryId, page, size));
    }

    @GetMapping("/products/{productId}")
    public ApiResponse<ProductDetailResponse> getProductDetail(@PathVariable String productId) {
        return ApiResponse.success(productService.getProductDetail(productId));
    }

    @GetMapping("/products/search")
    public ApiResponse<PageResponse<ProductSearchDocument>> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String categoryPath,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) String attrKey,
            @RequestParam(required = false) String attrValue,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(productSearchService.search(
                q, categoryPath, brandId, minPrice, maxPrice, inStock, attrKey, attrValue, page, size));
    }

    @GetMapping("/products/suggest")
    public ApiResponse<List<String>> suggest(
            @RequestParam String q,
            @RequestParam(defaultValue = "8") int limit) {
        return ApiResponse.success(productSearchService.suggest(q, limit));
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> listCategories() {
        return ApiResponse.success(catalogService.listCategories());
    }

    @GetMapping("/categories/{categoryId}/attributes")
    public ApiResponse<List<AttributeDefinition>> getCategoryAttributes(@PathVariable Long categoryId) {
        return ApiResponse.success(catalogService.getAttributesForCategory(categoryId));
    }

    @GetMapping("/brands")
    public ApiResponse<List<Brand>> listBrands() {
        return ApiResponse.success(catalogService.listBrands());
    }

    @GetMapping("/attributes")
    public ApiResponse<List<AttributeDefinition>> listAttributes() {
        return ApiResponse.success(catalogService.listAttributes());
    }
}
