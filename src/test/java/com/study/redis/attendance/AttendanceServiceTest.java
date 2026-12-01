package com.study.redis.attendance;

import static org.assertj.core.api.Assertions.assertThat;

import com.study.redis.support.RedisIntegrationTestSupport;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AttendanceServiceTest extends RedisIntegrationTestSupport {

    private static final Integer USER_ID = 7;

    @Test
    @DisplayName("오늘 처음 출석하면 true, 같은 날 다시 출석하면 false를 돌려준다")
    void givenFirstCheckToday_whenCheckAgainSameDay_thenFalse() {
        // given: 한국 시각 2026-11-27 12:00 (= UTC 03:00)
        AttendanceService service = serviceAt("2026-11-27T03:00:00Z");

        // when
        boolean first = service.check(USER_ID);
        boolean second = service.check(USER_ID);

        // then
        assertThat(first).isTrue();
        assertThat(second).isFalse();
    }

    @Test
    @DisplayName("UTC 날짜는 같아도 한국 날짜가 바뀌었으면 다시 출석할 수 있다")
    void givenSameUtcDateButKstDateChanged_whenCheck_thenTrue() {
        // given: 한국 11-27 20:00 (= UTC 11-27 11:00)에 출석
        serviceAt("2026-11-27T11:00:00Z").check(USER_ID);

        // when: 한국 11-28 08:00 (= UTC 11-27 23:00). UTC 날짜로는 아직 11-27이다
        boolean result = serviceAt("2026-11-27T23:00:00Z").check(USER_ID);

        // then
        assertThat(result).isTrue();
        assertThat(redisTemplate.hasKey("attendance:2026-11-28:" + USER_ID)).isTrue();
    }

    // "지금"을 원하는 순간으로 고정한 시계로 서비스를 만든다. Redis는 테스트 컨테이너의 실제 Redis를 그대로 쓴다
    private AttendanceService serviceAt(String utcInstant) {
        Clock fixedClock = Clock.fixed(Instant.parse(utcInstant), ZoneOffset.UTC);
        return new AttendanceService(redisTemplate, fixedClock);
    }
}
