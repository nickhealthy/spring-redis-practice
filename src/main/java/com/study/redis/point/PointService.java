package com.study.redis.point;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PointService {

    private static final String PREFIX_KEY = "member:";
    private static final String NAME = "name";
    private static final String GRADE = "grade";
    private static final String POINT = "point";

    private final StringRedisTemplate redisTemplate;

    /**
     * 회원 등록
     */
    public void register(long userId, String name) {
        String key = key(userId);
        HashOperations<String, String, String> hash = redisTemplate.opsForHash();
        if (Boolean.TRUE.equals(hash.hasKey(key, NAME))) {
            throw new MemberDuplicateException(userId);
        }
        hash.putAll(key, Map.of(NAME, name, GRADE, Grade.BASIC.name(), POINT, "0"));
    }

    /**
     * 포인트 적립
     */
    public long earn(long userId, long amount) {
        String key = key(userId);
        HashOperations<String, String, String> hash = redisTemplate.opsForHash();
        if (!Boolean.TRUE.equals(hash.hasKey(key, NAME))) {
            throw new MemberNotFoundException(userId);
        }
        return Objects.requireNonNull(hash.increment(key, POINT, amount));
    }

    /**
     * 포인트 사용
     */
    public long use(long userId, long amount) {
        String key = key(userId);
        HashOperations<String, String, String> hash = redisTemplate.opsForHash();
        if (!Boolean.TRUE.equals(hash.hasKey(key, NAME))) {
            throw new MemberNotFoundException(userId);
        }
        long balance = Objects.requireNonNull(hash.increment(key, POINT, -amount));
        if (balance < 0) {
            hash.increment(key, POINT, amount); // 잔액이 모자라면 차감한 만큼 되돌린다.
            throw new PointNotEnoughException();
        }
        return balance;

    }

    private String key(long userId) {
        return PREFIX_KEY + userId;
    }
}
