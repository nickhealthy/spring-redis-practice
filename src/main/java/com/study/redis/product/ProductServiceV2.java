package com.study.redis.product;


import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class ProductServiceV2 {

    private static final String KEY_PREFIX = "product:";
    // 상품 정보는 자주 바뀌지 않아 10분 동안 캐시
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;
    private final FakeProductRepository productRepository;

    public Product getProduct(long id) {
        String key = key(id);
        String cachedJson = redisTemplate.opsForValue().get(key);
        if (cachedJson != null) {
            return jsonMapper.readValue(cachedJson, Product.class); // JSON -> 객체
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        redisTemplate.opsForValue().set(key, jsonMapper.writeValueAsString(product), CACHE_TTL); // 객체 -> JSON
        return product;
    }

    private String key(long id) {
        return KEY_PREFIX + id + ":detail";
    }
}
