package com.bej.product.exception;

import com.bej.common.exception.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ProductErrorCode implements BaseErrorCode {
    CATEGORY_NOT_FOUND(3001, "Category not found", HttpStatus.NOT_FOUND),
    BRAND_NOT_FOUND(3002, "Brand not found", HttpStatus.NOT_FOUND),
    ATTRIBUTE_NOT_FOUND(3003, "Attribute definition not found", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_FOUND(3004, "Product not found", HttpStatus.NOT_FOUND),
    SKU_NOT_FOUND(3005, "Product SKU not found", HttpStatus.NOT_FOUND),
    OUT_OF_STOCK(3006, "Insufficient stock quantity", HttpStatus.CONFLICT),
    DUPLICATE_SLUG_OR_CODE(3007, "Slug or code already exists", HttpStatus.CONFLICT),
    FILE_UPLOAD_FAILED(3008, "Failed to upload file to object storage", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
