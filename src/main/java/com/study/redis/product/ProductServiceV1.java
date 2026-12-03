package com.study.redis.product;


import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class ProductServiceV1 {

    private static final String KEY_PREFIX = "product:";
    // 상품 정보는 자주 바뀌지 않아 10분 동안 캐시
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final RedisTemplate<Object, Object> redisTemplate; // 자동 설정이 만든 기본 Template
    private final FakeProductRepository productRepository;

    public Product getProduct(long id) {
        String key = key(id);
        // 캐시에서 먼저 조회
        Product cached = (Product) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }

        // 없으면 원본에서 읽고 캐시에 넣는다.
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        redisTemplate.opsForValue().set(key, product, CACHE_TTL);
        return product;
    }

    private String key(long id) {
        return KEY_PREFIX + id + ":detail";
    }
}
