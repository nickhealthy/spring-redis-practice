package com.study.redis.attendance;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Seoul"); // 출석일은 한국 날짜 기준
    private static final Duration RECORD_TTL = Duration.ofDays(1); // 날짜가 키에 들어 있어 TTL은 정리용, 하루면 충분

    private final StringRedisTemplate redisTemplate;
    private final Clock clock;

    public boolean check(long userId) {
        LocalDate today = today();
        return Objects.requireNonNull(redisTemplate.opsForValue().setIfAbsent(key(today, String.valueOf(userId)), "1", RECORD_TTL));
    }

    // 오늘 한국 날짜
    private LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), BUSINESS_ZONE);
    }

    /**
     * 날짜를 키에 설정
     * ex) attendance:2026-11-28:7
     */
    private String key(LocalDate today, String userId) {
        return "attendance:" + today + ":" + userId;
    }
}
