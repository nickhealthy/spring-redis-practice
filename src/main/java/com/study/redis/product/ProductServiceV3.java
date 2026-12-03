package com.study.redis.product;


import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class ProductServiceV3 {

    private static final String KEY_PREFIX = "product:";
    // 상품 정보는 자주 바뀌지 않아 10분 동안 캐시
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final RedisTemplate<String, Product> productRedisTemplate;
    private final FakeProductRepository productRepository;

    public Product getProduct(long id) {
        String key = key(id);
        Product cached = productRedisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        productRedisTemplate.opsForValue().set(key, product, CACHE_TTL); // 객체 -> JSON
        return product;
    }

    private String key(long id) {
        return KEY_PREFIX + id + ":detail";
    }
}
