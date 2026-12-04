package com.study.redis.cart;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 장바구니
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private static final String KEY_PREFIX = "cart:";
    // 마지막으로 담은 뒤 7일 동안 변화가 없으면 장바구니를 비운다.
    private static final Duration CART_TTL = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;

    /**
     * 상품을 담고, 담은 뒤의 수량을 돌려준다.
     */
    public long addItem(long userId, long productId, int quantity) {
        String key = key(userId);
        HashOperations<String, String, String> hash = redisTemplate.opsForHash();
        Long total = hash.increment(key, String.valueOf(productId), quantity); // HINCRBY cart:1 1 2
        redisTemplate.expire(key, CART_TTL); // PEXPIRE cart:1 604800000
        return Objects.requireNonNull(total);
    }

    /**
     * 상품 ID -> 수량, 장바구니가 없으면 빈 Map
     */
    public Map<Long, Long> getItems(long userId) {
        HashOperations<String, String, String> hash = redisTemplate.opsForHash();
        Map<String, String> entries = hash.entries(key(userId)); // HGETALL cart:1
        Map<Long, Long> items = new LinkedHashMap<>();
        entries.forEach((productId, quantity) -> items.put(Long.parseLong(productId), Long.parseLong(quantity)));
        return items;
    }

    public void removeItem(long userId, long productId) {
        redisTemplate.opsForHash().delete(key(userId), String.valueOf(productId)); // HDEL cart:1 1
    }

    private String key(long userId) {
        return KEY_PREFIX + userId;
    }
}
