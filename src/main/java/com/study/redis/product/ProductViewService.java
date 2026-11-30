package com.study.redis.product;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductViewService {

    private final StringRedisTemplate redisTemplate;

    public long increase(long productId) {
        Long count = redisTemplate.opsForValue().increment(key(productId));
        // null은 파이프라인, 트랜잭션 안에서 호출할 때만 온다. 여기서 null이면 가정이 깨진 것이므로 바로 실패시킨다.
        return Objects.requireNonNull(count);
    }

    public long get(long productId) {
        String value = redisTemplate.opsForValue().get(key(productId));
        return value == null ? 0L : Long.parseLong(value);
    }

    /**
     * 도메인:식별자:속성
     * @param productId
     * @return
     */
    private String key(long productId) {
        return "product:" + productId + ":views";
    }
}
