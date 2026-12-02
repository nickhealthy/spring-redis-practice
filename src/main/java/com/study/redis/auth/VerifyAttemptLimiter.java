package com.study.redis.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;

/**
 * 전화번호별 인증번호 검증 시도 횟수를 세고, 한도 안인지 판단한다.
 */
@Component
@RequiredArgsConstructor
public class VerifyAttemptLimiter {

    private static final String KEY_PREFIX = "auth:attempt:";
    // 인증번호 하나당 허용하는 검증 횟수
    private static final int MAX_ATTEMPTS = 5;
    // 인증번호 유효 시간
    private static final Duration WINDOW = Duration.ofMinutes(3);

    private final StringRedisTemplate redisTemplate;

    /**
     * 1회 시도를 기록하고, 한도 안이면 true를 돌려준다.
     */
    public boolean tryAcquire(String phone) {
        String key = key(phone);
        long attempts = Objects.requireNonNull(redisTemplate.opsForValue().increment(key));
        if (attempts == 1) {
            redisTemplate.expire(key, WINDOW);
        }

        return attempts <= MAX_ATTEMPTS;
    }

    /**
     * 새 인증번호를 발급하면 시도 횟수를 처음부터 다시 센다.
     */
    public void reset(String phone) {
        redisTemplate.delete(key(phone));
    }

    private String key(String phone) {
        return KEY_PREFIX + phone;
    }
}
