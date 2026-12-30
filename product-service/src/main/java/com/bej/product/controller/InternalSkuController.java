package com.bej.product.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.common.dto.InternalSkuResponse;
import com.bej.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/internal/v1/skus")
@RequiredArgsConstructor
public class InternalSkuController {

    private final ProductService productService;

    @GetMapping("/batch")
    public ApiResponse<List<InternalSkuResponse>> getSkusBatch(@RequestParam List<String> ids) {
        return ApiResponse.success(productService.getInternalSkusBatch(ids));
    }
}
