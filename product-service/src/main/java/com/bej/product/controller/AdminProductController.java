package com.bej.product.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.product.dto.*;
import com.bej.product.entity.*;
import com.bej.product.service.CatalogService;
import com.bej.product.service.MinioStorageService;
import com.bej.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final CatalogService catalogService;
    private final MinioStorageService storageService;

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<Category> createCategory(@RequestBody @Valid CategoryRequest req) {
        return ApiResponse.success(catalogService.createCategory(req));
    }

    @PostMapping("/brands")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<Brand> createBrand(@RequestBody Brand brand) {
        return ApiResponse.success(catalogService.createBrand(brand));
    }

    @PostMapping("/attributes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<AttributeDefinition> createAttribute(@RequestBody @Valid AttributeDefinitionRequest req) {
        return ApiResponse.success(catalogService.createAttribute(req));
    }

    @PostMapping("/categories/{categoryId}/attributes/{attributeId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<CategoryAttribute> bindCategoryAttribute(
            @PathVariable Long categoryId,
            @PathVariable Long attributeId,
            @RequestParam(defaultValue = "false") boolean required,
            @RequestParam(defaultValue = "0") int sortOrder) {
        return ApiResponse.success(catalogService.bindAttributeToCategory(categoryId, attributeId, required, sortOrder));
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<ProductDetailResponse> createProduct(@RequestBody @Valid ProductUpsertRequest req) {
        return ApiResponse.success(productService.createProduct(req));
    }

    @PutMapping("/products/{productId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<ProductDetailResponse> updateProduct(
            @PathVariable String productId,
            @RequestBody @Valid ProductUpsertRequest req) {
        return ApiResponse.success(productService.updateProduct(productId, req));
    }

    @DeleteMapping("/products/{productId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<Void> deleteProduct(@PathVariable String productId) {
        productService.deleteProduct(productId);
        return ApiResponse.successMessage("Product deleted");
    }

    @PostMapping(value = "/products/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'PRODUCT_MANAGE')")
    public ApiResponse<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        String key = storageService.uploadFile(file, "products");
        return ApiResponse.success(Map.of(
                "objectKey", key,
                "url", storageService.toPublicUrl(key)
        ));
    }

    @PostMapping("/inventory/adjust")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'INVENTORY_MANAGE')")
    public ApiResponse<ProductSku> adjustInventory(@RequestBody @Valid InventoryAdjustRequest req) {
        return ApiResponse.success(productService.adjustInventory(req));
    }
}
