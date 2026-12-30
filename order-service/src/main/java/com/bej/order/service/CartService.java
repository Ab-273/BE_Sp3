package com.bej.order.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartService {

    private static final String CART_PREFIX = "cart:";
    private static final Duration CART_TTL = Duration.ofDays(30);

    private final StringRedisTemplate redisTemplate;

    private String key(String userId) {
        return CART_PREFIX + userId;
    }

    public Map<String, Integer> getCart(String userId) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key(userId));
        Map<String, Integer> result = new LinkedHashMap<>();
        entries.forEach((k, v) -> result.put(String.valueOf(k), Integer.parseInt(String.valueOf(v))));
        return result;
    }

    public Map<String, Integer> addItem(String userId, String skuId, int quantity) {
        String k = key(userId);
        redisTemplate.opsForHash().increment(k, skuId, quantity);
        redisTemplate.expire(k, CART_TTL);
        return getCart(userId);
    }

    public Map<String, Integer> updateQuantity(String userId, String skuId, int quantity) {
        String k = key(userId);
        if (quantity <= 0) {
            redisTemplate.opsForHash().delete(k, skuId);
        } else {
            redisTemplate.opsForHash().put(k, skuId, String.valueOf(quantity));
            redisTemplate.expire(k, CART_TTL);
        }
        return getCart(userId);
    }

    public void removeItems(String userId, List<String> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) return;
        redisTemplate.opsForHash().delete(key(userId), skuIds.toArray());
    }

    public void clearCart(String userId) {
        redisTemplate.delete(key(userId));
    }
}
