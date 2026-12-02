package com.study.redis.auth;

import com.study.redis.support.RedisIntegrationTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.*;


class AuthCodeServiceTest extends RedisIntegrationTestSupport {

    private static final String PHONE = "01012345678";

    @Autowired
    AuthCodeService authCodeService;

    @Test
    @DisplayName("발급받은 번호로 검증하면 true, 같은 번호로 다시 검증하면 false다")
    void givenIssuedCode_whenVerifyTwice_thenTrueThenFalse() {
        // given: 인증번호를 하나 발급받은 상태
        String code = authCodeService.issue(PHONE);

        // when: 같은 번호로 두 번 검증
        boolean first = authCodeService.verify(PHONE, code);
        boolean second = authCodeService.verify(PHONE, code);

        // then: 처음은 통과, 두 번째는 이미 쓴 번호라 실패
        assertThat(first).isTrue();
        assertThat(second).isFalse();
    }

    @Test
    @DisplayName("틀린 번호로 5번까지는 false, 6번째부터는 올바른 번호여도 막힌다")
    void givenFiveWrongAttempts_whenSixthAttempt_thenBlocked() {
        // given: 번호를 발급받고, 틀린 번호로 5번 검증한 상태
        String code = authCodeService.issue(PHONE);
        String wrongCode = "000000";
        for (int i = 0; i < 5; i++) {
            assertThat(authCodeService.verify(PHONE, wrongCode)).isFalse();
        }

        // when & then: 6번째는 올바른 번호여도 예외 발생
        assertThatThrownBy(() -> authCodeService.verify(PHONE, code))
                .isInstanceOf(TooManyVerifyAttemptsException.class);
    }

    @Test
    @DisplayName("막힌 뒤 새 번호를 발급받으면 다시 검증할 수 있다")
    void givenBlocked_whenReissue_thenCanVerify() {
        // given: 틀린 번호로 5번
        String code = authCodeService.issue(PHONE);
        String wrongCode = "000000";
        for (int i = 0; i < 5; i++) {
            assertThat(authCodeService.verify(PHONE, wrongCode)).isFalse();
        }

        // when & then: 6번째는 올바른 번호여도 예외 발생
        assertThatThrownBy(() -> authCodeService.verify(PHONE, code))
                .isInstanceOf(TooManyVerifyAttemptsException.class);

        // when: 새로 발급받은 인증번호
        String newCode = authCodeService.issue(PHONE);

        // then: 통과
        assertThat(authCodeService.verify(PHONE, newCode)).isTrue();
    }


    @Test
    @DisplayName("시도 횟수 키에는 만료 시간이 걸린다")
    void givenOneAttempt_whenCheckTtl_thenAttemptKeyExpires() {
        // given: 잘못된 코드
        String code = authCodeService.issue(PHONE);
        String wrongCode = "000000";

        authCodeService.verify(PHONE, wrongCode); // 1번 검증 후 3분 만료시간 설정

        // then: 0보다 크고 180이하의 만료시간
        Long expire = redisTemplate.getExpire("auth:attempt:" + PHONE);
        assertThat(expire).isBetween(1L, 180L);
    }

    @Test
    @DisplayName("동시에 100번 찍어도 비교까지 가는 요청은 5개뿐이다")
    void givenConcurrentGuesses_whenVerify_thenOnlyFiveCompared() throws Exception {
        // given
        String code = authCodeService.issue(PHONE);
        String wrongCode = "000000".equals(code) ? "111111" : "000000";
        int threads = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads); // 작업을 동시에 실행할 스레드 100개
        CountDownLatch ready = new CountDownLatch(threads);           // 100개가 모두 출발선에 섰는지 세는 장치
        CountDownLatch start = new CountDownLatch(1);                 // 출발 신호. 한 번 내리면 모두 동시에 출발
        List<Future<Boolean>> results = new ArrayList<>();             // 각 작업의 결과를 나중에 꺼낼 영수증

        for (int i = 0; i < threads; i++) {
            results.add(pool.submit(() -> {
                ready.countDown();   // 준비 완료를 알림
                start.await(5,TimeUnit.SECONDS);       // 출발 신호까지 대기
                return authCodeService.verify(PHONE, wrongCode);
            }));
        }

        // when: 100개가 모두 준비되면 동시에 출발시킨다
        ready.await();
        start.countDown();

        // then: 결과를 센다
        int compared = 0;   // 비교까지 가서 false를 받은 요청
        int blocked = 0;    // 한도를 넘어 막힌 요청
        for (Future<Boolean> result : results) {
            try {
                result.get(5, TimeUnit.SECONDS);   // 작업 안에서 난 예외는 ExecutionException에 싸여서 나온다
                compared++;
            } catch (ExecutionException e) {
                if (e.getCause() instanceof TooManyVerifyAttemptsException) {
                    blocked++;
                }
            }
        }
        pool.shutdown();

        assertThat(compared).isEqualTo(5);
        assertThat(blocked).isEqualTo(95);
    }
}