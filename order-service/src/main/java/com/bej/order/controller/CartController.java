package com.bej.order.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.common.security.SecurityUtils;
import com.bej.order.dto.CartItemRequest;
import com.bej.order.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<Map<String, Integer>> getCart() {
        return ApiResponse.success(cartService.getCart(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/items")
    public ApiResponse<Map<String, Integer>> addItem(@RequestBody @Valid CartItemRequest req) {
        return ApiResponse.success(cartService.addItem(SecurityUtils.getCurrentUserId(), req.getSkuId(), req.getQuantity()));
    }

    @PatchMapping("/items/{skuId}")
    public ApiResponse<Map<String, Integer>> updateItem(@PathVariable String skuId, @RequestParam int quantity) {
        return ApiResponse.success(cartService.updateQuantity(SecurityUtils.getCurrentUserId(), skuId, quantity));
    }

    @DeleteMapping("/items/{skuId}")
    public ApiResponse<Void> removeItem(@PathVariable String skuId) {
        cartService.removeItems(SecurityUtils.getCurrentUserId(), List.of(skuId));
        return ApiResponse.successMessage("Item removed from cart");
    }

    @DeleteMapping
    public ApiResponse<Void> clearCart() {
        cartService.clearCart(SecurityUtils.getCurrentUserId());
        return ApiResponse.successMessage("Cart cleared");
    }
}
