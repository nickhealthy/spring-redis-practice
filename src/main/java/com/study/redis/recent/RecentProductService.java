package com.study.redis.recent;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * 최근 본 상품
 */
@Service
@RequiredArgsConstructor
public class RecentProductService {

    private static final String KEY_PREFIX = "recent-products:";
    private static final int MAX_SIZE = 10;
    // 30일 동안 아무것도 보지 않으면 목록을 지운다
    private static final Duration RECENT_TTL = Duration.ofDays(30);

    private final StringRedisTemplate redisTemplate;

    public void record(long userId, long productId) {
        String key = key(userId);
        String value = String.valueOf(productId);
        ListOperations<String, String> list = redisTemplate.opsForList();
        list.remove(key, 0, value);             // LREM recent-products:1 0 5  같은 상품이 있으면 모두 지운다
        list.leftPush(key, value);                    // LPUSH recent-products:1 5   맨 앞(가장 최근)에 넣는다
        list.trim(key, 0, MAX_SIZE - 1);    // LTRIM recent-products:1 0 9  11번째부터 잘라낸다
        redisTemplate.expire(key, RECENT_TTL);
    }

    /**
     * 최근에 본 순서대로 상품 ID 목록
     */
    public List<Long> findRecent(long userId) {
        List<String> ids = redisTemplate.opsForList().range(key(userId), 0, -1); // LRANGE recent-products:1 0 -1
        return Objects.requireNonNull(ids).stream()
                .map(Long::parseLong)
                .toList();
    }

    private String key(long userId) {
        return KEY_PREFIX + userId;
    }
}
